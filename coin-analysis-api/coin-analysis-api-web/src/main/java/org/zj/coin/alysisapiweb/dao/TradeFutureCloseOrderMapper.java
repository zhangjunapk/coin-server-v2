package org.zj.coin.alysisapiweb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.zj.coin.anlysisapicommon.request.StrategyAssetChartParam;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;

/**
 * @author ZhangJun
 */
public interface TradeFutureCloseOrderMapper extends BaseMapper<TradeFutureCloseOrder> {

  List<TradeFutureCloseOrder> selectUserRangeList(@Param("param") StrategyAssetChartParam param);
}
