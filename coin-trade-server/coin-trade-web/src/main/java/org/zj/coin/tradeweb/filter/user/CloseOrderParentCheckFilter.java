package org.zj.coin.tradeweb.filter.user;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.coin.tradeweb.component.OrderComponent;
import org.zj.coin.tradeweb.dao.TradeFutureOpenOrderMapper;
import org.zj.coin.tradeweb.vo.TradeFutureUsdtVo;

@Slf4j
@Component
public class CloseOrderParentCheckFilter implements IUserCheckFilter {

  @Autowired
  private OrderComponent orderComponent;
  @Autowired
  private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;

  @Override
  public boolean acceptUsdtFuture(TradeFutureUsdtVo param) {

    if (orderComponent.isUsdtFutureClose(param)) {
      //check open order exits
      String parentCustomOrderId = param.getParentCustomOrderId();
      Long userSecretId = param.getUserSecretId();
      Long aLong = tradeFutureOpenOrderMapper
          .selectCount(Wrappers.<TradeFutureOpenOrder>lambdaQuery()
              .eq(TradeFutureOpenOrder::getUserSecretId, userSecretId)
              .eq(TradeFutureOpenOrder::getCustomOrderId, parentCustomOrderId)
              .eq(TradeFutureOpenOrder::getChildState, 1));
      log.info("user:{},parentOrderId:{}, has parentOpenOrder:{}", param.getUserSecretId(),
          param.getParentCustomOrderId(), Objects.nonNull(aLong) && aLong > 0);
      return Objects.nonNull(aLong) && aLong > 0;
    } else {
      log.info("user:{},parentOrderId:{}, cant contract closeOrder", param.getUserSecretId(),
          param.getParentCustomOrderId());
      return false;
    }
  }
}
