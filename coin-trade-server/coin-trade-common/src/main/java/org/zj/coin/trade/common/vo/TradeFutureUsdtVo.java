package org.zj.coin.trade.common.vo;

import java.math.BigDecimal;
import lombok.Data;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;

/**
 * @author ZhangJun
 */
@Data
public class TradeFutureUsdtVo extends TradeFutureOpenMq {

  /**
   * userId
   */
  private Long userId;
  /**
   * userSecretId
   */
  private Long userSecretId;
  /**
   * 交易所的ak
   */
  private String ak;
  /**
   * 交易所的秘钥
   */
  private String sk;
  /**
   * 交易所
   */
  private ExchangeEnum exchange;
  /**
   * 交易量
   */
  private BigDecimal quantity;

  /**
   * 生成的自定义订单id
   */
  private String customOrderId;
  /**
   * leverage
   */
  private Integer leverage;
}
