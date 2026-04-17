package org.gabin0918.fileorganizer.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.gabin0918.fileorganizer.model.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RuleRepository {
    private static final Logger logger = LoggerFactory.getLogger(RuleRepository.class);
    private static final String FILE_PATH = "rules.json";
    private final ObjectMapper objectMapper;

    public RuleRepository() {
        this.objectMapper = new ObjectMapper();
    }

    // Save the current list of rules to a JSON file
    public void saveRules(List<Rule> rules) {
        try {
            objectMapper.writeValue(new File(FILE_PATH), rules);
            logger.info("Rules saved successfully to {}", FILE_PATH);
        } catch (IOException e) {
            logger.error("Could not save rules: {}", e.getMessage());
        }
    }

    // Load rules from the JSON file or return an empty list if file doesn't exist
    public List<Rule> loadRules() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            logger.info("No saved rules found, starting with an empty list.");
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(file, new TypeReference<List<Rule>>() {});
        } catch (IOException e) {
            logger.error("Error loading rules: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
}