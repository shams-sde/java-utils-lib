package com.shams.slapscanfilereader;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SlapScanFileReader {

    public static void main(String[] args) {
        String relativePath = "/Users/shamsulhaque/Downloads/idm-agcs-pm-px-flink-1.1-bugfix-AGCS-17731-SLAP-FIX.12-docker-anchore.json";
        String basePath = "/Users/shamsulhaque/Downloads/";
        String filePath = basePath + "";
        Map<String, Integer> itemNameCountMap = new HashMap<>();
        try {
            // Initialize ObjectMapper
            ObjectMapper objectMapper = new ObjectMapper();

            // Read the JSON file into a JsonNode object
            JsonNode rootNode = objectMapper.readTree(new File(!relativePath.isBlank() ? relativePath : filePath));

            JsonNode findingsNode = rootNode.path("scanReport").path("findings");
            for (JsonNode finding : findingsNode) {
                JsonNode metadataNode = finding.path("metadata");
                String version = metadataNode.path("Package_Version").asText();
                String itemName = metadataNode.path("Item_Name").asText() + (!version.isBlank() ? ":" + version : "");
                itemNameCountMap.put(itemName, itemNameCountMap.getOrDefault(itemName, 0) + 1);
            }
            System.out.println("=====================================================================================================================================");
            System.out.printf("Counts = Unique Issues: %d, Total Issues: %d%n", itemNameCountMap.size(), itemNameCountMap.values().stream().mapToInt(integer -> integer).sum() );
            for (Map.Entry<String, Integer> entry : itemNameCountMap.entrySet()) {
                System.out.printf("%s => %d\n", entry.getKey(), entry.getValue());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
