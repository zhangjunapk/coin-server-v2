package org.zj.coin.alysisapiweb.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.sql.Wrapper;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.ListOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.alysisapiweb.config.MockTradeConfig;
import org.zj.coin.alysisapiweb.config.MockTradeConfig.Account;
import org.zj.coin.alysisapiweb.config.MockTradeConfig.Future;
import org.zj.coin.alysisapiweb.dao.AnalysisTradeFutureUsdtProfitRecordMapper;
import org.zj.coin.alysisapiweb.dao.AnalysisTradeFutureUsdtProfitStatisticsMapper;
import org.zj.coin.alysisapiweb.helper.ProfitHandler;
import org.zj.coin.anlysisapicommon.constant.RedisKeyConstant;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitRecord;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitStatistics;
import org.zj.coin.config.common.constant.ExchangeEnum;
import org.zj.coin.config.common.constant.UserSecretStateEnum;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.vo.UserStrategyRateVo;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.sdk.redis.component.RedisComponent;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@Slf4j
@Service
public class TradeAnalysisTaskService {

  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private AnalysisTradeFutureUsdtProfitRecordMapper analysisTradeFutureUsdtProfitRecordMapper;
  @Autowired
  private AnalysisTradeFutureUsdtProfitStatisticsMapper analysisTradeFutureUsdtProfitStatisticsMapper;
  @Autowired
  private ProfitHandler profitHandler;
  @Autowired
  private RedisComponent<TradeFutureUsdtListResponse> redisComponent;
  @Autowired
  private MockTradeConfig mockTradeConfig;

  public void handleTradeFutureUsdtAnalysis() {

    List<UserSecret> userStrategies = configFeign.getUserSecrets(null);
    if (CollectionUtils.isEmpty(userStrategies)) {
      log.info("userStrategies empty return");
      return;
    }
    Map<Long, UserSecret> userSecretMap = userStrategies.stream()
        .collect(Collectors.toMap(UserSecret::getId, item -> item));

    ListOperations<String, TradeFutureUsdtListResponse> listOps = redisComponent.listOps();
    while (true) {
      log.info("start ,page");
      List<TradeFutureUsdtListResponse> tradeFutureUsdtListResponses = listOps
          .rightPop(RedisKeyConstant.USER_TRADE_FUTURE_USDT_FILLED,50);
      if (CollectionUtils.isEmpty(tradeFutureUsdtListResponses)) {
        log.info("return empty data");
        return;
      }
      Map<String, List<TradeFutureUsdtListResponse>> dateOpenOrderMap = tradeFutureUsdtListResponses
          .stream().collect(Collectors.groupingBy(item -> {
            AtomicReference<String> dateStr = new AtomicReference<>("");
            item.getTradeFutureCloseOrderList().stream()
                .filter(tradeFutureCloseOrder -> Objects
                    .equals(tradeFutureCloseOrder.getState(), TradeOrderStateEnum.Filled.getCode()))
                .findFirst().ifPresent(tradeFutureCloseOrder -> {
              dateStr
                  .set(DateFormatUtils.format(tradeFutureCloseOrder.getDealTime(), "yyyy-MM-dd"));
            });
            return dateStr.get();
          }));
      dateOpenOrderMap.forEach((date, value) -> {
        Map<Long, List<TradeFutureUsdtListResponse>> userOrderMap = value.stream().collect(
            Collectors.groupingBy(
                item -> item.getTradeFutureOpenOrder()
                    .getUserSecretId()));
        userOrderMap.forEach((userSecretId, mValue) -> {
          UserSecret userSecret;
          if(userSecretId>0){
            userSecret = userSecretMap.get(userSecretId);
          }else{
            userSecret = getMockFutureUsdtAccount();
          }
          doHandleProfit(date, userSecret, mValue);
        });
      });
    }
  }


  /**
   * get mock future usdt account
   * @return
   */
  public UserSecret getMockFutureUsdtAccount(){
    return Optional.ofNullable(mockTradeConfig)
        .map(MockTradeConfig::getFuture)
        .map(Future::getUsdt)
        .map((Function<Account, UserSecret>) account -> {
          UserStrategyRateVo mockUsdtFutureAccount = new UserStrategyRateVo();
          mockUsdtFutureAccount.setId(account.getId());
          mockUsdtFutureAccount.setUserId(0L);
          mockUsdtFutureAccount.setExchange(account.getExchange());
          mockUsdtFutureAccount.setAk(account.getAk());
          mockUsdtFutureAccount.setSk(account.getSk());
          mockUsdtFutureAccount.setMaxAssetRate(BigDecimal.ONE);
          mockUsdtFutureAccount.setState(UserSecretStateEnum.Enable.getCode());
          return mockUsdtFutureAccount;
        }).orElse(null);
  }

  private void doHandleProfit(String date, UserSecret userSecret,
      List<TradeFutureUsdtListResponse> mValue) {
    Integer exchange = userSecret.getExchange();
    ExchangeEnum exchangeEnum = ExchangeEnum.of(exchange);
    List<AnalysisTradeFutureUsdtProfitRecord> analysisTradeFutureUsdtProfitRecords = profitHandler
        .handleProfit(exchangeEnum, date, userSecret, mValue);
    List<AnalysisTradeFutureUsdtProfitStatistics> analysisTradeFutureUsdtProfitStatistics = analysisTradeFutureUsdtProfitStatisticsMapper
        .selectList(Wrappers.<AnalysisTradeFutureUsdtProfitStatistics>lambdaQuery()
            .eq(AnalysisTradeFutureUsdtProfitStatistics::getUserSecretId, userSecret.getId())
            .eq(AnalysisTradeFutureUsdtProfitStatistics::getDate, date));
    Map<String, AnalysisTradeFutureUsdtProfitStatistics> profitStatisticsMap = analysisTradeFutureUsdtProfitStatistics
        .stream().collect(Collectors
            .toMap(AnalysisTradeFutureUsdtProfitStatistics::getStrategyCode, item -> item));

    Map<String,AnalysisTradeFutureUsdtProfitStatistics> strategyCodeProfitMap=new HashMap<>();
    for (AnalysisTradeFutureUsdtProfitRecord analysisTradeFutureUsdtProfitRecord :
        analysisTradeFutureUsdtProfitRecords) {
      String strategyCode = analysisTradeFutureUsdtProfitRecord.getStrategyCode();
      BigDecimal profit = analysisTradeFutureUsdtProfitRecord.getProfit();
      AnalysisTradeFutureUsdtProfitStatistics currentAnalysisTradeFutureUsdtProfitStatistics =
          profitStatisticsMap.get(strategyCode);
      if (Objects.isNull(currentAnalysisTradeFutureUsdtProfitStatistics)) {
        AnalysisTradeFutureUsdtProfitStatistics analysisTradeFutureUsdtProfitStatistics1 = strategyCodeProfitMap.get(strategyCode);
        if(Objects.isNull(analysisTradeFutureUsdtProfitStatistics1)){
          AnalysisTradeFutureUsdtProfitStatistics insert = new AnalysisTradeFutureUsdtProfitStatistics();
          insert.setProfit(profit);
          insert.setDate(date);
          insert.setStrategyCode(analysisTradeFutureUsdtProfitRecord.getStrategyCode());
          insert.setUserSecretId(analysisTradeFutureUsdtProfitRecord.getUserSecretId());
          strategyCodeProfitMap.put(strategyCode,insert);
        }else{
          //update
          analysisTradeFutureUsdtProfitStatistics1.setProfit(profit.add(analysisTradeFutureUsdtProfitStatistics1.getProfit()));
        }
      } else {
        LambdaUpdateWrapper<AnalysisTradeFutureUsdtProfitStatistics> wrapper = Wrappers.<AnalysisTradeFutureUsdtProfitStatistics>lambdaUpdate()
            .eq(AnalysisTradeFutureUsdtProfitStatistics::getDate,date)
            .eq(AnalysisTradeFutureUsdtProfitStatistics::getStrategyCode,analysisTradeFutureUsdtProfitRecord.getStrategyCode())
            .setSql(
            MessageFormat.format("profit=profit+{0}",
                analysisTradeFutureUsdtProfitRecord.getProfit()));

        analysisTradeFutureUsdtProfitStatisticsMapper
            .update(currentAnalysisTradeFutureUsdtProfitStatistics,wrapper);
      }
    }
    List<AnalysisTradeFutureUsdtProfitStatistics> batchInsert = new ArrayList<>(
        strategyCodeProfitMap.values());

    if (!CollectionUtils.isEmpty(analysisTradeFutureUsdtProfitRecords)) {
      analysisTradeFutureUsdtProfitRecordMapper.insertBatch(analysisTradeFutureUsdtProfitRecords);
    }

    if (!CollectionUtils.isEmpty(batchInsert)) {
      analysisTradeFutureUsdtProfitStatisticsMapper.insertBatch(batchInsert);
    }
  }
}
