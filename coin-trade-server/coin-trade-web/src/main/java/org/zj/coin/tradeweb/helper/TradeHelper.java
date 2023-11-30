package org.zj.coin.tradeweb.helper;

import com.alibaba.fastjson.JSON;
import com.google.gson.Gson;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.constant.UserSecretStateEnum;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.vo.UserStrategyRateVo;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.coin.trade.common.mq.TradeMq;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.tradeweb.config.MockTradeConfig;
import org.zj.coin.tradeweb.config.MockTradeConfig.Account;
import org.zj.coin.tradeweb.config.MockTradeConfig.Future;
import org.zj.coin.trade.common.constant.ContractTypeEnum;
import org.zj.coin.trade.common.constant.ExchangeEnum;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFailVo;
import org.zj.coin.tradeweb.event.model.TradeFutureUsdtCloseFilledVo;
import org.zj.coin.tradeweb.filter.FilterProxy;
import org.zj.coin.tradeweb.helper.future.usdt.trade.IFutureUsdtTrade;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;

/**
 * 交易
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class TradeHelper {

  @Value("${spring.profiles.active}")
  private String active;

  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private FilterProxy filterProxy;
  @Autowired
  private OrderComponent orderComponent;

  @Autowired
  private List<IFutureUsdtTrade> usdtFutureTrades;

  private Map<ExchangeEnum, IFutureUsdtTrade> map;
  @Autowired
  private ApplicationEventPublisher applicationEventPublisher;
  @Autowired
  private MockTradeConfig mockTradeConfig;

  @PostConstruct
  private void init() {
    map = new EnumMap<>(ExchangeEnum.class);
    for (IFutureUsdtTrade usdtFutureTradeHelper : usdtFutureTrades) {
      map.put(usdtFutureTradeHelper.accept(), usdtFutureTradeHelper);
    }
  }

  /**
   * 下单
   *
   * @param exchangeEnum
   * @param tradeFutureUsdtVo
   */
  public boolean trade(ExchangeEnum exchangeEnum, TradeFutureUsdtVo tradeFutureUsdtVo) {
    boolean b = false;
    try {
      b = map.get(exchangeEnum).doTrade(tradeFutureUsdtVo);
      log.info("下单结果:{}", b);
      if (!b) {
        //如果是平仓单没有交易成功
        if (orderComponent.isUsdtFutureClose(tradeFutureUsdtVo)) {
          //发送mq，通知那边把这个平仓单塞到redis队列里面，不断检测平仓单是否达到条件，然后执行
          TradeFutureUsdtCloseFailVo tradeFutureUsdtCloseFailVo = new TradeFutureUsdtCloseFailVo();
          BeanUtils.copyProperties(tradeFutureUsdtVo, tradeFutureUsdtCloseFailVo);
          applicationEventPublisher.publishEvent(tradeFutureUsdtCloseFailVo);
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return b;
  }

  /**
   * 平仓单是否被成交
   *
   * @param exchangeEnum
   */
  public void tryHandleUsdtFutureCloseOrderFilled(ExchangeEnum exchangeEnum,
      TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder,
      UserSecret userSecret, Function<TradeFutureUsdtCloseFilledVo,Void> successFunction) {
    log.info("交易所:{},获取平仓单是否被成交，平仓单自定义订单id:{}", exchangeEnum.getCode(),tradeFutureCloseOrder.getCustomOrderId());

    map.get(exchangeEnum)
        .tryHandleFilledCloseOrder(tradeFutureOpenOrder, tradeFutureCloseOrder, userSecret,
            tradeFutureUsdtCloseFilledVo -> {
              successFunction.apply(tradeFutureUsdtCloseFilledVo);
              return null;
            });
  }

  /** open order
   * usdt合约交易
   */
  public List<TradeFutureUsdtVo> tradeUsdtFuture(TradeFutureOpenMq param) {
    //交易基本校验
    if (!acceptBase(param)) {
      return new ArrayList<>();
    }
    //获取交易这个策略的用户列表
    List<UserStrategyRateVo> userStrategyRateList = configFeign
        .getUserStrategyRateList(param.getStrategyCode());

    //add mock account when using dev profile
    if(Objects.equals("dev",active)) {
      addMockUsdtFutureAccount(userStrategyRateList);
    }
    if (CollectionUtils.isEmpty(userStrategyRateList)) {
      log.info("没找到启用这个策略的用户信息");
    }
    //通过校验，去除不能进行交易的用户
    handleUsdtFutureRemoveUser(param, userStrategyRateList);
    //转换为交易数据，进行交易
    List<TradeFutureUsdtVo> convert = convert(userStrategyRateList, param);
    //处理开仓过滤器
    handleOpenFilter(convert);
    //进行交易
    return handleTrade(convert);
  }

  /**
   * child order
   * @param tradeFutureUsdtVo
   */
  public boolean tradeUsdtFutureChild(TradeFutureUsdtVo tradeFutureUsdtVo){
    ExchangeEnum exchange = tradeFutureUsdtVo.getExchange();
    tradeFutureUsdtVo.setCustomOrderId(orderComponent.genOrderId(ContractTypeEnum.FUTURE_U));
    log.info("trade child order :{}", JSON.toJSONString(tradeFutureUsdtVo));
    return trade(exchange, tradeFutureUsdtVo);
  }


  /**
   * add mock usdt future account
   * @param userStrategyRateList
   */
  private void addMockUsdtFutureAccount(List<UserStrategyRateVo> userStrategyRateList) {
    UserSecret mockFutureUsdtAccount = getMockFutureUsdtAccount();
    if(Objects.nonNull(mockFutureUsdtAccount)){
      Gson gson = new Gson();
      UserStrategyRateVo userStrategyRateVo = gson
          .fromJson(gson.toJson(mockFutureUsdtAccount), UserStrategyRateVo.class);
      userStrategyRateVo.setUserId(0L);
      userStrategyRateVo.setMaxAssetRate(BigDecimal.ONE);
      userStrategyRateVo.setState(UserSecretStateEnum.Enable.getCode());
      userStrategyRateList.add(userStrategyRateVo);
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

  /**
   * 处理开仓过滤
   * @param convert
   */
  private void handleOpenFilter(List<TradeFutureUsdtVo> convert) {
    Iterator iterator = convert.iterator();

    while(iterator.hasNext()) {
      TradeFutureUsdtVo next = (TradeFutureUsdtVo)iterator.next();
      boolean b = this.filterProxy.acceptUserUsdtFutureOpenFilter(next);
      if (this.orderComponent.isUsdtFutureOpen(next) && !b) {
        iterator.remove();
      }
    }

  }


  /**
   * 取消平仓单
   *
   * @param exchangeEnum
   * @param tradeFutureOpenOrder
   * @param tradeFutureCloseOrder
   * @param userSecret
   */
  public boolean cancelUsdtFutureCloseOrder(ExchangeEnum exchangeEnum,
      TradeFutureOpenOrder tradeFutureOpenOrder,
      TradeFutureCloseOrder tradeFutureCloseOrder, UserSecret userSecret) {
    return map.get(exchangeEnum)
        .cancelCloseOrder(tradeFutureOpenOrder, tradeFutureCloseOrder, userSecret);
  }


  /**
   * 进行交易
   *
   * @param convert
   */
  private List<TradeFutureUsdtVo> handleTrade(List<TradeFutureUsdtVo> convert) {
    List<TradeFutureUsdtVo> successTradeResult=new ArrayList<>();
    for (TradeFutureUsdtVo tradeFutureUsdtVo : convert) {
      ExchangeEnum exchange = tradeFutureUsdtVo.getExchange();
      boolean success = trade(exchange, tradeFutureUsdtVo);
      if(success){
        tradeFutureUsdtVo.setAk(null);
        tradeFutureUsdtVo.setSk(null);
        successTradeResult.add(tradeFutureUsdtVo);
      }
    }
    return successTradeResult;
  }

  /**
   * 转换为下单的实体数据
   *
   * @param userStrategyRateVos
   * @param param
   * @return
   */
  private List<TradeFutureUsdtVo> convert(List<UserStrategyRateVo> userStrategyRateVos,
      TradeFutureOpenMq param) {
    return userStrategyRateVos.stream().map(userStrategyRateVo -> {
      TradeFutureUsdtVo tradeFutureUsdtVo = new TradeFutureUsdtVo();
      BeanUtils.copyProperties(param, tradeFutureUsdtVo);
      BeanUtils.copyProperties(userStrategyRateVo, tradeFutureUsdtVo);
      ExchangeEnum of = ExchangeEnum.of(userStrategyRateVo.getExchange());
      tradeFutureUsdtVo.setExchange(of);
      tradeFutureUsdtVo.setUserSecretId(userStrategyRateVo.getId());
      tradeFutureUsdtVo.setCustomOrderId(orderComponent.genOrderId(ContractTypeEnum.FUTURE_U));
      return tradeFutureUsdtVo;
    }).collect(Collectors.toList());
  }

  /**
   * 基础校验
   *
   * @param param
   * @return
   */
  private boolean acceptBase(TradeFutureOpenMq param) {
    TradeMq tradeMq = new TradeMq();
    tradeMq.setCost(param.getCost());
    tradeMq.setSymbol(param.getSymbol());
    tradeMq.setStrategyCode(param.getStrategyCode());
    return filterProxy.acceptBase(tradeMq);
  }

  /**
   * remove cant contract user
   *
   * @param userStrategyRateVos
   * @return
   */
  private void handleUsdtFutureRemoveUser(TradeFutureOpenMq param,
      List<UserStrategyRateVo> userStrategyRateVos) {
    if (CollectionUtils.isEmpty(userStrategyRateVos)) {
      return;
    }
    Iterator<UserStrategyRateVo> iterator = userStrategyRateVos.iterator();
    while (iterator.hasNext()) {
      UserStrategyRateVo next = iterator.next();
      TradeFutureUsdtVo tradeFutureUsdtVo = new TradeFutureUsdtVo();
      BeanUtils.copyProperties(param, tradeFutureUsdtVo);
      BeanUtils.copyProperties(next, tradeFutureUsdtVo);
      tradeFutureUsdtVo.setUserSecretId(next.getId());
      tradeFutureUsdtVo.setExchange(ExchangeEnum.of(next.getExchange()));
      if (!filterProxy.acceptUserUsdtFuture(tradeFutureUsdtVo)) {
        iterator.remove();
      }
    }
  }

}
