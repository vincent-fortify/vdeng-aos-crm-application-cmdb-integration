package com.aos.crm;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class CrmService {

    private final CustomerRepository repository;

    public CrmService(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Loads seed customers from the bundled CSV on the classpath. */
    public int loadSeedData(String resourceName) {
        int loaded = 0;
        InputStream in = CrmService.class.getClassLoader().getResourceAsStream(resourceName);
        if (in == null) {
            return 0;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(",");
                repository.save(new Customer(parts[0].trim(), parts[1].trim(), parts[2].trim(), parts[3].trim()));
                loaded++;
            }
        } catch (Exception e) {
            // Intentional low-severity findings: overly broad catch and printStackTrace
            e.printStackTrace();
        }
        return loaded;
    }

    public String upgradeTier(String customerId, String newTier) {
        Customer customer = repository.findById(customerId);
        // Intentional low-severity finding: possible null dereference
        customer.setTier(newTier);
        return customer.getTier();
    }

    public long countGold() {
        return repository.findAll().stream().filter(Customer::isGold).count();
    }
}
