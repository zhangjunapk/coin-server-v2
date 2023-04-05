package org.zj.coin.sdk.redis.component;

import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Component;

@Component
public class RedisComponent<V> {

  @Autowired
  RedisTemplate<String, V> redisTemplate;

  /**
   * 把数据放到hash里面
   */
  public void hashOpsPut(String key, String hashKey, V data) {
    redisTemplate.opsForHash().putIfAbsent(key, hashKey, data);
  }

  public HashOperations<String, String, V> opsForHash() {
    return redisTemplate.opsForHash();
  }

  /**
   * put into list
   *
   * @param key
   * @param value
   */
  public void listOpsPush(String key, V value) {
    redisTemplate.opsForList().rightPush(key, value);
  }

  /**
   * list ops
   * @return
   */
  public ListOperations<String,V> listOps(){
    return redisTemplate.opsForList();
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
