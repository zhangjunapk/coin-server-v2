package org.zj.coin.tradeweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.binance.client.model.market.SymbolPrice;
import com.google.gson.Gson;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.sdk.redis.component.RedisComponent;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.tradeweb.config.MockTradeConfig;
import org.zj.coin.tradeweb.config.MockTradeConfig.Account;
import org.zj.coin.tradeweb.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.tradeweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFailVo;
import org.zj.coin.tradeweb.helper.SymbolHelper;
import org.zj.coin.tradeweb.constant.ExchangeEnum;
import org.zj.coin.tradeweb.constant.RedisKeyConstant;
import org.zj.coin.tradeweb.helper.TradeHelper;

/**
 * @author ZhangJun
 */
@Slf4j
@Service
public class OrderService {

  @Autowired
  private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;
  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private TradeHelper tradeHelper;
  @Autowired
  private ApplicationEventPublisher applicationEventPublisher;
  @Autowired
  private RedisComponent<String> redisComponent;
  @Autowired
  private SymbolHelper symbolHelper;
  @Autowired
  private OrderComponent orderComponent;
  @Autowired
  private MockTradeConfig mockTradeConfig;

  /**
   * 检测usdt平仓单是否交易成功 交易成功修改状态，更新持仓信息(清掉)
   */
  public void processUsdtFutureCloseOrder() {
    //开仓单订单列表
    List<TradeFutureOpenOrder> tradeFutureOpenOrders = tradeFutureOpenOrderMapper
        .selectList(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .eq(TradeFutureOpenOrder::getChildState, TradeOrderStateEnum.WAIT.getCode()));

    if(CollectionUtils.isEmpty(tradeFutureOpenOrders)){
      return;
    }

    List<String> openOrderCustomIds = tradeFutureOpenOrders.stream().map(TradeFutureOpenOrder::getCustomOrderId).collect(Collectors.toList());
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
            Wrappers.<TradeFutureCloseOrder>lambdaQuery().in(TradeFutureCloseOrder::getParentCustomOrderId, openOrderCustomIds));
    if (CollectionUtils.isEmpty(tradeFutureCloseOrders)) {
      return;
    }

    Map<String, TradeFutureOpenOrder> tradeFutureOpenOrderMap = tradeFutureOpenOrders.stream()
        .collect(
            Collectors.toMap(TradeFutureOpenOrder::getCustomOrderId,
                tradeFutureOpenOrder -> tradeFutureOpenOrder));

    List<Long> userSecretIds = tradeFutureOpenOrders.stream().map(TradeFutureOpenOrder::getUserSecretId)
        .distinct()
        .collect(Collectors.toList());
    List<UserSecret> userSecrets = configFeign.getUserSecrets(userSecretIds);

    Map<Long, UserSecret> userSecretMap = userSecrets.stream()
        .collect(Collectors.toMap(UserSecret::getId, userSecret -> userSecret));

    Set<String> dealCloseOrderParentCustomIds=new HashSet<>();
    for (TradeFutureCloseOrder tradeFutureCloseOrder : tradeFutureCloseOrders) {
      //continue when check other child order
      if(dealCloseOrderParentCustomIds.contains(tradeFutureCloseOrder.getParentCustomOrderId())){
        continue;
      }
      String openOrderId = tradeFutureCloseOrder.getParentCustomOrderId();
      TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureOpenOrderMap.get(openOrderId);
      Long userSecretId = tradeFutureOpenOrder.getUserSecretId();
      UserSecret userSecret = userSecretMap.get(userSecretId);
      if(Objects.isNull(userSecret)){
        if(userSecretId<=0){
          Account usdt = mockTradeConfig.getFuture().getUsdt();
          userSecret=new UserSecret();
          userSecret.setId(userSecretId);
          userSecret.setUserId(userSecretId);
          userSecret.setAk(usdt.getAk());
          userSecret.setSk(usdt.getSk());
          userSecret.setExchange(usdt.getExchange());
        }else{
          log.info("cant found account:{}",userSecretId);
          continue;
        }
      }
      ExchangeEnum of = ExchangeEnum.of(userSecret.getExchange());

      tradeHelper
          .tryHandleUsdtFutureCloseOrderFilled(of, tradeFutureOpenOrder, tradeFutureCloseOrder,
              userSecret, tradeFutureUsdtCloseFilledVo -> {
                dealCloseOrderParentCustomIds.add(tradeFutureCloseOrder.getParentCustomOrderId());
                log.info("closeOrder deal id:{}", tradeFutureCloseOrder.getCustomOrderId());
                applicationEventPublisher.publishEvent(tradeFutureUsdtCloseFilledVo);
                return null;
              });
    }
  }

  /**
   * 获取redis队列中失败的平仓订单
   */
  public void checkUsdtFutureCloseFailOrder() {
    HashOperations<String, String, String> hashOperations = redisComponent
        .opsForHash();
    ExchangeEnum[] values = ExchangeEnum.values();
    for (ExchangeEnum exchangeEnum : values) {
      log.info("处理交易所:{}", exchangeEnum.name());
      handleExchangeFailCloseOrder(hashOperations, exchangeEnum);
    }

  }

  /**
   * 处理每个交易所下面的key
   *
   * @param hashOperations
   * @param exchangeEnum
   */
  private void handleExchangeFailCloseOrder(
      HashOperations<String, String, String> hashOperations,
      ExchangeEnum exchangeEnum) {
    List<SymbolPrice> latestPrice = symbolHelper.getLatestPrice(exchangeEnum);
    if (CollectionUtils.isEmpty(latestPrice)) {
      return;
    }
    Map<String, SymbolPrice> symbolPriceMap = latestPrice.stream()
        .collect(Collectors.toMap(SymbolPrice::getSymbol, symbolPrice -> symbolPrice));

    String name = MessageFormat.format(RedisKeyConstant.FATURE_USDT_FAIL_KEY, exchangeEnum.name());
    Set<String> keys = hashOperations.keys(name);
    for (String key : keys) {
      String value = hashOperations.get(name, key);
      TradeFutureUsdtCloseFailVo tradeFutureUsdtCloseFailVo = new Gson()
          .fromJson(value, TradeFutureUsdtCloseFailVo.class);
      if (Objects.isNull(tradeFutureUsdtCloseFailVo)) {
        continue;
      }
      //处理每个平仓item
      handleCleanItem(tradeFutureUsdtCloseFailVo, symbolPriceMap, hashOperations, name, key);
    }
  }

  /**
   * 处理每个平仓订单item
   *
   * @param tradeFutureUsdtCloseFailVo
   * @param symbolPriceMap
   * @param hashOperations
   * @param name
   * @param key
   */
  private void handleCleanItem(TradeFutureUsdtCloseFailVo tradeFutureUsdtCloseFailVo,
      Map<String, SymbolPrice> symbolPriceMap,
      HashOperations<String, String, String> hashOperations, String name, String key) {

    //get parent open order state
    String parentCustomOrderId = tradeFutureUsdtCloseFailVo.getParentCustomOrderId();
    TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureOpenOrderMapper.selectOne(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .eq(TradeFutureOpenOrder::getCustomOrderId, parentCustomOrderId));

    if(Objects.nonNull(tradeFutureOpenOrder)&&Objects.equals(tradeFutureOpenOrder.getChildState(), TradeOrderStateEnum.Filled.getCode())){
      log.info("openOrder child has bean deal:{}",parentCustomOrderId);
      return;
    }
    String symbol = tradeFutureUsdtCloseFailVo.getSymbol();
    SymbolPrice symbolPrice = symbolPriceMap.get(symbol);
    boolean usdtFutureCloseLong = orderComponent.isUsdtFutureCloseLong(tradeFutureUsdtCloseFailVo);
    boolean needClean;
    if (usdtFutureCloseLong) {
      //平多单
      if (orderComponent.isProfitCloseOrder(tradeFutureUsdtCloseFailVo)) {
        //平多止盈，当前价格>=自己指定的价格就平仓
        log.info("判断是否平多止盈，交易对:{},当前最新价格:{}>=参数需要价格:{}，才需要平仓",
            tradeFutureUsdtCloseFailVo.getSymbol(),
            symbolPrice.getPrice(), tradeFutureUsdtCloseFailVo.getPrice());

        needClean = symbolPrice.getPrice().compareTo(tradeFutureUsdtCloseFailVo.getPrice()) >= 0;
      } else {
        //平多止损，当前价格<=自己指定的价格就平仓
        log.info("判断平多止损，交易对:{},当前最新价格:{}<=参数需要价格:{}，才需要平仓", tradeFutureUsdtCloseFailVo.getSymbol(),
            symbolPrice.getPrice(), tradeFutureUsdtCloseFailVo.getPrice());

        needClean = symbolPrice.getPrice().compareTo(tradeFutureUsdtCloseFailVo.getPrice()) <= 0;
      }
    } else {
      //平空单
      if (orderComponent.isProfitCloseOrder(tradeFutureUsdtCloseFailVo)) {
        log.info("判断平空止盈，交易对:{},当前最新价格:{}<=参数需要价格:{}，才需要平仓", tradeFutureUsdtCloseFailVo.getSymbol(),
            symbolPrice.getPrice(), tradeFutureUsdtCloseFailVo.getPrice());
        //平空止盈,当前价格<=自己指定的就平仓
        needClean = symbolPrice.getPrice().compareTo(tradeFutureUsdtCloseFailVo.getPrice()) <= 0;
      } else {
        log.info("判断平空止损，交易对:{},当前最新价格:{}>=参数价格{}，才需要平仓", tradeFutureUsdtCloseFailVo.getSymbol(),
            symbolPrice.getPrice(), tradeFutureUsdtCloseFailVo.getPrice());
        //平空止损，当前价格>=自己指定的价格就平仓
        needClean = symbolPrice.getPrice().compareTo(tradeFutureUsdtCloseFailVo.getPrice()) >= 0;
      }
    }
    if (needClean) {
      log.info("需要平仓,移除key:{},{}", name, key);
      //必须移除，因为下面的trade方法，如果平仓失败，会再次插入
      hashOperations.delete(name, key);
      //直接用当前最新进行平仓
      tradeFutureUsdtCloseFailVo.setPrice(symbolPrice.getPrice());
      //进行平仓，里面有校验，如果还是交易失败会再次加入至redis队列
      ExchangeEnum exchange = tradeFutureUsdtCloseFailVo.getExchange();
      tradeHelper.trade(exchange, tradeFutureUsdtCloseFailVo);
    }
  }
}
