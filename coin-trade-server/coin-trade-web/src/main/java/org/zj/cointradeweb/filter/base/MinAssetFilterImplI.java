package org.zj.cointradeweb.filter.base;

import java.util.List;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.trade.common.mq.TradeMq;
import org.zj.coin.configproxy.feign.ConfigFeign;

/**
 * @author ZhangJun
 */
@Component
@Slf4j
public class MinAssetFilterImplI implements IBaseOrderOpenFilter {

  @Autowired
  private ConfigFeign configFeign;

  @Override
  public boolean accept(TradeMq param) {
    log.info("执行最小下单量检测");
    List<Symbol> symbolList = configFeign.getSymbolList();
    for (Symbol symbol : symbolList) {
      if (Objects.equals(symbol.getSymbol(), param.getSymbol())) {
        if (param.getCost().compareTo(symbol.getMinOrderCost()) < 0) {
          log.info("未通过最小下单检测，交易对:{}小于最小下单量:{}", param.getSymbol(), symbol.getMinOrderCost());
          return false;
        }
      }
    }
    log.info("最小下单量通过");
    return true;
  }
}
