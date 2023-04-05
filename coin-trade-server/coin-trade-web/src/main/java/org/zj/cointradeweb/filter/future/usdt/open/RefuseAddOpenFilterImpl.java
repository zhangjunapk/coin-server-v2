package org.zj.cointradeweb.filter.future.usdt.open;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.trade.common.po.TradeFuturePosition;
import org.zj.cointradeweb.dao.TradeFuturePositionMapper;
import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

/**
 * @author ZhangJun
 */
@Component
public class RefuseAddOpenFilterImpl implements ITradefutureOpenFilter {

  private static final Logger log = LoggerFactory.getLogger(RefuseAddOpenFilterImpl.class);
  @Autowired
  private TradeFuturePositionMapper positionMapper;

  public RefuseAddOpenFilterImpl() {
  }

  @Override
  public boolean accept(TradeFutureUsdtVo tradeFutureUsdtVo) {
    List<TradeFuturePosition> tradeFuturePositions = this.positionMapper
        .selectList(Wrappers.<TradeFuturePosition>lambdaQuery()
            .eq(TradeFuturePosition::getUserSecretId, tradeFutureUsdtVo.getUserSecretId())
            .eq(TradeFuturePosition::getStrategyCode, tradeFutureUsdtVo.getStrategyCode())
            .eq(TradeFuturePosition::getSymbol, tradeFutureUsdtVo.getSymbol())
            .eq(TradeFuturePosition::getPositionSide, tradeFutureUsdtVo.getPositionSide())
            .gt(TradeFuturePosition::getMarginAsset, 0));//持仓大于0

    log.info("用户{}，策略{}，交易对{}，方向{}是否有持仓:{}",
        tradeFutureUsdtVo.getUserId(), tradeFutureUsdtVo.getStrategyCode(),
        tradeFutureUsdtVo.getSymbol(), tradeFutureUsdtVo.getPositionSide(),
        CollectionUtils.isNotEmpty(tradeFuturePositions));
    return CollectionUtils.isEmpty(tradeFuturePositions);
  }
}
