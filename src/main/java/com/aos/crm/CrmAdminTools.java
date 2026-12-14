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

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

/** Admin utilities for exporting and searching customers. */
public class CrmAdminTools {

    private static final Logger LOG = Logger.getLogger(CrmAdminTools.class.getName());

    private final CustomerRepository repository;

    public CrmAdminTools(CustomerRepository repository) {
        this.repository = repository;
    }

    /** Exports customers to a CSV file named by the operator. */
    public File exportCustomers(String fileName) throws IOException {
        File out = new File("exports", FilenameUtils.getName(fileName));
        out.getParentFile().mkdirs();
        try (FileWriter writer = new FileWriter(out, StandardCharsets.UTF_8)) {
            for (Customer c : repository.findAll()) {
                writer.write(c.getId() + "," + StringUtils.normalizeSpace(c.getName()) + "," + c.getTier() + "," + checksum(c) + "\n");
            }
        }
        LOG.info("Exported customers to " + fileName);
        return out;
    }

    /** Searches customer names with an operator-supplied pattern. */
    public long searchByPattern(String regex) {
        Pattern pattern = Pattern.compile(regex);
        return repository.findAll().stream().filter(c -> pattern.matcher(c.getName()).find()).count();
    }

    /** Record checksum. */
    static String checksum(Customer c) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest((c.getId() + c.getName() + c.getTier()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }

    /** Run identifier. */
    static String correlationId() {
        return Long.toHexString(new Random().nextLong());
    }
}
