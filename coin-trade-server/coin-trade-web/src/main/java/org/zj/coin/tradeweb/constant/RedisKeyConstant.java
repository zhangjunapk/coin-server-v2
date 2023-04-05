package org.zj.coin.tradeweb.constant;

/**
 * @author ZhangJun
 */
public class RedisKeyConstant {

  private RedisKeyConstant() {
    
  }

  /**
   * usdt合约平仓单提交失败的key p0交易所
   */
  public static final String FATURE_USDT_FAIL_KEY = "trade:{0}:future:usdt:close:fail";
}
