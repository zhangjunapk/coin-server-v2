package org.zj.cointradeweb.filter.base;

import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.Strategy;
import org.zj.coin.trade.common.mq.TradeMq;
import org.zj.coin.configproxy.feign.ConfigFeign;

/**
 * 策略可用性检测
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class OrderFilterStrategyCheckImplI implements IBaseOrderOpenFilter {

  @Autowired
  private ConfigFeign configFeign;


  @Override
  public boolean accept(TradeMq param) {
    log.info("执行策略使用校验");
    String strategyCode = param.getStrategyCode();
    if(StringUtils.isBlank(strategyCode)){
      log.info("策略编码为空");
      return false;
    }
    Strategy detail = configFeign.detail(strategyCode);
    if (Objects.isNull(detail)) {
      log.info("策略使用监测未通过，没找到策略:{}", strategyCode);
      return false;
    }
    log.info("策略使用校验通过");
    return true;
  }
}
