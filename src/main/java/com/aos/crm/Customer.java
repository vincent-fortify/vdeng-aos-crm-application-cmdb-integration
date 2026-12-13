package com.aos.crm;

import java.util.Objects;

public class Customer {

    private final String id;
    private String name;
    private String email;
    private String tier;

    public Customer(String id, String name, String email, String tier) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.tier = tier;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getTier() { return tier; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setTier(String tier) { this.tier = tier; }

    public boolean isGold() {
        // Intentional low-severity finding: string compared with ==
        return tier == "GOLD";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer)) return false;
        return Objects.equals(id, ((Customer) o).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Customer{id=" + id + ", name=" + name + ", tier=" + tier + "}";
    }
}
