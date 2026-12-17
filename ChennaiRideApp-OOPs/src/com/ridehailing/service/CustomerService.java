package com.ridehailing.service;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.user.Customer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CustomerService {
    private final Map<String, Customer> customers = new LinkedHashMap<>();

    public Customer register(Customer customer) {
        if (customers.containsKey(customer.getId())) {
            throw new IllegalStateException("Customer already registered: " + customer.getId());
        }
        customers.put(customer.getId(), customer);
        return customer;
    }

    public Customer register(Customer customer, Money openingWallet) {
        register(customer);
        customer.topUpWallet(openingWallet);
        return customer;
    }

    public Customer findById(String id) {
        return customers.get(id);
    }

    public List<Customer> all() {
        return Collections.unmodifiableList(new ArrayList<>(customers.values()));
    }
}
