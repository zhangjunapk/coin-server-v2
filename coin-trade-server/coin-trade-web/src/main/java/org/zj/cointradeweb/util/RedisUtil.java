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
    public void hashOpsPut(String key,String hashKey,Object data){
        redisTemplate.opsForHash().putIfAbsent(key,hashKey,new Gson().toJson(data));
    }

    /**
     * 获取hash里面的对象
     */
    public <T> T hashOpsGet(String key,String hashKey,Class<T> clazz){
        String data = (String) redisTemplate.opsForHash().get(key, hashKey);
        return new Gson().fromJson(data,clazz);
    }

    public <T> HashOperations<String,String,T> opsForHash(){
        return redisTemplate.opsForHash();
    }

    /**
     * redis自增序列，
     * @param key
     * @return
     */
    public Long incr(String key){
        RedisAtomicLong redisAtomicLong = new RedisAtomicLong(key, redisTemplate.getConnectionFactory());
        long andIncrement = redisAtomicLong.getAndIncrement();
        redisAtomicLong.expire(25, TimeUnit.HOURS);
        return andIncrement;
    }

    /**
     * 删除里面的子key数据
     */
    public void hashOpsDel(String key,String hashKey){
        redisTemplate.opsForHash().delete(key,hashKey);
    }
}
