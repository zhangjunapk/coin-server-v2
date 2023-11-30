package org.zj.coin.tradeweb.helper.future.usdt.trade;

import com.alibaba.fastjson.JSON;
import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.constant.BinanceApiConstants;
import com.binance.client.exception.BinanceApiException;
import com.binance.client.model.ResponseResult;
import com.binance.client.model.enums.OrderType;
import com.binance.client.model.trade.Order;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFilledVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseSuccessVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtOpenSuccessVo;
import org.zj.coin.tradeweb.helper.LeverageHelper;
import org.zj.coin.tradeweb.helper.SymbolHelper;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;

/**
 * 币安usdt合约的交易
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class BinanceFutureUsdtTradeImpl implements IFutureUsdtTrade {

  @Autowired
  private OrderComponent orderComponent;
  @Autowired
  private LeverageHelper leverageHelper;
  @Autowired
  private ApplicationEventPublisher applicationEventPublisher;

  @Override
  public boolean doTrade(TradeFutureUsdtVo tradeFutureUsdtVo) {
    RequestOptions options;
    if(tradeFutureUsdtVo.getUserSecretId()<=0){
      //test network
      options = new RequestOptions(
          BinanceApiConstants.FUTURE_USDT_API_BASE_MOCK_URL);
    }else{
      options=new RequestOptions();
    }

    SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
        .create(tradeFutureUsdtVo.getAk(), tradeFutureUsdtVo.getSk(), options);
    JsonArray jsonArray = new JsonArray();
    //设置交易量
    setQuantity(tradeFutureUsdtVo);
    JsonObject jsonObject = convertParam(tradeFutureUsdtVo);
    jsonArray.add(jsonObject);
    try {
      log.info("提交订单到交易所,参数:{}", jsonArray);
      List<Object> objects = syncFapiRequestClient.postBatchOrders(jsonArray.toString());
      log.info("提交订单到交易所，响应:{}", JSON.toJSONString(objects));
      //发送本地消息，写表，订单表，持仓表，更新资金使用比例
      return handleTradeResponse(tradeFutureUsdtVo, objects);
    } catch (Exception e){
      e.printStackTrace();
      return false;
    }
  }

  private boolean handleTradeResponse(TradeFutureUsdtVo tradeFutureUsdtVo,List<Object> objects){
    for (Object object : objects) {
      if (object instanceof ResponseResult) {
        //交易失败
        log.info("交易失败:{}", JSON.toJSONString(object));
        return false;
      } else if (object instanceof Order) {
        Order order = (Order) object;
        Long orderId = order.getOrderId();
        String clientOrderId = order.getClientOrderId();
        //如果是开仓单成交
        if (orderComponent.isUsdtFutureOpen(tradeFutureUsdtVo)) {
          TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo = new TradeFutureUsdtOpenSuccessVo();
          BeanUtils.copyProperties(tradeFutureUsdtVo, tradeFutureUsdtOpenSuccessVo);
          tradeFutureUsdtOpenSuccessVo.setExchange(ExchangeEnum.Binance);
          //交易所那边的订单号
          tradeFutureUsdtOpenSuccessVo.setOpenOrderId(String.valueOf(orderId));
          //自定义的订单号
          tradeFutureUsdtOpenSuccessVo.setCustomOrderId(clientOrderId);
          log.info("交易成功，发送本地异步消息:{}", JSON.toJSONString(tradeFutureUsdtOpenSuccessVo));
          applicationEventPublisher.publishEvent(tradeFutureUsdtOpenSuccessVo);
        } else if (orderComponent.isUsdtFutureClose(tradeFutureUsdtVo)) {
          //平仓单成交后，要发送消息，通知写到表里面
          TradeFutureUsdtCloseSuccessVo tradeFutureUsdtCloseSuccessVo = new TradeFutureUsdtCloseSuccessVo();
          BeanUtils.copyProperties(tradeFutureUsdtVo, tradeFutureUsdtCloseSuccessVo);
          tradeFutureUsdtCloseSuccessVo.setCustomOrderId(order.getClientOrderId());
          tradeFutureUsdtCloseSuccessVo.setOpenOrderId(String.valueOf(order.getOrderId()));
          //开仓单id
          tradeFutureUsdtCloseSuccessVo
                  .setParentCustomOrderId(tradeFutureUsdtVo.getParentCustomOrderId());
          applicationEventPublisher.publishEvent(tradeFutureUsdtCloseSuccessVo);
        }
      }
    }
    return true;
  }

  @Override
  public void tryHandleFilledCloseOrder(TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder, UserSecret userSecret, Function<TradeFutureUsdtCloseFilledVo,Void> successFunction) {
    Order order = getOrder(tradeFutureOpenOrder.getSymbol(),
        tradeFutureCloseOrder.getCustomOrderId(),
        userSecret);
    if(isFilled(order)){
      TradeFutureUsdtCloseFilledVo tradeFutureUsdtCloseFilledVo = new TradeFutureUsdtCloseFilledVo();
      BeanUtils.copyProperties(tradeFutureCloseOrder,tradeFutureUsdtCloseFilledVo);
      tradeFutureUsdtCloseFilledVo.setDealTime(new Date(order.getUpdateTime()));
      successFunction.apply(tradeFutureUsdtCloseFilledVo);
    }
  }

  @Override
  public boolean cancelCloseOrder(TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder, UserSecret userSecret) {

    return cancelOrder(tradeFutureOpenOrder.getSymbol(), tradeFutureCloseOrder.getCustomOrderId(),
        userSecret);
  }

  /**
   * 取消订单
   *
   * @param customOrderId
   * @param userSecret
   * @return
   */
  private boolean cancelOrder(String symbol, String customOrderId, UserSecret userSecret) {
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

    try {
      Order order = syncFapiRequestClient.cancelOrder(symbol, null, customOrderId);
      log.info("币安取消订单结果:{}", JSON.toJSONString(order));
    }catch (BinanceApiException e){
      e.printStackTrace();
      String errType = e.getErrType();
      log.info("errType:{}",errType);
      log.info("message:{}",e.getMessage());
      if(e.getMessage().contains("-2011")){
        //order reject
        return true;
      }
      return false;
    }
    return true;
  }

  /**
   * 内部通用的，获取订单是否被成交的方法
   *
   * @param customOrderId
   * @param userSecret
   * @return
   */
  private boolean isFilled(String symbol, String customOrderId, UserSecret userSecret) {
    Order order = getOrder(symbol, customOrderId, userSecret);
    //expired or filled
    return Arrays.asList("EXPIRED", "FILLED", "CANCELED").contains(order.getStatus());
  }

  /**
   * check order filled by order
   * @param order
   * @return
   */
  private boolean isFilled(Order order){
    return Arrays.asList("EXPIRED", "FILLED", "CANCELED").contains(order.getStatus());
  }


  public Order getOrder(String symbol, String customOrderId, UserSecret userSecret) {
    try {
      RequestOptions options;
      if(userSecret.getId()<=0){
        //test network
        options = new RequestOptions(
            BinanceApiConstants.FUTURE_USDT_API_BASE_MOCK_URL);
      }else{
        options=new RequestOptions();
      }
      SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
          .create(userSecret.getAk(), userSecret.getSk(), options);
      //找不到订单会报错，怀疑币安会删订单数据
      Order order = syncFapiRequestClient.getOrder(symbol, null, customOrderId);
      //根据订单状态，返回
      String status = order.getStatus();
      log.info("orderId:{},symbol:{},status:{}", customOrderId, symbol, status);
      return order;
    } catch (Exception e) {
      e.printStackTrace();
      return new Order();
    }
  }


  /**
   * 下单参数转换
   *
   * @param item
   * @return
   */
  private JsonObject convertParam(TradeFutureUsdtVo item) {
    JsonObject jsonObject = new JsonObject();
    jsonObject.addProperty("symbol", item.getSymbol());
    jsonObject.addProperty("side", item.getSide());
    jsonObject.addProperty("positionSide", item.getPositionSide());
    jsonObject.addProperty("type", item.getType());
    jsonObject.addProperty("newClientOrderId", item.getCustomOrderId());
    jsonObject.addProperty("quantity", String.valueOf(item.getQuantity()));
    if (Objects.equals(item.getType(), OrderType.LIMIT.toString())) {
      jsonObject.addProperty("timeInForce", "GTC");
      jsonObject.addProperty("price", String.valueOf(item.getPrice()));
    }
    //止损止盈单子要设置stop_price
    if (Objects.equals(item.getType(), OrderType.STOP_MARKET.toString())
        || (Objects.equals(item.getType(), OrderType.TAKE_PROFIT_MARKET.toString()))) {
      jsonObject.addProperty("stopPrice", String.valueOf(item.getPrice()));
    }
    return jsonObject;
  }


  @Autowired
  private SymbolHelper symbolHelper;

  /**
   * 转换quantity
   *
   * @param param
   * @return
   */
  private void setQuantity(TradeFutureUsdtVo param) {
    //交易量计算，本次交易的usdt价值/价格
    String type = param.getType();
    ExchangeEnum exchange = param.getExchange();
    BigDecimal latestPrice = symbolHelper.getLatestPrice(exchange, param.getSymbol());
    //四舍五入
    Symbol symbol = symbolHelper.getSymbol(param.getSymbol());
    Integer quantityPrecision = symbol.getQuantityPrecision();
    //设置小数点位数
    log.info("获取交易对的quantity小数点位数:{},quantity位数是:{}", param.getSymbol(), quantityPrecision);

    //计算quantity
    Integer leverage = getLeverage(param);
    param.setLeverage(leverage);
    BigDecimal cost = param.getCost();
    BigDecimal multiplyLeverage = cost.multiply(BigDecimal.valueOf(leverage));
    BigDecimal quantity = BigDecimal.ZERO;
    if (Objects.equals("LIMIT", type)) {
      if (Objects.isNull(param.getPrice())) {
        param.setPrice(latestPrice);
        quantity = multiplyLeverage.divide(latestPrice, quantityPrecision, RoundingMode.DOWN);
        log.info("计算quantity,交易对:{},杠杆:{},价格:{},保证金:{},最终quantity:{}", param.getSymbol(), leverage,
            latestPrice, cost,
            quantity);
      } else {
        //直接用传过来的价格来计算quantity
        quantity = multiplyLeverage.divide(param.getPrice(), quantityPrecision, RoundingMode.DOWN);
        log.info("计算quantity,交易对:{},杠杆:{},价格:{},保证金:{},最终quantity:{}", param.getSymbol(), leverage,
            param.getPrice(), cost,
            quantity);
      }
    } else if (Objects.equals("MARKET", type)) {
      quantity = multiplyLeverage.divide(latestPrice, quantityPrecision, RoundingMode.DOWN);

      log.info("计算quantity,交易对:{},杠杆:{},价格:{},保证金:{},最终quantity:{}", param.getSymbol(), leverage,
          latestPrice, cost,
          quantity);
      if (Objects.isNull(param.getPrice())) {
        param.setPrice(latestPrice);
      }
    } else if (Objects.equals("TAKE_PROFIT_MARKET", type)) {
      //市价止盈单的quantity设置
      quantity = multiplyLeverage.divide(param.getPrice(), quantityPrecision, RoundingMode.DOWN);
    } else if (Objects.equals("STOP_MARKET", type)) {
      //市价止损单的quantity设置
      quantity = multiplyLeverage.divide(param.getPrice(), quantityPrecision, RoundingMode.DOWN);
    }
    param.setQuantity(quantity);

  }

  /**
   * 获取杠杆
   *
   * @param param
   * @return
   */
  private Integer getLeverage(TradeFutureUsdtVo param) {
    UserSecret userSecret = new UserSecret();
    userSecret.setId(param.getUserSecretId());
    userSecret.setExchange(param.getExchange().getCode());
    userSecret.setAk(param.getAk());
    userSecret.setSk(param.getSk());
    log.info("获取用户杠杆,参数:{},交易对:{}", JSON.toJSONString(userSecret), param.getSymbol());
    Integer leverage = leverageHelper.getLeverage(userSecret, param.getSymbol());
    log.info("获取到交易对信息:{}", leverage);
    return leverage;
  }


  @Override
  public ExchangeEnum accept() {
    return ExchangeEnum.Binance;
  }

}
