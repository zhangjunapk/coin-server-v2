package org.zj.cointradeweb.util;

import com.google.gson.Gson;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Component;

/**
 * @author ZhangJun
 * @Classname CacheUtil
 * @Description TODO
 * @Date 2021/12/25 11:10
 * @Created by ZhangJun
 */
@Component
public class RedisUtil {

  @Autowired
  RedisTemplate redisTemplate;

  /**
   * 把数据放到hash里面
   */
  public void hashOpsPut(String key, String hashKey, Object data) {
    redisTemplate.opsForHash().putIfAbsent(key, hashKey, new Gson().toJson(data));
  }

  public <T> HashOperations<String, String, T> opsForHash() {
    return redisTemplate.opsForHash();
  }

  /**
   * put into list
   * @param key
   * @param value
   */
  public<T> void  listOpsPush(String key,T value){
    redisTemplate.opsForList().rightPush(key,value);
  }

  /**
   * redis自增序列，
   *
   * @param key
   * @return
   */
  public Long incr(String key) {
    RedisAtomicLong redisAtomicLong = new RedisAtomicLong(key,
        redisTemplate.getConnectionFactory());
    long andIncrement = redisAtomicLong.getAndIncrement();
    redisAtomicLong.expire(25, TimeUnit.HOURS);
    return andIncrement;
  }
}
