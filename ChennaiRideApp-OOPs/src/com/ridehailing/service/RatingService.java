package com.ridehailing.service;

import com.ridehailing.exception.InvalidRideStatusException;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.ride.RideStatus;
import com.ridehailing.model.user.Captain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RatingService {
    private final CaptainService captainService;

    public RatingService(CaptainService captainService) {
        this.captainService = captainService;
    }

    /** Customer rates the captain: only for COMPLETED rides, once. */
    public void rateCaptain(Ride ride, int stars) throws InvalidRideStatusException {
        requireCompleted(ride);
        if (ride.isRatedByCustomer()) {
            throw new InvalidRideStatusException("The customer already rated " + ride.getId());
        }
        ride.getCaptain().receiveRating(stars);
        ride.markRatedByCustomer();
    }

    /** Captain rates the customer: only for COMPLETED rides, once. */
    public void rateCustomer(Ride ride, int stars) throws InvalidRideStatusException {
        requireCompleted(ride);
        if (ride.isRatedByCaptain()) {
            throw new InvalidRideStatusException("The captain already rated " + ride.getId());
        }
        ride.getRequest().getCustomer().receiveRating(stars);
        ride.markRatedByCaptain();
    }

    /** Captains by average (high to low), then by number of ratings (high to low), then id. */
    public List<Captain> leaderboard() {
        List<Captain> rated = new ArrayList<>();
        for (Captain c : captainService.all()) {
            if (c.getRatingCount() > 0) {
                rated.add(c);
            }
        }
        Comparator<Captain> order = new Comparator<Captain>() {
            @Override
            public int compare(Captain a, Captain b) {
                int byAverage = Double.compare(b.getAverageRating(), a.getAverageRating());
                if (byAverage != 0) return byAverage;
                int byCount = Integer.compare(b.getRatingCount(), a.getRatingCount());
                if (byCount != 0) return byCount;
                return a.getId().compareTo(b.getId());
            }
        };
        rated.sort(order);
        return rated;
    }

    public List<Captain> flaggedCaptains() {
        List<Captain> flagged = new ArrayList<>();
        for (Captain c : captainService.all()) {
            if (c.isFlagged()) {
                flagged.add(c);
            }
        }
        return flagged;
    }

    private void requireCompleted(Ride ride) throws InvalidRideStatusException {
        if (ride.getStatus() != RideStatus.COMPLETED) {
            throw new InvalidRideStatusException("Only a completed ride can be rated; " + ride.getId()
                    + " is " + ride.getStatus().getLabel());
        }
    }
}
