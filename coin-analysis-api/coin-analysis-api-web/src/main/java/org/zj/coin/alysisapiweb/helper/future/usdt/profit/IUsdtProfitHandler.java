package org.zj.coin.alysisapiweb.helper.future.usdt.profit;

import java.util.List;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitRecord;
import org.zj.coin.config.common.constant.ExchangeEnum;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

public interface IUsdtProfitHandler {
    ExchangeEnum accept();
    List<AnalysisTradeFutureUsdtProfitRecord> handleProfit(String date, UserSecret userSecret, List<TradeFutureUsdtListResponse> mValue);
}
