package org.zj.coin.trade.common.request;

import java.math.BigDecimal;
import lombok.Data;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 20:32:04
 * @Contract: zhangjun.apk@gmail.com
 */
@Data
public class TransferRequest {

  private Long userSecretId;
  private String strategyCode;
  private Integer fromType;
  private Integer toType;
  private BigDecimal amount;
}
