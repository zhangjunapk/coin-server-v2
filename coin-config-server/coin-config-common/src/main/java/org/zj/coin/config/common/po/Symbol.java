package org.zj.coin.config.common.po;

import java.math.BigDecimal;
import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class Symbol {

  /**
   * 交易对
   */
  private String symbol;
  /**
   * 下单量，最大精度，人话就是小数点位数
   */
  private Integer quantityPrecision;
  /**
   * 价格精度，小数点位数
   */
  private Integer pricePrecision;
  /**
   * 下单最小价值（usdt为单位）
   */
  private BigDecimal minOrderCost;
}
