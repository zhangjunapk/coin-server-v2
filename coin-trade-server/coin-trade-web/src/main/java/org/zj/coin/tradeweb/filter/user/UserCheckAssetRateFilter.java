package org.zj.coin.tradeweb.filter.user;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.trade.common.po.TradeFuturePosition;
import org.zj.coin.configproxy.feign.ConfigFeign;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.tradeweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeweb.dao.TradeFuturePositionMapper;
import org.zj.coin.tradeweb.helper.WalletHelper;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;

/**
 * 检测这个策略，这个用户的资金使用比例，仅仅过滤开仓单
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class UserCheckAssetRateFilter implements IUserCheckFilter {

  @Autowired
  private ConfigFeign configFeign;
  @Autowired
  private TradeFuturePositionMapper tradeFuturePositionMapper;
  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private WalletHelper walletHelper;
  @Autowired
  private OrderComponent orderComponent;

  /**
   * 仅仅使用usdt，因为是从usdt合约钱包获取的钱包余额
   *
   * @param param
   * @return
   */
  @Override
  public boolean acceptUsdtFuture(TradeFutureUsdtVo param) {
    log.info("执行用户资金使用比例校验");
    if (orderComponent.isUsdtFutureClose(param)) {
      log.info("资金校验，仅仅校验开仓单，清仓单放行");
      return true;
    }
    if(param.getUserSecretId()<=0){
      log.info("openOrder mock pass");
      return true;
    }
    //获取这个用户当前使用的资金比例
    UserStrategy strategyRate = configFeign
        .getStrategyRate(param.getUserSecretId(), param.getStrategyCode());
    //钱包类型 用户交易所 用户ak sk 获取钱包余额
    //策略当前持仓的所有保证金总额/(策略当前持仓的所有保证金总额+钱包当前余额)
    //获取当前持仓的保证金总额
    List<TradeFuturePosition> tradeFuturePositions = tradeFuturePositionMapper
        .selectList(Wrappers.<TradeFuturePosition>lambdaQuery()
            .eq(TradeFuturePosition::getUserSecretId, param.getUserSecretId()));
    if (CollectionUtils.isEmpty(tradeFuturePositions)) {
      return true;
    }
    //这个用户，所有策略的持仓金额
    BigDecimal userAllMarginTotal = tradeFuturePositions.stream()
        .map(TradeFuturePosition::getMarginAsset).reduce(BigDecimal.ZERO, BigDecimal::add);

    //获取这个用户，这个策略的持仓保证金额
    BigDecimal strategyCodeMarginTotal = tradeFuturePositions.stream().filter(
        tradeFuturePosition -> Objects
            .equals(tradeFuturePosition.getStrategyCode(), param.getStrategyCode())
    ).map(TradeFuturePosition::getMarginAsset)
        .reduce(BigDecimal.ZERO, BigDecimal::add);

    //限价开仓单的保证金也应该算上
    BigDecimal userAllLimitOrderMarginTotal = getUserAllLimitOrderMarginTotal(param);
    log.info("用户所有策略挂单保证金总额");
    //用户策略的挂单保证金占用总额
    BigDecimal userStrategyLimitOrderMarginTotal = getUserStrategyLimitOrderMarginTotal(param);

    //usdt合约钱包余额
    BigDecimal usdtFutureAvailableBalance = getUsdtFutureWalletBalance(param);

    //这个策略当前仓位保证金总额+这次的交易保证金价值+这个策略限价开仓单占用保证金总额
    BigDecimal add = strategyCodeMarginTotal.add(param.getCost())
        .add(userStrategyLimitOrderMarginTotal);
    //当前用户所有策略的持仓+当前用户钱包余额+当前用户所有开仓单挂单的保证金占用总额
    BigDecimal allPositionAmtAndBalance = userAllMarginTotal.add(usdtFutureAvailableBalance)
        .add(userAllLimitOrderMarginTotal);
    BigDecimal usedRateIfDo = add.divide(allPositionAmtAndBalance, RoundingMode.DOWN);
    if (usedRateIfDo.compareTo(strategyRate.getMaxAssetRate()) > 0) {
      log.info("当前所有策略的保证金持仓:{},当前这个策略的持仓:{},本次交易的花费:{},加上本次交易算出资金占比:{},策略配置最大资金占比:{}"
          , userAllMarginTotal, strategyCodeMarginTotal, param.getCost(), usedRateIfDo,
          strategyRate.getMaxAssetRate());
      return false;
    }
    log.info("用户资金使用比例校验通过");
    return true;
  }

  /**
   * 获取钱包余额
   *
   * @param param
   * @return
   */
  private BigDecimal getUsdtFutureWalletBalance(TradeFutureUsdtVo param) {
    UserSecret userSecret = new UserSecret();
    userSecret.setExchange(param.getExchange().getCode());
    userSecret.setAk(param.getAk());
    userSecret.setSk(param.getSk());
    userSecret.setId(param.getUserSecretId());
    return walletHelper
        .getUsdtFutureAvailableBalance(userSecret, "USDT",param.getStrategyCode());
  }

  /**
   * 获取这个用户，没有成交的订单保证金总额
   *
   * @return
   */
  private List<TradeFutureOpenOrder> getLimitOrderNotDealTotal(TradeFutureUsdtVo param) {
    return tradeFutureOpenOrderMapper.selectList(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
        .eq(TradeFutureOpenOrder::getUserSecretId, param.getUserSecretId())
        .eq(TradeFutureOpenOrder::getType, "LIMIT"));
  }

  /**
   * 获取这个用户所有策略的挂单订单占用的保证金总额
   *
   * @param param
   * @return
   */
  private BigDecimal getUserAllLimitOrderMarginTotal(TradeFutureUsdtVo param) {
    List<TradeFutureOpenOrder> limitOrderNotDealTotal = getLimitOrderNotDealTotal(param);
    return limitOrderNotDealTotal.stream().map(TradeFutureOpenOrder::getCost)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  /**
   * 获取这个策略的挂单保证金总额
   *
   * @param param
   * @return
   */
  private BigDecimal getUserStrategyLimitOrderMarginTotal(TradeFutureUsdtVo param) {
    List<TradeFutureOpenOrder> limitOrderNotDealTotal = getLimitOrderNotDealTotal(param).stream()
        .filter(tradeFutureOpenOrder ->
            Objects.equals(tradeFutureOpenOrder.getStrategyCode(), param.getStrategyCode())
        ).collect(Collectors.toList());
    return limitOrderNotDealTotal.stream().map(TradeFutureOpenOrder::getCost)
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }

}
