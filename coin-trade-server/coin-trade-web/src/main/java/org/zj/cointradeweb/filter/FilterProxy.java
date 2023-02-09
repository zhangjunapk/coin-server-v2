package org.zj.cointradeweb.filter;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.trade.common.mq.TradeMq;
import org.zj.coin.trade.common.po.TradeFutureOpenFilter;
import org.zj.cointradeweb.dao.TradeFutureOpenFilterMapper;
import org.zj.cointradeweb.filter.base.IBaseOrderOpenFilter;
import org.zj.cointradeweb.filter.future.usdt.open.ITradefutureOpenFilter;
import org.zj.cointradeweb.filter.user.IUserCheckFilter;
import org.zj.cointradeweb.vo.TradeFutureUsdtVo;

/**
 * 过滤器的代理
 *
 * @author ZhangJun
 */
@Slf4j
@Component
public class FilterProxy {

  @Autowired
  private List<IBaseOrderOpenFilter> iBaseOrderOpenFilterList;
  @Autowired
  private List<IUserCheckFilter> iUserCheckFilters;
  @Autowired
  private TradeFutureOpenFilterMapper tradeFutureOpenFilterMapper;
  @Autowired
  private Map<String, ITradefutureOpenFilter> tradefutureOpenFilterMap;


  /**
   * 基本的拦截
   *
   * @param tradeMq
   * @return
   */
  public boolean acceptBase(TradeMq tradeMq) {
    for (IBaseOrderOpenFilter iBaseOrderOpenFilter : iBaseOrderOpenFilterList) {
      if (!iBaseOrderOpenFilter.accept(tradeMq)) {
        log.info("通用过滤器:{},未通过", iBaseOrderOpenFilter.getClass().getSimpleName());
        return false;
      }
    }
    return true;
  }

  /**
   * 用户的过滤校验
   *
   * @param param
   * @return
   */
  public boolean acceptUserUsdtFuture(TradeFutureUsdtVo param) {
    for (IUserCheckFilter iUserCheckFilter : iUserCheckFilters) {
      if (!iUserCheckFilter.acceptUsdtFuture(param)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 处理开仓过滤器
   *
   * @param tradeFutureUsdtVo
   * @return
   */
  public boolean acceptUserUsdtFutureOpenFilter(TradeFutureUsdtVo tradeFutureUsdtVo) {
    List<TradeFutureOpenFilter> tradeFutureOpenFilters = this.tradeFutureOpenFilterMapper
        .selectList(Wrappers
            .<TradeFutureOpenFilter>lambdaQuery()
            .eq(TradeFutureOpenFilter::getUserId, tradeFutureUsdtVo.getUserId())
            .eq(TradeFutureOpenFilter::getStrategyCode, tradeFutureUsdtVo.getStrategyCode())
            .eq(TradeFutureOpenFilter::getState, 1));
    if (CollectionUtils.isEmpty(tradeFutureOpenFilters)) {
      return true;
    }

    Iterator<TradeFutureOpenFilter> inter = tradeFutureOpenFilters.iterator();

    while (inter.hasNext()) {
      TradeFutureOpenFilter tradeFutureOpenFilter = inter.next();
      String filter = tradeFutureOpenFilter.getFilter();
      ITradefutureOpenFilter iTradefutureOpenFilter = this.tradefutureOpenFilterMap
          .get(filter);
      if (Objects.isNull(iTradefutureOpenFilter)) {
        log.warn("找不到usdt开仓过滤器:{}", filter);
        return true;
      }

      boolean accept = iTradefutureOpenFilter.accept(tradeFutureUsdtVo);
      if (!accept) {
        log.info("没有通过usdt合约开仓校验");
        return false;
      }

    }
    log.info("通过开仓校验");
    return true;
  }

}
