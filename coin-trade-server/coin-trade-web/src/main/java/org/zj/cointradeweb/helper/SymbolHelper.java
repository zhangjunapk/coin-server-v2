package org.zj.cointradeweb.helper;

import com.binance.client.model.market.SymbolPrice;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.cointradeweb.constant.ExchangeEnum;
import org.zj.cointradeweb.helper.symbol.ISymbol;

/**
 * @author ZhangJun
 */
@Component
public class SymbolHelper {

  @Autowired
  private ConfigFeign configFeign;

  @Autowired
  private List<ISymbol> symbolList;
  private Map<ExchangeEnum, ISymbol> map;


  @PostConstruct
  private void init() {
    map = new EnumMap<>(ExchangeEnum.class);
    for (ISymbol iSymbol : symbolList) {
      ExchangeEnum accept = iSymbol.accept();
      map.put(accept, iSymbol);
    }
  }

  /**
   * 获取指定交易对的最新价格
   *
   * @param symbol
   * @return
   */
  public BigDecimal getLatestPrice(ExchangeEnum exchangeEnum, String symbol) {
    ISymbol iSymbol = map.get(exchangeEnum);
    SymbolPrice latestPrice = iSymbol.getLatestPrice(symbol);
    return latestPrice.getPrice();
  }

  /**
   * 获取这个交易所下面所有交易对的最新价格
   *
   * @param exchangeEnum
   * @return
   */
  public List<SymbolPrice> getLatestPrice(ExchangeEnum exchangeEnum) {
    ISymbol iSymbol = map.get(exchangeEnum);
    if(Objects.isNull(iSymbol)){
      return new ArrayList<>();
    }
    return iSymbol.getLatestPrice();
  }


  /**
   * 获取交易对的信息，比如交易量的小数位数限制
   *
   * @param symbolName
   * @return
   */
  public Symbol getSymbol(String symbolName) {
    List<Symbol> symbolList = configFeign.getSymbolList();
    for (Symbol symbol : symbolList) {
      if (Objects.equals(symbol.getSymbol(), symbolName)) {
        return symbol;
      }
    }
    return new Symbol();
  }

}
