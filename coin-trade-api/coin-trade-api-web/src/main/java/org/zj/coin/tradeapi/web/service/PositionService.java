package org.zj.coin.tradeapi.web.service;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.zj.coin.trade.common.constant.TradeOrderStateEnum;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.tradeapi.common.request.PositionCleanRequest;
import org.zj.coin.tradeapi.common.request.PositionListRequest;
import org.zj.coin.tradeapi.common.response.PositionInfo;
import org.zj.coin.tradeapi.web.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.tradeapi.web.dao.TradeFutureOpenOrderMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author ZhangJun
 */
@Service
@Slf4j
public class PositionService {

  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
  @Autowired
  private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;

  /**
   * @return
   */
  public List<PositionInfo> positionInfos(PositionListRequest request) {
    log.info("交易策略:{}", request.getStrategyCode());
    List<PositionInfo> result = new ArrayList<>();
    Long userId = request.getUserId();

    //获取所有未成交的开仓单
    List<TradeFutureOpenOrder> tradeFutureOpenOrders = tradeFutureOpenOrderMapper
        .selectList(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .eq(TradeFutureOpenOrder::getUserId, userId)
            .eq(StringUtils.isNotBlank(request.getStrategyCode()),TradeFutureOpenOrder::getStrategyCode, request.getStrategyCode())
            .eq(TradeFutureOpenOrder::getChildState, TradeOrderStateEnum.WAIT.getCode())
        );

    if(CollectionUtils.isEmpty(tradeFutureOpenOrders)){
      return new ArrayList<>();
    }

    log.info("open orders:{}",tradeFutureOpenOrders.size());
    //所有开仓单的自定义订单id
    List<String> openOrderCustomOrderIds = tradeFutureOpenOrders.stream()
        .map(TradeFutureOpenOrder::getCustomOrderId).collect(Collectors.toList());

    //获取所有的平仓单
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
        Wrappers.<TradeFutureCloseOrder>lambdaQuery()
            .in(TradeFutureCloseOrder::getParentCustomOrderId, openOrderCustomOrderIds));

    Map<String, TradeFutureOpenOrder> tradeFutureOpenOrderMap = tradeFutureOpenOrders.stream()
        .collect(Collectors.toMap(TradeFutureOpenOrder::getCustomOrderId, Function.identity()));

    Map<String, List<TradeFutureCloseOrder>> tradeFutureCloseOrderMap = tradeFutureCloseOrders
        .stream()
        .collect(Collectors.groupingBy(TradeFutureCloseOrder::getParentCustomOrderId));

    tradeFutureOpenOrderMap.forEach((k,v)->{
      List<TradeFutureCloseOrder> cleanOrders = tradeFutureCloseOrderMap.get(k);
      PositionInfo positionInfo = new PositionInfo();
      positionInfo.setPositionSide(v.getPositionSide());
      positionInfo.setCost(v.getCost());
      positionInfo.setSymbol(v.getSymbol());
      positionInfo.setOpenOrder(v);
      positionInfo.setCloseOrders(cleanOrders);
      result.add(positionInfo);
    });

    return result;
  }

  /**
   * 手动清仓
   *
   * @param request
   * @return
   */
  public Boolean cleanPosition(PositionCleanRequest request) {
    String strategyCode = request.getStrategyCode();
    Long id = request.getId();
    if (StringUtils.isBlank(strategyCode) && Objects.isNull(id)) {
      //全部清仓
    } else if (StringUtils.isNotBlank(strategyCode)) {
      //清掉这个策略的所有仓位

    } else if (Objects.nonNull(id)) {
      //仅仅清掉这个开仓单的仓位

    }
    return Boolean.FALSE;
  }

  private void cleanAll(PositionCleanRequest request) {
    //获取这个用户所有的持仓信息
  }

}
