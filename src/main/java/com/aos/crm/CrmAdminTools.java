package com.aos.crm;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Random;
import java.util.logging.Logger;
import java.util.regex.Pattern;

/**
 * Operator-only admin utilities, driven by command-line arguments.
 *
 * Deliberately contains low-impact security weaknesses for the Fortify demo.
 * Input only ever comes from the local operator's command line.
 */
public class CrmAdminTools {

    private static final Logger LOG = Logger.getLogger(CrmAdminTools.class.getName());

    private final CustomerRepository repository;

    public CrmAdminTools(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Exports customers to a CSV file named by the operator. */
    public File exportCustomers(String fileName) throws IOException {
        // Demo weakness: Path Manipulation (file name taken from the command line)
        File out = new File("exports", fileName);
        out.getParentFile().mkdirs();
        try (FileWriter writer = new FileWriter(out, StandardCharsets.UTF_8)) {
            for (Customer c : repository.findAll()) {
                writer.write(c.getId() + "," + c.getName() + "," + c.getTier() + "," + checksum(c) + "\n");
            }
        }
        // Demo weakness: Log Forging (operator-supplied value written to the log)
        LOG.info("Exported customers to " + fileName);
        return out;
    }

    /** Searches customer names with an operator-supplied pattern. */
    public long searchByPattern(String regex) {
        // Demo weakness: Denial of Service: Regular Expression (pattern from the command line)
        Pattern pattern = Pattern.compile(regex);
        return repository.findAll().stream().filter(c -> pattern.matcher(c.getName()).find()).count();
    }

    /** Non-security record checksum used to spot changed rows between exports. */
    static String checksum(Customer c) {
        try {
            // Demo weakness: Weak Cryptographic Hash (MD5)
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest((c.getId() + c.getName() + c.getTier()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    /** Correlation ID for grouping log lines of one admin run. */
    static String correlationId() {
        // Demo weakness: Insecure Randomness (not used for anything security-sensitive)
        return Long.toHexString(new Random().nextLong());
    }
}
