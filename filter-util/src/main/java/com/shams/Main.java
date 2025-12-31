package com.shams;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ex Argument: /Users/shamsulhaque/Downloads/test.csv globalId globalIdentityId
 */
public class Main {

  public static void main(String[] args) throws IllegalAccessException {
    var result = new ArrayList<>();
    if (args.length == 0) {
      throw new IllegalAccessException("Please enter path and String to filter");
    }
    var filePath = args[0];
    var startsWith = args[1];
    var ignoreWord = args[2];
    try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
      StringBuilder content = new StringBuilder();
      String line;

      // Read the file line by line and append to the content string
      while ((line = reader.readLine()) != null) {
        content.append(line).append("\n");
      }

      // Define a regex pattern using the keyword variable, escaping it for regex compatibility
      String regex = Pattern.quote(startsWith) + "(.*?)\\]";
      Pattern pattern = Pattern.compile(regex);
      Matcher matcher = pattern.matcher(content);

      // Find all matches and print them
      while (matcher.find()) {
        String matchedText = matcher.group();
        if (!matchedText.contains(ignoreWord)) {
          result.add(matchedText);
        }
      }

    } catch (IOException e) {
      System.out.println("An error occurred while reading the file.");
    }
    System.out.println(result);
  }
}