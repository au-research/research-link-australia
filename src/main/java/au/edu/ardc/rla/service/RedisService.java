package au.edu.ardc.rla.service;

import au.edu.ardc.rla.exception.RedisConnectionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.exceptions.JedisConnectionException;

@Service
public class RedisService {

    private static final Logger logger = LoggerFactory.getLogger(RedisService.class);
    private final JedisPool jedisPool;

    public RedisService(@Value("${redis.host}") String host,
                        @Value("${redis.port}") int port) {
        this.jedisPool = new JedisPool(host, port);
        logger.info("RedisService initialized with host={} port={}", host, port);
    }

    public void setKey(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.set(key, value);
        } catch (JedisConnectionException e) {
            logger.error("Failed to set key in Redis: {}", e.getMessage());
            throw new RedisConnectionException("Redis setKey failed", e);
        }
    }

    public String getKey(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(key);
        } catch (JedisConnectionException e) {
            logger.error("Failed to get key from Redis: {}", e.getMessage());
            throw new RedisConnectionException("Redis getKey failed", e);
        }
    }

    public void deleteKey(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(key);
        } catch (JedisConnectionException e) {
            logger.error("Failed to delete key from Redis: {}", e.getMessage());
            throw new RedisConnectionException("Redis deleteKey failed", e);
        }
    }

    public void expire(String key, int seconds) {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.expire(key, seconds);
        } catch (JedisConnectionException e) {
            logger.error("Failed to expire key in Redis: {}", e.getMessage());
            throw new RedisConnectionException("Redis expire failed", e);
        }
    }

    public void flushAll() {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.flushAll();
        } catch (JedisConnectionException e) {
            logger.error("Failed to flush Redis: {}", e.getMessage());
            throw new RedisConnectionException("Redis flushAll failed", e);
        }
    }

    public boolean isAvailable() {
        try (Jedis jedis = jedisPool.getResource()) {
            return "PONG".equalsIgnoreCase(jedis.ping());
        } catch (Exception e) {
            logger.warn("Redis not available: {}", e.getMessage());
            return false;
        }
    }

    public void close() {
        jedisPool.close();
    }
}
