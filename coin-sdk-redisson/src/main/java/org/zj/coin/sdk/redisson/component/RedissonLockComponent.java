package org.zj.coin.sdk.redisson.component;

import java.util.concurrent.TimeUnit;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 15:48:33
 * @Contract: zhangjun.apk@gmail.com
 */
@Component
public class RedissonLockComponent {

  @Autowired
  private RedissonClient redissonClient;

  public boolean tryLock(String lock, Long waitTime, Long releaseTime, TimeUnit timeUnit)
      throws InterruptedException {
    RLock rLock = redissonClient.getLock(lock);
    return rLock.tryLock(waitTime, releaseTime, timeUnit);
  }

  public boolean unlock(String lock) {
    RLock rLock = redissonClient.getLock(lock);
    if (rLock.isHeldByCurrentThread()) {
      rLock.unlock();
    }
    return true;
  }

}
