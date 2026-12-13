package com.ridehailing.service;

import com.ridehailing.exception.CaptainNotEligibleException;
import com.ridehailing.model.common.Location;
import com.ridehailing.model.user.Captain;
import com.ridehailing.model.vehicle.VehicleType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CaptainService {
    private final Map<String, Captain> captains = new LinkedHashMap<>();

    public Captain register(Captain captain) {
        if (captains.containsKey(captain.getId())) {
            throw new IllegalStateException("Captain already registered: " + captain.getId());
        }
        captains.put(captain.getId(), captain);
        return captain;
    }

    /** KYC check passed and captain goes online at the given place. */
    public void onboard(Captain captain, Location where, LocalDateTime time) throws CaptainNotEligibleException {
        captain.verifyKyc();
        captain.goOnline(where, time);
    }

    public Captain findById(String id) {
        return captains.get(id);
    }

    public List<Captain> all() {
        return Collections.unmodifiableList(new ArrayList<>(captains.values()));
    }

    /** Free captains of one vehicle type within radiusKm of a point (used for surge and ETA). */
    public List<Captain> freeCaptainsNear(Location point, VehicleType type, LocalDateTime now, double radiusKm) {
        List<Captain> result = new ArrayList<>();
        for (Captain c : captains.values()) {
            if (c.getStatus().canReceiveOffers()
                    && c.getVehicle().getType() == type
                    && !c.getAvailableFrom().isAfter(now)
                    && c.getLocation().isWithinKm(point, radiusKm)) {
                result.add(c);
            }
        }
        return result;
    }
}
