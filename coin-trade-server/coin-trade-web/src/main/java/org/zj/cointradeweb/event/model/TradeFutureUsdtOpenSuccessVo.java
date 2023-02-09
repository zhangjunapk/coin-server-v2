package org.zj.cointradeweb.event.model;

import lombok.Data;
import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

/**
 * 合约交易开仓单交易成功的实体
 *
 * @author ZhangJun
 */
@Data
public class TradeFutureUsdtOpenSuccessVo extends TradeFutureUsdtVo {

  /**
   * 交易单id,交易所那边返回的
   */
  private String openOrderId;
}
