package org.zj.coin.sdk.redis.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

@Configuration
public class RedisTemplateConfig {

  @Bean
  public <T> RedisTemplate<String, T> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
    RedisTemplate<String, T> result = new RedisTemplate<>();
    result.setConnectionFactory(redisConnectionFactory);
    GenericJackson2JsonRedisSerializer jsonRedisSerializer = new GenericJackson2JsonRedisSerializer();
    result.setKeySerializer(RedisSerializer.string());
    result.setHashKeySerializer(RedisSerializer.string());
    result.setValueSerializer(jsonRedisSerializer);
    result.setHashValueSerializer(jsonRedisSerializer);
    return result;
  }
}
