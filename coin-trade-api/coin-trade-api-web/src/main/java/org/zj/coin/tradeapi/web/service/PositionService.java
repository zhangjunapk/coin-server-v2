package org.zj.coin.tradeapi.web.service;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.trade.common.po.TradeFuturePosition;
import org.zj.coin.tradeapi.common.request.PositionCleanRequest;
import org.zj.coin.tradeapi.common.request.PositionListRequest;
import org.zj.coin.tradeapi.common.response.PositionInfo;
import org.zj.coin.tradeapi.web.dao.TradeFutureCloseOrderMapper;
import org.zj.coin.tradeapi.web.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeapi.web.dao.TradeFuturePositionMapper;

/**
 * @author ZhangJun
 */
@Service
@Slf4j
public class PositionService {

  @Autowired
  private TradeFuturePositionMapper tradeFuturePositionMapper;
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
    List<TradeFuturePosition> tradeFuturePositions = tradeFuturePositionMapper
        .selectList(Wrappers.<TradeFuturePosition>lambdaQuery()
            .eq(TradeFuturePosition::getUserId, userId)
            .eq(StringUtils.isNotBlank(request.getStrategyCode()),
                TradeFuturePosition::getStrategyCode, request.getStrategyCode())
            .gt(TradeFuturePosition::getMarginAsset, 0)
        );
    //获取所有未成交的开仓单
    List<TradeFutureOpenOrder> tradeFutureOpenOrders = tradeFutureOpenOrderMapper
        .selectList(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
            .eq(TradeFutureOpenOrder::getUserId, request.getUserId())
            .eq(StringUtils.isNotBlank(request.getStrategyCode()),
                TradeFutureOpenOrder::getStrategyCode, request.getStrategyCode())
        );
    //所有开仓单的自定义订单id
    List<String> openOrderCustomOrderIds = tradeFutureOpenOrders.stream()
        .map(TradeFutureOpenOrder::getCustomOrderId).collect(Collectors.toList());

    //获取所有未关闭的平仓单
    List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(
        Wrappers.<TradeFutureCloseOrder>lambdaQuery()
            .in(TradeFutureCloseOrder::getParentCustomOrderId, openOrderCustomOrderIds));

    Map<String, List<TradeFutureOpenOrder>> tradeFutureOpenOrderMap = tradeFutureOpenOrders.stream()
        .collect(Collectors.groupingBy(TradeFutureOpenOrder::getSymbol));

    Map<String, List<TradeFutureCloseOrder>> tradeFutureCloseOrderMap = tradeFutureCloseOrders
        .stream()
        .collect(Collectors.groupingBy(TradeFutureCloseOrder::getParentCustomOrderId));

    Map<String, List<TradeFuturePosition>> positionGroupMap = tradeFuturePositions.stream()
        .collect(Collectors.groupingBy(TradeFuturePosition::getSymbol));
    positionGroupMap.forEach((k, v) -> {
      //这个交易对的所有开仓单
      List<TradeFutureOpenOrder> tradeFutureOpenOrders1 = tradeFutureOpenOrderMap.get(k);
      Map<String, List<TradeFutureOpenOrder>> collect = tradeFutureOpenOrders1.stream()
          .collect(Collectors.groupingBy(TradeFutureOpenOrder::getPositionSide));
      collect.forEach((kk, vv) -> {
        PositionInfo positionInfo = new PositionInfo();
        positionInfo.setSymbol(k);
        positionInfo.setPositionSide(kk);
        BigDecimal openOrderAllCost = vv.stream().map(TradeFutureOpenOrder::getCost)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        positionInfo.setCost(openOrderAllCost);
        for (TradeFutureOpenOrder tradeFutureOpenOrder : vv) {
          positionInfo.setOpenOrder(tradeFutureOpenOrder);
          List<TradeFutureCloseOrder> tradeFutureCloseOrders1 = tradeFutureCloseOrderMap
              .get(tradeFutureOpenOrder.getCustomOrderId());
          positionInfo.setCloseOrders(tradeFutureCloseOrders1);
          positionInfo.setOpenOrder(tradeFutureOpenOrder);
          result.add(positionInfo);
        }
      });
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
