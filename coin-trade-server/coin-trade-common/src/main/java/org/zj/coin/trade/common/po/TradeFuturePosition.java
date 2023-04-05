package org.zj.coin.trade.common.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import lombok.Data;

/**
 * usdt本位合约交易持仓
 *
 * @author ZhangJun
 */
@Data
public class TradeFuturePosition {

  /**
   * id
   */
  @TableId(type = IdType.AUTO)
  private Long id;
  /**
   * userSecretId
   */
  private Long userSecretId;
  /**
   * 策略编码
   */
  private String strategyCode;
  /**
   * 持仓方向
   */
  private String positionSide;
  /**
   * 交易对
   */
  private String symbol;
  /**
   * 平均价格
   */
  private BigDecimal avgPrice;
  /**
   * 保证金总额
   */
  private BigDecimal marginAsset;
}
