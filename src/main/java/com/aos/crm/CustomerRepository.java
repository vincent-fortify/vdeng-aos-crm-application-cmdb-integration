package com.aos.crm;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustomerRepository {

    private final Map<String, Customer> store = new ConcurrentHashMap<>();

    // Intentional low-severity finding: unused private field
    private int legacyCounter;

    public void save(Customer customer) {
        store.put(customer.getId(), customer);
    }

    public Customer findById(String id) {
        return store.get(id);
    }

    public Collection<Customer> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Customer> findByTier(String tier) {
        List<Customer> result = new ArrayList<>();
        for (Customer c : store.values()) {
            if (tier.equalsIgnoreCase(c.getTier())) {
                result.add(c);
            }
        }
        return result;
    }

    public int count() {
        return store.size();
    }
}
