package org.zj.coin.alysisapiweb.helper.future.usdt.profit;

import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.constant.BinanceApiConstants;
import com.binance.client.model.trade.MyTrade;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitRecord;
import org.zj.coin.config.common.constant.ExchangeEnum;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@Component
public class BinanceUsdtProfitHandler implements IUsdtProfitHandler {

  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

  @Override
  public List<AnalysisTradeFutureUsdtProfitRecord> handleProfit(String date, UserSecret userSecret,
      List<TradeFutureUsdtListResponse> mValue) {
    if (CollectionUtils.isEmpty(mValue)) {
      return new ArrayList<>();
    }
    List<AnalysisTradeFutureUsdtProfitRecord> result = new ArrayList<>();

    RequestOptions options;
    if(userSecret.getId()<=0){
      //test network
      options = new RequestOptions(
          BinanceApiConstants.FUTURE_USDT_API_BASE_MOCK_URL);
    }else{
      options=new RequestOptions();
    }

    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(userSecret.getAk(), userSecret.getSk(),
            options);

    Map<String, List<TradeFutureUsdtListResponse>> symbolMap = mValue.stream()
        .collect(Collectors.groupingBy(
            tradeFutureUsdtListResponse -> tradeFutureUsdtListResponse.getTradeFutureOpenOrder()
                .getSymbol()));

    Map<String, MyTrade> tradeMap = new HashMap<>();
    symbolMap.forEach((symbol, value) -> {
      List<MyTrade> myTrades = syncFapiRequestClient.getAccountTrades(symbol, null, null, null, null);
      if (!CollectionUtils.isEmpty(myTrades)) {
        for (MyTrade myTrade : myTrades) {
          Long orderId = myTrade.getOrderId();
          MyTrade myTradeInmap = tradeMap.get(String.valueOf(orderId));
          if(Objects.nonNull(myTradeInmap)){
            myTradeInmap.setRealizedPnl(myTradeInmap.getRealizedPnl().add(myTrade.getRealizedPnl()));
            tradeMap.put(String.valueOf(orderId),myTradeInmap);
          }else{
            tradeMap.put(String.valueOf(orderId),myTrade);
          }
        }
      }
    });
    for (TradeFutureUsdtListResponse tradeFutureUsdtListResponse : mValue) {
      List<TradeFutureCloseOrder> tradeFutureCloseOrderList = tradeFutureUsdtListResponse
          .getTradeFutureCloseOrderList();
      for (TradeFutureCloseOrder tradeFutureCloseOrder : tradeFutureCloseOrderList) {
        if (Objects
            .equals(tradeFutureCloseOrder.getState(), TradeOrderStateEnum.Filled.getCode())) {
          MyTrade myTrade = tradeMap.get(tradeFutureCloseOrder.getOpenOrderId());
          if (Objects.nonNull(myTrade)) {
            BigDecimal realizedPnl = myTrade.getRealizedPnl();
            TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureUsdtListResponse
                .getTradeFutureOpenOrder();
            AnalysisTradeFutureUsdtProfitRecord analysisTradeFutureUsdtProfitRecord = new AnalysisTradeFutureUsdtProfitRecord();
            analysisTradeFutureUsdtProfitRecord.setProfit(realizedPnl);
            analysisTradeFutureUsdtProfitRecord.setUserSecretId(userSecret.getId());
            analysisTradeFutureUsdtProfitRecord.setExchange(userSecret.getExchange());
            analysisTradeFutureUsdtProfitRecord
                .setStrategyCode(tradeFutureOpenOrder.getStrategyCode());
            analysisTradeFutureUsdtProfitRecord.setSymbol(tradeFutureOpenOrder.getSymbol());
            analysisTradeFutureUsdtProfitRecord.setOpenRecordId(tradeFutureOpenOrder.getId());
            analysisTradeFutureUsdtProfitRecord
                .setOpenOrderId(tradeFutureOpenOrder.getCustomOrderId());
            analysisTradeFutureUsdtProfitRecord
                .setCloseOrderId(tradeFutureCloseOrder.getCustomOrderId());
            analysisTradeFutureUsdtProfitRecord.setOpenTime(tradeFutureOpenOrder.getDealTime());
            analysisTradeFutureUsdtProfitRecord.setCloseTime(tradeFutureCloseOrder.getDealTime());
            result.add(analysisTradeFutureUsdtProfitRecord);
          }
        }
      }
    }
    return result;
  }
}
