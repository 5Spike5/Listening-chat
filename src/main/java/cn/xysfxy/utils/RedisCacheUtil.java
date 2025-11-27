package cn.xysfxy.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 通用 Redis 缓存工具类
 * 支持对象序列化、缓存读取、写入、删除
 */
@Component
public class RedisCacheUtil {
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    @Autowired
    private StringRedisTemplate redisTemplate;

    /**
     * 从缓存中读取数据；如果不存在，则调用 fallback 获取并写入缓存。
     * @param key Redis 键
     * @param typeReference 返回类型
     * @param fallback 当缓存未命中时执行的函数（如从数据库查）
     * @param ttl 过期时间
     * @return 缓存数据或 fallback 的结果
     */
    public <T> T getOrSet(String key, TypeReference<T> typeReference, Supplier<T> fallback, Duration ttl){
        try {
            //1.尝试读取缓存
            String json = redisTemplate.opsForValue().get(key);
            if (json != null) return objectMapper.readValue(json,typeReference);// 缓存命中，直接返回

            //2.缓存未命中 -> 调用fallback（如查数据库）
            T result = fallback.get();// 这里实际调用的是 userService.findById(1)等函数
            if (result != null){
                redisTemplate.opsForValue().set(
                        key,
                        objectMapper.writeValueAsString(result),
                        ttl.toMinutes(),
                        TimeUnit.MINUTES
                );
            }
            return result;

        }catch (Exception e){
            throw new RuntimeException("缓存操作失败: " + e.getMessage(), e);
        }
    }

    /**
     * 直接写入缓存
     */
    public <T> void set(String key,T value,Duration ttl){
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key,json,ttl.toMinutes(),TimeUnit.MINUTES);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    /**
     * 从缓存读取数据（无 fallback）
     */
    public <T> T get(String key,Class<T> clazz){
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (json == null) return null;
            return objectMapper.readValue(json,clazz);
        }catch (Exception e){
            throw new RuntimeException("反序列化失败", e);
        }
    }

    /**
     * 删除缓存
     */
    public void delete(String key){
        redisTemplate.delete(key);
    }
}
