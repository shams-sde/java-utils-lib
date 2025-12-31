package com.shams;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CsvMsgParser {

  private static final String FILE_PATH = "log-files/ignored-events-logs.csv";

  private static final Pattern MSG_PATTERN = Pattern.compile(
      "PM-PX: ignore event for batch : ([\\w-]+) with details : \\{([^}]+)}");

  private static final Pattern DETAILS_PATTERN = Pattern.compile("([\\w.]+)=([^,}]+)");

  public static void main(String[] args) {
    Map<String, Map<String, Integer>> serviceEventMap = new HashMap<>();

    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
        CsvMsgParser.class.getClassLoader().getResourceAsStream(FILE_PATH)));) {
      reader.readLine(); // Skip header
      String line;
      while ((line = reader.readLine()) != null) {
        String[] columns = line.split("\",\"");
        if (columns.length < 2) continue;

        String msg = columns[1].replaceAll("^\"|\"$", "");

        Matcher msgMatcher = MSG_PATTERN.matcher(msg);
        if (msgMatcher.find()) {
          String details = msgMatcher.group(2);

          Map<String, String> detailMap = new HashMap<>();
          Matcher detailMatcher = DETAILS_PATTERN.matcher(details);
          while (detailMatcher.find()) {
            detailMap.put(detailMatcher.group(1), detailMatcher.group(2));
          }

          String serviceInstanceId = detailMap.get("serviceInstanceId");
          String eventType = detailMap.get("eventType");

          if (serviceInstanceId != null && eventType != null) {
            serviceEventMap.computeIfAbsent(serviceInstanceId, k -> new HashMap<>());
            Map<String, Integer> counts = serviceEventMap.get(serviceInstanceId);
            counts.merge("TotalEvents", 1, Integer::sum);
            counts.merge(eventType, 1, Integer::sum);
          }
        }
      }
    } catch (IOException e) {
      e.printStackTrace();
    }

    // Print summary
    System.out.println("=== Service Event Summary ===");
    for (Map.Entry<String, Map<String, Integer>> entry : serviceEventMap.entrySet()) {
      System.out.println("ServiceInstanceId: " + entry.getKey());
      for (Map.Entry<String, Integer> countEntry : entry.getValue().entrySet()) {
        System.out.println("  " + countEntry.getKey() + ": " + countEntry.getValue());
      }
    }
  }
}