package org.zj.coin.alysisapiweb.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author ZhangJun
 * @Classname CacheUtil
 * @Description TODO
 * @Date 2021/12/25 11:10
 * @Created by ZhangJun
 */
@Component
public class RedisComponent {

  @Autowired
  RedisTemplate redisTemplate;

  /**
   * list ops
   * @param <K>
   * @param <V>
   * @return
   */
  public <K, V> ListOperations<K, V> listOps() {
    return redisTemplate.opsForList();
  }

}
