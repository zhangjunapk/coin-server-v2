package org.zj.coin.tradeweb.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.binance.client.model.enums.OrderType;
import com.google.gson.Gson;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.Symbol;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.sdk.redis.component.RedisComponent;
import org.zj.coin.trade.common.constant.ContractTypeEnum;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.trade.common.po.TradeFuturePosition;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.tradeweb.constant.RedisKeyConstant;
import org.zj.coin.tradeweb.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.tradeweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeweb.dao.TradeFuturePositionMapper;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFailVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFilledVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseSuccessVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtOpenSuccessVo;
import org.zj.coin.tradeweb.helper.LeverageHelper;
import org.zj.coin.tradeweb.helper.SymbolHelper;
import org.zj.coin.tradeweb.helper.TradeHelper;
import org.zj.coin.tradeweb.helper.WalletHelper;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

/**
 * 交易服务
 *
 * @author ZhangJun
 */
@Slf4j
@Service
public class TradeService {

  @Autowired
  private OrderComponent orderComponent;
  @Autowired
  private TradeHelper tradeHelper;
  @Autowired
  private SymbolHelper symbolHelper;
  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private TradeFuturePositionMapper tradeFuturePositionMapper;
  @Autowired
  private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;
  @Autowired
  private LeverageHelper leverageHelper;
  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private RedisComponent redisComponent;
  @Autowired
  private WalletHelper walletHelper;

  /**
   * usdt合约下单成功后，提交止盈单
   *
   * @param tradeFutureUsdtOpenSuccessVo
   */
  public void processUsdtFutureProfitOrder(
      TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    log.info("止盈单下单");
    BigDecimal profitRate = tradeFutureUsdtOpenSuccessVo.getProfitRate();
    if (Objects.isNull(profitRate)) {
      log.info("没有设置止盈比例，不下止盈单");
      return;
    }
    if (!(Objects.equals(tradeFutureUsdtOpenSuccessVo.getType(), "LIMIT")
        || Objects.equals(tradeFutureUsdtOpenSuccessVo.getType(), "MARKET"))) {
      log.info("开仓单才需要设置止损止盈");
      return;
    }
    BigDecimal originPrice = tradeFutureUsdtOpenSuccessVo.getPrice();
    BigDecimal originCost = tradeFutureUsdtOpenSuccessVo.getCost();
    BigDecimal afterPrice = BigDecimal.ONE;
    String afterSide = null;
    String afterPositionSide = null;
    BigDecimal afterCost = null;
    if (orderComponent.isUsdtFutureLong(tradeFutureUsdtOpenSuccessVo)) {
      //开的多单
      //多单止盈，价格上调
      afterPrice = originPrice.multiply(BigDecimal.ONE.add(profitRate));
      afterSide = "SELL";
      afterPositionSide = "LONG";
      afterCost = originCost.multiply(BigDecimal.ONE.add(profitRate));
      log.info("多单，止盈的价格上调,从{}上调至:{}", originPrice, afterPrice);
    } else if (orderComponent.isUsdtFutureShort(tradeFutureUsdtOpenSuccessVo)) {
      //开的空单
      afterPrice = originPrice.multiply(BigDecimal.ONE.subtract(profitRate));
      afterSide = "BUY";
      afterPositionSide = "SHORT";
      afterCost = originCost.multiply(BigDecimal.ONE.subtract(profitRate));
      log.info("空单，止盈的价格下调,从{}下调至:{}", originPrice, afterPrice);
    }
    Symbol symbol = symbolHelper.getSymbol(tradeFutureUsdtOpenSuccessVo.getSymbol());
    //价格精度调整
    afterPrice = afterPrice.setScale(symbol.getPricePrecision(), RoundingMode.DOWN);

    Gson gson = new Gson();
    TradeFutureUsdtVo tradeFutureUsdtVo = gson.fromJson(gson.toJson(tradeFutureUsdtOpenSuccessVo), TradeFutureUsdtVo.class);
    //止盈单
    tradeFutureUsdtVo.setType("TAKE_PROFIT_MARKET");
    tradeFutureUsdtVo.setPrice(afterPrice);
    tradeFutureUsdtVo.setSide(afterSide);
    tradeFutureUsdtVo.setPositionSide(afterPositionSide);
    tradeFutureUsdtVo.setCost(afterCost);
    //设置这个止盈单的父id为开仓单的自定义订单id
    tradeFutureUsdtVo.setParentCustomOrderId(tradeFutureUsdtOpenSuccessVo.getCustomOrderId());

    tradeHelper.tradeUsdtFutureChild(tradeFutureUsdtVo);
  }

  /**
   * usdt止损单下单
   *
   * @param tradeFutureUsdtOpenSuccessVo
   */
  public void processUsdtFutureStopOrder(
      TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    log.info("止损单下单");
    BigDecimal stopRate = tradeFutureUsdtOpenSuccessVo.getStopRate();
    if (Objects.isNull(stopRate)) {
      log.info("没有设置止损比例，不下止损单");
      return;
    }
    if (!(Objects.equals(tradeFutureUsdtOpenSuccessVo.getType(), "LIMIT")
        || Objects.equals(tradeFutureUsdtOpenSuccessVo.getType(), "MARKET"))) {
      log.info("开仓单才需要设置止损止盈");
      return;
    }
    BigDecimal originPrice = tradeFutureUsdtOpenSuccessVo.getPrice();
    BigDecimal originCost = tradeFutureUsdtOpenSuccessVo.getCost();
    BigDecimal afterPrice = BigDecimal.ONE;
    String afterSide = null;
    String afterPositionSide = null;
    BigDecimal afterCost = null;
    if (orderComponent.isUsdtFutureLong(tradeFutureUsdtOpenSuccessVo)) {
      //开的多单
      //多单止盈，价格上调
      afterPrice = originPrice.multiply(BigDecimal.ONE.subtract(stopRate));
      afterSide = "SELL";
      afterPositionSide = "LONG";
      afterCost = originCost.multiply(BigDecimal.ONE.subtract(stopRate));
      log.info("多单，止盈的价格上调,从{}上调至:{}", originPrice, afterPrice);
    } else if (orderComponent.isUsdtFutureShort(tradeFutureUsdtOpenSuccessVo)) {
      //开的空单
      afterPrice = originPrice.multiply(BigDecimal.ONE.add(stopRate));
      afterSide = "BUY";
      afterPositionSide = "SHORT";
      afterCost = originCost.multiply(BigDecimal.ONE.add(stopRate));
      log.info("空单，止盈的价格下调,从{}下调至:{}", originPrice, afterPrice);
    }

    Symbol symbol = symbolHelper.getSymbol(tradeFutureUsdtOpenSuccessVo.getSymbol());
    //价格精度调整
    afterPrice = afterPrice.setScale(symbol.getPricePrecision(), RoundingMode.DOWN);

    Gson gson = new Gson();
    TradeFutureUsdtVo tradeFutureUsdtVo = gson.fromJson(gson.toJson(tradeFutureUsdtOpenSuccessVo), TradeFutureUsdtVo.class);

    //止损单
    tradeFutureUsdtVo.setType("STOP_MARKET");
    tradeFutureUsdtVo.setPrice(afterPrice);
    tradeFutureUsdtVo.setSide(afterSide);
    tradeFutureUsdtVo.setPositionSide(afterPositionSide);
    tradeFutureUsdtVo.setCost(afterCost);
    //设置他爹为开仓单的自定义订单id
    tradeFutureUsdtVo.setParentCustomOrderId(tradeFutureUsdtOpenSuccessVo.getCustomOrderId());

    tradeHelper.tradeUsdtFutureChild(tradeFutureUsdtVo);
  }

  /**
   * 下单成功，执行后续操作
   *
   * @param tradeFutureUsdtOpenSuccessVo
   */
  public void handleFutureOpenOrderSuccess(
      TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    String type = tradeFutureUsdtOpenSuccessVo.getType();
    if (Objects.equals("LIMIT", type) || Objects.equals("MARKET", type)) {
      //开仓单
      saveFutureOpenOrder(tradeFutureUsdtOpenSuccessVo);
      updateFutureOpenPosition(tradeFutureUsdtOpenSuccessVo);
      updateFreezeBalance(tradeFutureUsdtOpenSuccessVo);
    }
  }

  /**
   * update freeze balance
   * @param tradeFutureUsdtOpenSuccessVo
   */
  private void updateFreezeBalance(TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo) {
    Long userSecretId = tradeFutureUsdtOpenSuccessVo.getUserSecretId();
    String strategyCode = tradeFutureUsdtOpenSuccessVo.getStrategyCode();
    BigDecimal cost = tradeFutureUsdtOpenSuccessVo.getCost().negate();
    log.info("trade success ,update freeze balance,userSecretId:{}.strategyCode:{},cost:{}",userSecretId,strategyCode,cost);
    walletHelper.incrFreezeAmount(ContractTypeEnum.FUTURE_U.getCode(), userSecretId,strategyCode,cost);
  }

  /**
   * 止盈止损单成交
   *
   * @param tradeFutureUsdtCloseSuccessVo
   */
  public void handleFutureCloseOrderSuccess(
      TradeFutureUsdtCloseSuccessVo tradeFutureUsdtCloseSuccessVo) {
    String type = tradeFutureUsdtCloseSuccessVo.getType();
    if (Objects.equals("TAKE_PROFIT_MARKET", type) || Objects.equals("STOP_MARKET", type)) {
      //插入到平仓单表里面
      TradeFutureCloseOrder tradeFutureCloseOrder = new TradeFutureCloseOrder();
      BeanUtils.copyProperties(tradeFutureUsdtCloseSuccessVo, tradeFutureCloseOrder);
      tradeFutureCloseOrder.setState(TradeOrderStateEnum.WAIT.getCode());
      tradeFutureCloseOrder.setType(tradeFutureUsdtCloseSuccessVo.getType());
      tradeFutureCloseOrderMapper.insert(tradeFutureCloseOrder);
    }
  }


  /**
   * 保存订单
   *
   * @param param
   */
  private void saveFutureOpenOrder(TradeFutureUsdtOpenSuccessVo param) {
    String type = param.getType();
    TradeFutureOpenOrder tradeFutureOpenOrder = new TradeFutureOpenOrder();
    BeanUtils.copyProperties(param, tradeFutureOpenOrder);
    if (Objects.equals("MARKET", type)) {
      //已成交
      tradeFutureOpenOrder.setState(TradeOrderStateEnum.Filled.getCode());
    } else if (Objects.equals("LIMIT", type)) {
      //未成交，在挂单
      tradeFutureOpenOrder.setState(TradeOrderStateEnum.WAIT.getCode());
    }
    UserSecret userSecret = new UserSecret();
    userSecret.setId(param.getUserSecretId());
    userSecret.setAk(param.getAk());
    userSecret.setSk(param.getSk());
    userSecret.setExchange(param.getExchange().getCode());
    tradeFutureOpenOrder.setDealTime(new Date());
    tradeFutureOpenOrder.setChildState(TradeOrderStateEnum.WAIT.getCode());
    tradeFutureOpenOrderMapper.insert(tradeFutureOpenOrder);
  }

  /**
   * 更新持仓信息
   *
   * @param param
   */
  private void updateFutureOpenPosition(TradeFutureUsdtOpenSuccessVo param) {
    //开仓单成交后，更新持仓信息
    TradeFuturePosition tradeFuturePosition = tradeFuturePositionMapper
        .selectOne(Wrappers.<TradeFuturePosition>lambdaQuery()
            .eq(TradeFuturePosition::getUserSecretId, param.getUserSecretId())
            .eq(TradeFuturePosition::getStrategyCode, param.getStrategyCode())
            .eq(TradeFuturePosition::getPositionSide, param.getPositionSide())
            .eq(TradeFuturePosition::getSymbol, param.getSymbol()));

    if (Objects.isNull(tradeFuturePosition)) {
      TradeFuturePosition tradeFuturePositionInsert = new TradeFuturePosition();
      tradeFuturePositionInsert.setUserSecretId(param.getUserSecretId());
      tradeFuturePositionInsert.setStrategyCode(param.getStrategyCode());
      tradeFuturePositionInsert.setPositionSide(param.getPositionSide());
      tradeFuturePositionInsert.setSymbol(param.getSymbol());
      tradeFuturePositionInsert.setAvgPrice(param.getPrice());
      tradeFuturePositionInsert.setMarginAsset(param.getCost());
      tradeFuturePositionMapper.insert(tradeFuturePositionInsert);
    } else {
      //本次交易的仓位价值
      tradeFuturePosition.setMarginAsset(tradeFuturePosition.getMarginAsset().add(param.getCost()));
      tradeFuturePositionMapper.updateById(tradeFuturePosition);
    }
  }

  /**
   * 平仓单已经被成交，仓位持仓信息减去
   *
   * @param param
   */
  public void handleFutureCloseOrderFilled(TradeFutureUsdtCloseFilledVo param) {
    //handle order position
    handleFutureCloseOrderFilledOrderPosition(param);
    //handle rate
    handleFutureCloseOrderFilledAssetRate(param);
    //put it in redis
    handleFutureCloseOrderFilledRedis(param);
  }

  /**
   * put in redis
   * @param param
   */

  private void handleFutureCloseOrderFilledRedis(TradeFutureUsdtCloseFilledVo param) {
    String parentCustomOrderId = param.getParentCustomOrderId();
    TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureOpenOrderMapper.selectOne(
        Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .eq(TradeFutureOpenOrder::getCustomOrderId, parentCustomOrderId));
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
        Wrappers.<TradeFutureCloseOrder>lambdaQuery()
            .eq(TradeFutureCloseOrder::getParentCustomOrderId, parentCustomOrderId));
    TradeFutureUsdtListResponse tradeFutureUsdtListResponse = new TradeFutureUsdtListResponse();
    tradeFutureUsdtListResponse.setTradeFutureOpenOrder(tradeFutureOpenOrder);
    tradeFutureUsdtListResponse.setTradeFutureCloseOrderList(tradeFutureCloseOrders);
    log.info("close order filled ,put it into redis:{}",JSON.toJSONString(tradeFutureUsdtListResponse));
    redisComponent.listOpsPush(org.zj.coin.anlysisapicommon.constant.RedisKeyConstant.USER_TRADE_FUTURE_USDT_FILLED,tradeFutureUsdtListResponse);
  }

  /**
   * handle order state position
   * @param param
   */
  private void handleFutureCloseOrderFilledOrderPosition(TradeFutureUsdtCloseFilledVo param){

    String parentCustomOrderId = param.getParentCustomOrderId();
    TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureOpenOrderMapper
            .selectOne(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
                    .eq(TradeFutureOpenOrder::getCustomOrderId, parentCustomOrderId));
    TradeFuturePosition tradeFuturePosition = tradeFuturePositionMapper
            .selectOne(Wrappers.<TradeFuturePosition>lambdaQuery()
                    .eq(TradeFuturePosition::getUserSecretId, tradeFutureOpenOrder.getUserSecretId())
                    .eq(TradeFuturePosition::getStrategyCode, tradeFutureOpenOrder.getStrategyCode())
                    .eq(TradeFuturePosition::getSymbol, tradeFutureOpenOrder.getSymbol())
                    .eq(TradeFuturePosition::getPositionSide, tradeFutureOpenOrder.getPositionSide()));
    if (Objects.nonNull(tradeFuturePosition)) {
      BigDecimal marginAsset = tradeFuturePosition.getMarginAsset();
      BigDecimal afterMarginAsset = marginAsset.subtract(tradeFutureOpenOrder.getCost());

      log.info("当前持仓:{},止损单填充的保证金:{},持仓更新后:{}", marginAsset, tradeFutureOpenOrder.getCost(),
              afterMarginAsset);

      tradeFuturePosition.setMarginAsset(afterMarginAsset);
      tradeFuturePositionMapper.updateById(tradeFuturePosition);
    }
    //这个平仓单设置状态为已成交
    TradeFutureCloseOrder tradeFutureCloseOrder = tradeFutureCloseOrderMapper
            .selectById(param.getId());
    if (Objects.nonNull(tradeFutureCloseOrder)) {
      tradeFutureCloseOrder.setState(TradeOrderStateEnum.Filled.getCode());
      //平仓单成交时间
      tradeFutureCloseOrder.setDealTime(new Date());
      log.info("closeOrder set state,id:{},state:{}",tradeFutureCloseOrder.getCustomOrderId(),tradeFutureCloseOrder.getState());
      tradeFutureCloseOrderMapper.updateById(tradeFutureCloseOrder);
    }
    //获取用户秘钥信息
    UserSecret userSecret;
    Long userSecretId = tradeFutureOpenOrder.getUserSecretId();
    if (userSecretId > 0) {
      userSecret = configFeign.getUserSecret(userSecretId);
    } else {
      //mock future usdt account
      userSecret = tradeHelper.getMockFutureUsdtAccount();
    }

    Integer exchange = userSecret.getExchange();
    ExchangeEnum of = ExchangeEnum.of(exchange);
    //获取这个开仓单的另一个订单，然后取消
    TradeFutureCloseOrder otherCloseOrder = tradeFutureCloseOrderMapper
            .getOtherCloseOrder(tradeFutureOpenOrder.getCustomOrderId(), param.getCustomOrderId());
    if (Objects.nonNull(otherCloseOrder)) {
      //取消另一个平仓单
      boolean b = tradeHelper
              .cancelUsdtFutureCloseOrder(of, tradeFutureOpenOrder, otherCloseOrder, userSecret);
      if (b) {
        otherCloseOrder.setState(TradeOrderStateEnum.Cancel.getCode());
        //平仓时间
        otherCloseOrder.setDealTime(new Date());
        log.info("closeOrder set state,id:{},state:{}",otherCloseOrder.getCustomOrderId(),otherCloseOrder.getState());
        tradeFutureCloseOrderMapper.updateById(otherCloseOrder);

        //update open order child state to all done
        tradeFutureOpenOrder.setChildState(TradeOrderStateEnum.Filled.getCode());
        tradeFutureOpenOrderMapper.updateById(tradeFutureOpenOrder);
      }
    }else{
      //other order in redis
      //or not set
      tradeFutureOpenOrder.setChildState(TradeOrderStateEnum.Filled.getCode());
      tradeFutureOpenOrderMapper.updateById(tradeFutureOpenOrder);
    }
  }

  /**
   * set asset rate when close order deal
   * @param param
   */
  private void handleFutureCloseOrderFilledAssetRate(TradeFutureUsdtCloseFilledVo param){
    OrderType lookup = OrderType.lookup(param.getType());
    String parentCustomOrderId = param.getParentCustomOrderId();
    TradeFutureOpenOrder tradeFutureOpenOrder = tradeFutureOpenOrderMapper.selectOne(Wrappers.<TradeFutureOpenOrder>lambdaQuery().eq(TradeFutureOpenOrder::getCustomOrderId, parentCustomOrderId));
    if(Objects.isNull(tradeFutureOpenOrder)){
      log.info("open order not found:{}",param.getParentCustomOrderId());
      return;
    }
    double incrAssetRate=0D;
    if(Arrays.asList(OrderType.TAKE_PROFIT,OrderType.TAKE_PROFIT_MARKET).contains(lookup)){
      //profit order deal
      incrAssetRate=0.05D;
    }else if(Arrays.asList(OrderType.STOP,OrderType.STOP_MARKET).contains(lookup)){
      //stop order deal
      incrAssetRate=-0.05D;
    }
    UpdateAssetRateParam updateAssetRateParam = new UpdateAssetRateParam();
    updateAssetRateParam.setUserSecretId(tradeFutureOpenOrder.getUserSecretId());
    updateAssetRateParam.setStrategyCode(tradeFutureOpenOrder.getStrategyCode());
    updateAssetRateParam.setRateIncr(incrAssetRate);
    log.info("close order deal ,customOrderId:{},type:{}",param.getCustomOrderId(),param.getType());
    log.info("incr asset rate:{}",incrAssetRate);
    configFeign.incrAssetRate(updateAssetRateParam);
  }


  /**
   * 平仓单提交失败，写入到redis，自动任务轮训执行
   *
   * @param param
   */
  public void handleFutureCloseFailOrder(TradeFutureUsdtCloseFailVo param) {
    log.info("写入至redis平仓订单失败队列:{}", JSON.toJSONString(param));
    String redisKey = MessageFormat
        .format(RedisKeyConstant.FATURE_USDT_FAIL_KEY, param.getExchange().name());
    redisComponent.hashOpsPut(redisKey, param.getCustomOrderId(), new Gson().toJson(param));
  }


  public List<TradeFutureUsdtOpenSuccessVo> convertToFutureSuccessVo(
      List<TradeFutureOpenOrder> tradeFutureOpenOrders) {
    if (CollectionUtils.isEmpty(tradeFutureOpenOrders)) {
      return new ArrayList<>();
    }
    List<Long> userSecretIds = tradeFutureOpenOrders.stream()
        .map(TradeFutureOpenOrder::getUserSecretId)
        .collect(Collectors.toList());
    List<UserSecret> userSecrets = configFeign.getUserSecrets(userSecretIds);
    if (CollectionUtils.isEmpty(userSecrets)) {
      return new ArrayList<>();
    }
    Map<Long, UserSecret> userSecretMap = userSecrets.stream()
        .collect(Collectors.groupingBy(UserSecret::getId,
            Collectors.collectingAndThen(Collectors.toList(), list -> list.get(0))));

    Gson gson = new Gson();
    List<TradeFutureUsdtOpenSuccessVo> result = new ArrayList<>();
    for (TradeFutureOpenOrder tradeFutureOpenOrder : tradeFutureOpenOrders) {
      TradeFutureUsdtOpenSuccessVo tradeFutureUsdtOpenSuccessVo = gson
          .fromJson(gson.toJson(tradeFutureOpenOrder), TradeFutureUsdtOpenSuccessVo.class);
      Long userSecretId = tradeFutureOpenOrder.getUserSecretId();
      UserSecret userSecret = userSecretMap.getOrDefault(userSecretId, new UserSecret());
      BeanUtils.copyProperties(userSecret, tradeFutureUsdtOpenSuccessVo);
      tradeFutureUsdtOpenSuccessVo.setUserSecretId(userSecretId);
      tradeFutureUsdtOpenSuccessVo.setExchange(ExchangeEnum.of(userSecret.getExchange()));
      result.add(tradeFutureUsdtOpenSuccessVo);
    }
    return result;
  }
}
