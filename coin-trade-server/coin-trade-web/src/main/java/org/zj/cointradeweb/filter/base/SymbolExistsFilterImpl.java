package org.zj.cointradeweb.filter.base;

import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.trade.common.mq.TradeMq;
import org.zj.coin.configproxy.feign.ConfigFeign;

/**
 * @author ZhangJun
 */
@Slf4j
@Component
public class SymbolExistsFilterImpl implements IBaseOrderOpenFilter {

  @Autowired
  private ConfigFeign configFeign;

  @Override
  public boolean accept(TradeMq param) {
    List<Symbol> symbolList = configFeign.getSymbolList();
    if (CollectionUtils.isEmpty(symbolList)) {
      return false;
    }
    String symbol = param.getSymbol();
    return symbolList.stream()
        .map(Symbol::getSymbol)
        .collect(Collectors.toList())
        .contains(symbol);
  }
}
