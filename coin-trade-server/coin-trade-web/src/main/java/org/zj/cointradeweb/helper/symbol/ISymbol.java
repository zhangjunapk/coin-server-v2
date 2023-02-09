package org.zj.cointradeweb.helper.symbol;

import com.binance.client.model.market.SymbolPrice;
import java.util.List;
import org.zj.cointradeweb.constant.ExchangeEnum;

/**
 * @author ZhangJun
 */
public interface ISymbol {

  /**
   * 支持的交易所
   * @return
   */
  ExchangeEnum accept();

  /**
   * 获取所有交易对的最新价格
   * @return
   */
  List<SymbolPrice> getLatestPrice();

  /**
   * 获取指定交易对最新价格
   * @param symbol
   * @return
   */
  SymbolPrice getLatestPrice(String symbol);
}
