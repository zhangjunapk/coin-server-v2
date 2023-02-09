package org.zj.cointradeweb.util;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.cointradeweb.constant.ContractTypeEnum;
import org.zj.cointradeweb.constant.TradeConstant;
import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

/**
 * @author ZhangJun
 * @@Classname OrderUtil
 * @Description TODO
 * @Date 2022/1/18 22:54
 */
@Component
public class OrderUtil {

  @Autowired
  RedisUtil redisUtil;

  /**
   * 生成订单编号
   *
   * @param contractTypeEnum 交易类型
   * @return
   */
  public String genOrderId(ContractTypeEnum contractTypeEnum) {
    String now = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    Integer contractType = contractTypeEnum.getCode();
    Long incr = redisUtil.incr(now + contractType + contractType);
    String format = String.format("%05d", incr);
    return MessageFormat.format(TradeConstant.ORDER_ID, now, contractType, contractType, format);
  }

  /**
   * 是否是做多
   *
   * @return
   */
  public boolean isUsdtFutureLong(TradeFutureOpenMq param) {
    return Objects.equals(param.getSide(), "BUY") && Objects
        .equals(param.getPositionSide(), "LONG");
  }

  /**
   * 是否是做空
   *
   * @return
   */
  public boolean isUsdtFutureShort(TradeFutureOpenMq param) {
    return Objects.equals(param.getSide(), "SELL") && Objects
        .equals(param.getPositionSide(), "SHORT");
  }

  /**
   * 是不是开仓单
   *
   * @param param
   * @return
   */
  public boolean isUsdtFutureOpen(TradeFutureOpenMq param) {
    return isUsdtFutureLong(param) || isUsdtFutureShort(param);
  }

  /**
   * 是不是平仓单
   *
   * @param param
   * @return
   */
  public boolean isUsdtFutureClose(TradeFutureOpenMq param) {
    return isUsdtFutureCloseShort(param) || isUsdtFutureCloseLong(param);
  }

  /**
   * 是不是平空单
   *
   * @param param
   * @return
   */
  public boolean isUsdtFutureCloseShort(TradeFutureOpenMq param) {
    String side = param.getSide();
    String positionSide = param.getPositionSide();
    return Objects.equals("BUY", side) && Objects.equals("SHORT", positionSide);
  }

  /**
   * 是不是平多单
   *
   * @param param
   * @return
   */
  public boolean isUsdtFutureCloseLong(TradeFutureOpenMq param) {
    String side = param.getSide();
    String positionSide = param.getPositionSide();
    return Objects.equals("SELL", side) && Objects.equals("LONG", positionSide);
  }

  /**
   * 是不是止损单
   *
   * @param param
   * @return
   */
  public boolean isStopCloseOrder(TradeFutureUsdtVo param) {
    return Objects.equals("STOP_MARKET", param.getType());
  }

  /**
   * 是不是止盈单
   *
   * @param param
   * @return
   */
  public boolean isProfitCloseOrder(TradeFutureUsdtVo param) {
    return Objects.equals("TAKE_PROFIT_MARKET", param.getType());
  }

}
