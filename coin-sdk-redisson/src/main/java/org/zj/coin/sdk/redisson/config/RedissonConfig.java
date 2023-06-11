package org.zj.coin.sdk.redisson.config;


import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 15:13:56
 * @Contract: zhangjun.apk@gmail.com
 */
@Configuration
public class RedissonConfig {

  @Autowired
  RedisProperties redisProperties;

  @Bean
  public RedissonClient getRedissonClient() {

    Config config = new Config();
    SingleServerConfig singleServerConfig = config.useSingleServer();
    singleServerConfig.setAddress(
        "redis://"+redisProperties.getHost() + ":" + redisProperties.getPort());
    singleServerConfig.setPassword(redisProperties.getPassword());
    return Redisson.create();
  }
}
