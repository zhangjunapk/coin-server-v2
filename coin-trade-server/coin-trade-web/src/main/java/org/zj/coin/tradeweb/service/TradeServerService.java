package org.zj.coin.tradeweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.gson.Gson;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.trade.common.request.TransferRequest;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.tradeweb.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.tradeweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtOpenSuccessVo;
import org.zj.coin.tradeweb.helper.SymbolHelper;
import org.zj.coin.tradeweb.helper.TradeHelper;
import org.zj.coin.tradeweb.helper.WalletHelper;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@Service
public class TradeServerService {

  @Autowired
  private WalletHelper walletHelper;
  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;
  @Autowired
  private TradeService tradeService;
  @Autowired
  private SymbolHelper symbolHelper;
  @Autowired
  private OrderComponent orderComponent;
  @Autowired
  private TradeHelper tradeHelper;

  public List<TradeFutureUsdtListResponse> getTradeFutureUsdtList(Long fromId, Integer pageNum,
      Integer pageSize) {
    List<TradeFutureUsdtListResponse> result = new ArrayList<>();
    Page<TradeFutureOpenOrder> page = new Page<>();
    page.setCurrent(pageNum);
    page.setSize(pageSize);
    Page<TradeFutureOpenOrder> tradeFutureOpenOrderPage = tradeFutureOpenOrderMapper
        .selectPage(page, Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .gt(Objects.nonNull(fromId), TradeFutureOpenOrder::getId, fromId)
            .orderByAsc(TradeFutureOpenOrder::getId));
    if (Objects.isNull(tradeFutureOpenOrderPage) || CollectionUtils
        .isEmpty(tradeFutureOpenOrderPage.getRecords())) {
      return new ArrayList<>();
    }
    List<TradeFutureOpenOrder> records = tradeFutureOpenOrderPage.getRecords();
    List<String> openOrderIds = records.stream().map(TradeFutureOpenOrder::getCustomOrderId)
        .collect(Collectors.toList());
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
        Wrappers.<TradeFutureCloseOrder>lambdaQuery()
            .in(TradeFutureCloseOrder::getParentCustomOrderId, openOrderIds));
    if (!CollectionUtils.isEmpty(tradeFutureCloseOrders)) {
      Map<String, List<TradeFutureCloseOrder>> closeOrderParentMap = tradeFutureCloseOrders.stream()
          .collect(Collectors.groupingBy(TradeFutureCloseOrder::getParentCustomOrderId));
      for (TradeFutureOpenOrder record : records) {
        TradeFutureUsdtListResponse tradeFutureUsdtListResponse = new TradeFutureUsdtListResponse();
        tradeFutureUsdtListResponse.setTradeFutureOpenOrder(record);
        tradeFutureUsdtListResponse
            .setTradeFutureCloseOrderList(closeOrderParentMap.get(record.getCustomOrderId()));
        result.add(tradeFutureUsdtListResponse);
      }
    }
    return result;
  }


  public BigDecimal getFundingFree(Long userSecretId, String symbol) {
    UserSecret userSecret = configFeign.getUserSecret(userSecretId);
    if (Objects.isNull(userSecret)) {
      return BigDecimal.ZERO;
    }
    return walletHelper.getFundingAsset(userSecret, symbol);
  }

  public Boolean transfer(TransferRequest request) {
    Long userSecretId = request.getUserSecretId();
    UserSecret userSecret = configFeign.getUserSecret(userSecretId);
    if (Objects.isNull(userSecret)) {
      return false;
    }

    return walletHelper
        .transfer(userSecret, request.getStrategyCode(), request.getFromType(), request.getToType(),
            "USDT",
            request.getAmount());
  }

  /**
   * clean future orders
   *
   * @param orderIds
   * @return
   */
  public Boolean futureCleanOrders(List<String> orderIds) {
    List<TradeFutureOpenOrder> tradeFutureOpenOrders = tradeFutureOpenOrderMapper.selectList(
        Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .in(TradeFutureOpenOrder::getCustomOrderId, orderIds)
            .eq(TradeFutureOpenOrder::getChildState, TradeOrderStateEnum.WAIT.getCode()));
    if (CollectionUtils.isEmpty(tradeFutureOpenOrders)) {
      return Boolean.TRUE;
    }
    List<TradeFutureUsdtOpenSuccessVo> tradeFutureUsdtOpenSuccessVos = tradeService
        .convertToFutureSuccessVo(tradeFutureOpenOrders);
    if (CollectionUtils.isEmpty(tradeFutureUsdtOpenSuccessVos)) {
      return Boolean.FALSE;
    }
    for (TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo : tradeFutureUsdtOpenSuccessVos) {
      TradeFutureUsdtVo convert = convert(tradeFutureUsdtOpenSuccessVo);
      boolean success = tradeHelper.tradeUsdtFutureChild(convert);
      System.out.println(MessageFormat.format("clean order success:{0}", success));
      if (success) {
        childOrderCancel(convert);
      }
    }
    return Boolean.FALSE;
  }

  private void childOrderCancel(TradeFutureUsdtVo tradeFutureUsdtVo) {
    String parentCustomOrderId = tradeFutureUsdtVo.getParentCustomOrderId();
    UserSecret userSecret = configFeign.getUserSecret(tradeFutureUsdtVo.getUserSecretId());
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
        Wrappers.<TradeFutureCloseOrder>lambdaQuery()
            .eq(TradeFutureCloseOrder::getParentCustomOrderId, parentCustomOrderId));
    if (CollectionUtils.isEmpty(tradeFutureCloseOrders)) {
      return;
    }
    for (TradeFutureCloseOrder tradeFutureCloseOrder : tradeFutureCloseOrders) {
      Gson gson = new Gson();
      TradeFutureOpenOrder tradeFutureOpenOrder = gson
          .fromJson(gson.toJson(tradeFutureUsdtVo), TradeFutureOpenOrder.class);
      tradeHelper.cancelUsdtFutureCloseOrder(tradeFutureUsdtVo.getExchange(), tradeFutureOpenOrder,
          tradeFutureCloseOrder, userSecret);
    }
  }

  private TradeFutureUsdtVo convert(TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    BigDecimal latestPrice = symbolHelper.getLatestPrice(tradeFutureUsdtOpenSuccessVo.getExchange(),
        tradeFutureUsdtOpenSuccessVo.getSymbol());
    Gson gson = new Gson();
    TradeFutureUsdtVo tradeFutureUsdtVo = gson
        .fromJson(gson.toJson(tradeFutureUsdtOpenSuccessVo), TradeFutureUsdtVo.class);
    tradeFutureUsdtVo.setType("MARKET");
    String afterSide = null;
    String afterPositionSide = null;
    BigDecimal profit = null;
    if (orderComponent.isUsdtFutureLong(tradeFutureUsdtOpenSuccessVo)) {
      //开的多单
      afterSide = "SELL";
      afterPositionSide = "LONG";
      profit = latestPrice
          .subtract(tradeFutureUsdtOpenSuccessVo.getPrice())
          .divide(tradeFutureUsdtOpenSuccessVo.getPrice(),RoundingMode.FLOOR)
          .multiply(tradeFutureUsdtOpenSuccessVo.getCost())
          .multiply(new BigDecimal(tradeFutureUsdtOpenSuccessVo.getLeverage()));
    } else if (orderComponent.isUsdtFutureShort(tradeFutureUsdtOpenSuccessVo)) {
      //开的空单
      afterSide = "BUY";
      afterPositionSide = "SHORT";
      profit = tradeFutureUsdtOpenSuccessVo.getPrice()
          .subtract(latestPrice)
          .divide(tradeFutureUsdtOpenSuccessVo.getPrice(),RoundingMode.FLOOR)
          .multiply(tradeFutureUsdtOpenSuccessVo.getCost())
          .multiply(new BigDecimal(tradeFutureUsdtOpenSuccessVo.getLeverage()));
    }
    tradeFutureUsdtVo.setSide(afterSide);
    tradeFutureUsdtVo.setPositionSide(afterPositionSide);
    tradeFutureUsdtVo.setParentCustomOrderId(tradeFutureUsdtOpenSuccessVo.getCustomOrderId());
    tradeFutureUsdtVo.setCost(tradeFutureUsdtVo.getCost().add(profit));
    System.out.println("need clean cost:"+tradeFutureUsdtVo.getCost());
    return tradeFutureUsdtVo;
  }


}
