package org.zj.coin.trade.common.constant;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 14:59:24
 * @Contract: zhangjun.apk@gmail.com
 */
public interface RedisKeyConstant {

  /**
   * p0 userSecretId
   */
  String lOCK_ASSET = "lock:asset:{0}";

  /**
   * hash
   * key:strategyCode
   *@see ContractTypeEnum p0 contractType
   * p1 symbol
   * p2 userSecretId
   */
  String ASSET_FREEZE="asset:freeze:{0}:{1}:{2}";
}
