package org.zj.coin.alysisapiweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.binance.client.model.enums.OrderType;
import java.math.BigDecimal;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.alysisapiweb.dao.AnalysisTradeFutureUsdtProfitStatisticsMapper;
import org.zj.coin.alysisapiweb.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.alysisapiweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.alysisapiweb.response.AssetChartResponse;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitStatistics;
import org.zj.coin.anlysisapicommon.request.StrategyAssetChartParam;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;

/**
 * @author ZhangJun
 */
@Slf4j
@Service
public class AssetChartService {

  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;
  @Autowired
  private AnalysisTradeFutureUsdtProfitStatisticsMapper analysisTradeFutureUsdtProfitStatisticsMapper;

  /**
   * 获取策略资金曲线数据
   *
   * @param param
   * @return
   */
  public AssetChartResponse assetChart(StrategyAssetChartParam param) throws ParseException {
    AssetChartResponse assetChartResponse = new AssetChartResponse();
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper
        .selectUserRangeList(param);
    if (CollectionUtils.isEmpty(tradeFutureCloseOrders)) {
      return assetChartResponse;
    }
    Map<String, List<TradeFutureCloseOrder>> closeOrderDateMap = tradeFutureCloseOrders.stream()
        .collect(Collectors.groupingBy(
            tradeFutureCloseOrder -> DateFormatUtils
                .format(tradeFutureCloseOrder.getDealTime(), "yyyy-MM-dd")));

    List<String> openOrderIds = tradeFutureCloseOrders.stream()
        .map(TradeFutureCloseOrder::getParentCustomOrderId).collect(
            Collectors.toList());
    List<TradeFutureOpenOrder> tradeFutureOpenOrders = tradeFutureOpenOrderMapper.selectList(
        Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .in(TradeFutureOpenOrder::getCustomOrderId, openOrderIds));
    List<String> strategies = tradeFutureOpenOrders.stream()
        .map(TradeFutureOpenOrder::getStrategyCode)
        .distinct()
        .collect(Collectors.toList());
    assetChartResponse.setStrategies(strategies);
    Map<String, TradeFutureOpenOrder> openOrderIdMap = tradeFutureOpenOrders.stream()
        .collect(Collectors
            .groupingBy(TradeFutureOpenOrder::getCustomOrderId,
                Collectors.collectingAndThen(Collectors.toList(), list -> list.get(0))));
    //按照天进行统计
    String fromDate = param.getFromDate();
    if (StringUtils.isBlank(fromDate)) {
      fromDate = DateFormatUtils.format(tradeFutureCloseOrders.get(0).getDealTime(), "yyyy-MM-dd");
    }
    String toDate = param.getToDate();
    if (StringUtils.isBlank(toDate)) {
      toDate = DateFormatUtils.format(new Date(), "yyyy-MM-dd");
    }
    List<Map<String, Object>> datas = new ArrayList<>();
    for (Date date = DateUtils.parseDateStrictly(fromDate, "yyy-MM-dd");
        !date.after(DateUtils.parseDate(toDate, "yyyy-MM-dd"));
        date = DateUtils.addDays(date, 1)) {
      Map<String, Object> item = new HashMap<>();
      String dateString = DateFormatUtils.format(date, "yyyy-MM-dd");
      List<TradeFutureCloseOrder> closeOrders = closeOrderDateMap.get(dateString);
      if (CollectionUtils.isEmpty(closeOrders)) {
        handleEmpty(date, item, strategies);
      } else {
        handleItem(date, item, strategies, closeOrders, openOrderIdMap);
      }
      datas.add(item);
    }
    assetChartResponse.setDatas(datas);
    return assetChartResponse;
  }

  /**
   * 处理每个条目
   *
   * @param item
   * @param strategies
   * @param closeOrders
   * @param openOrderIdMap
   */
  private void handleItem(Date date, Map<String, Object> item, List<String> strategies,
      List<TradeFutureCloseOrder> closeOrders, Map<String, TradeFutureOpenOrder> openOrderIdMap) {
    item.put("name", DateFormatUtils.format(date, "yyyy-MM-dd"));
    for (String strategy : strategies) {
      item.put(strategy, BigDecimal.ZERO);
    }
    for (TradeFutureCloseOrder closeOrder : closeOrders) {
      String parentCustomOrderId = closeOrder.getParentCustomOrderId();
      TradeFutureOpenOrder tradeFutureOpenOrder = openOrderIdMap.get(parentCustomOrderId);
      String strategyCode = tradeFutureOpenOrder.getStrategyCode();
      BigDecimal profit = profit(tradeFutureOpenOrder, closeOrder);
      BigDecimal currentProfit = (BigDecimal) item.get(strategyCode);
      BigDecimal add = currentProfit.add(profit);
      item.put(strategyCode, add);
    }
  }

  private BigDecimal profit(TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder closeOrder) {
    BigDecimal cost = tradeFutureOpenOrder.getCost();
    Integer leverage = tradeFutureOpenOrder.getLeverage();
    String type = closeOrder.getType();
    OrderType lookup = OrderType.lookup(type);
    BigDecimal stopRate = tradeFutureOpenOrder.getStopRate();
    BigDecimal profitRate = tradeFutureOpenOrder.getProfitRate();
    BigDecimal result = BigDecimal.ZERO;
    if (Objects.equals(lookup, OrderType.TAKE_PROFIT) || Objects
        .equals(lookup, OrderType.TAKE_PROFIT_MARKET)) {
      //止盈 保证金*杠杆*止盈比例
      result = cost.multiply(BigDecimal.valueOf(leverage)).multiply(profitRate);
    } else if (Objects.equals(lookup, OrderType.STOP) || Objects
        .equals(lookup, OrderType.STOP_MARKET)) {
      //止损 保证金*杠杆*止损比例的负数
      result = cost.multiply(BigDecimal.valueOf(leverage)).multiply(stopRate.negate());
    }
    return result;
  }

  private void handleEmpty(Date date, Map<String, Object> item, List<String> strategies) {
    item.put("name", DateFormatUtils.format(date, "yyyy-MM-dd"));
    for (String strategy : strategies) {
      item.put(strategy, BigDecimal.ZERO);
    }
  }

  public AssetChartResponse assetChartV2(StrategyAssetChartParam param) throws ParseException {
    AssetChartResponse assetChartResponse = new AssetChartResponse();

    List<AnalysisTradeFutureUsdtProfitStatistics> analysisTradeFutureUsdtProfitStatistics = analysisTradeFutureUsdtProfitStatisticsMapper
        .selectChart(param);
    if(CollectionUtils.isEmpty(analysisTradeFutureUsdtProfitStatistics)){
      return assetChartResponse;
    }
    List<String> strategyCodes = analysisTradeFutureUsdtProfitStatistics.stream()
        .map(AnalysisTradeFutureUsdtProfitStatistics::getStrategyCode)
        .distinct().collect(
            Collectors.toList());
    assetChartResponse.setStrategies(strategyCodes);
    List<Map<String,Object>> datas=new ArrayList<>();

    Map<String, List<AnalysisTradeFutureUsdtProfitStatistics>> dateStatisticsMap = analysisTradeFutureUsdtProfitStatistics
        .stream().collect(Collectors.groupingBy(AnalysisTradeFutureUsdtProfitStatistics::getDate));

    for (Date date = DateUtils.parseDateStrictly(param.getFromDate(), "yyy-MM-dd");
        !date.after(DateUtils.parseDate(param.getToDate(), "yyyy-MM-dd"));
        date = DateUtils.addDays(date, 1)) {
      String currentDateString = DateFormatUtils.format(date, "yyyy-MM-dd");
      Map<String,Object> item=new HashMap<>();
      item.put("name",currentDateString);
      List<AnalysisTradeFutureUsdtProfitStatistics> analysisTradeFutureUsdtProfitStatistics1 = dateStatisticsMap
          .get(currentDateString);
      if(Objects.isNull(analysisTradeFutureUsdtProfitStatistics1)){
        analysisTradeFutureUsdtProfitStatistics1=new ArrayList<>();
      }
      Map<String, AnalysisTradeFutureUsdtProfitStatistics> dateStrategyMap = analysisTradeFutureUsdtProfitStatistics1
          .stream().collect(Collectors
              .toMap(AnalysisTradeFutureUsdtProfitStatistics::getStrategyCode, value -> value));

      for (String strategyCode : strategyCodes) {
        AnalysisTradeFutureUsdtProfitStatistics analysisTradeFutureUsdtProfitStatistics2 = dateStrategyMap
            .get(strategyCode);
        if (Objects.isNull(analysisTradeFutureUsdtProfitStatistics2)) {
          item.put(strategyCode, 0);
        } else {
          item.put(strategyCode, analysisTradeFutureUsdtProfitStatistics2.getProfit());
        }
      }
      datas.add(item);
    }
    assetChartResponse.setDatas(datas);
    return assetChartResponse;
  }
}
