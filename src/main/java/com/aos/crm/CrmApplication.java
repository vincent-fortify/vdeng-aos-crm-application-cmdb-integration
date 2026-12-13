package com.aos.crm;

/**
 * AOS CRM Application: small demo service used to exercise the
 * Fortify on Demand to OpenText UCMDB integration with low-severity findings.
 */
public class CrmApplication {

    public static void main(String[] args) {
        CustomerRepository repository = new CustomerRepository();
        CrmService service = new CrmService(repository);

        int loaded = service.loadSeedData("customers.csv");

        // Intentional low-severity finding: use of System output stream instead of a logger
        System.out.println("AOS CRM loaded " + loaded + " customers");
        System.out.println("Gold customers: " + service.countGold());

        for (Customer c : repository.findByTier("SILVER")) {
            System.out.println("Silver: " + c);
        }
    }
}
