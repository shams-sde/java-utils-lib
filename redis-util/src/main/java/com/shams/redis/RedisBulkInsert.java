package com.shams.redis;

import com.google.common.hash.Hashing;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.Pipeline;

public class RedisBulkInsert {

  public static final String REDIS_HOST = "localhost";
  public static final int REDIS_PORT = 6379;

  public static void main(String[] args) {
    if (testRedisConnection(REDIS_HOST, REDIS_PORT, "")) {
      try (Jedis jedis = new Jedis(REDIS_HOST, REDIS_PORT)) {
        int totalKeys = 1_000_000;
        int batchSize = 10_000;
        int ttlSeconds = 45;

        for (int start = 1; start <= totalKeys; start += batchSize) {
          Pipeline p = jedis.pipelined();

          for (int i = start; i < start + batchSize && i <= totalKeys; i++) {
            String key = getKey("ocid1.agcsgovernanceinstance.dev.dev.amaaaaaapzw5rdiai7a25ili7bseqncxqfkdvqfujujiju5qiflraneg57sq",
                "permission_manager", "identity-collection:ManagedIdentityIngestionEventHandler_java", UUID.randomUUID().toString());
            String value = "true";
            p.setex(key, ttlSeconds, value);
          }

          p.sync();
          System.out.println("Inserted keys: " + Math.min(start + batchSize - 1, totalKeys));
        }

        System.out.println("Finished inserting " + totalKeys + " keys.");
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  public static boolean testRedisConnection(String host, int port, String password) {
    try (Jedis jedis = new Jedis(host, port)) {
      if (password != null && !password.isEmpty()) {
        jedis.auth(password);
      }
      return "PONG".equals(jedis.ping());
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  public static String generateHash(String id) {
    return generateHash(id, StandardCharsets.US_ASCII);
  }

  public static String generateHash(String id, Charset charset) {
    return Hashing.murmur3_128().hashBytes(id.getBytes(charset)).toString();
  }

  private static String getKey(String serviceInstanceId,
      String topicName,
      String consumerName,
      String eventId) {
    return generateHash(String.format("%s:%s:%s:%s", serviceInstanceId, topicName, consumerName, eventId));
  }
}