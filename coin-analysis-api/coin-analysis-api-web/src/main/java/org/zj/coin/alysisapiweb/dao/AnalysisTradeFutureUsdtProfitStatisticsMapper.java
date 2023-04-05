package org.zj.coin.alysisapiweb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitStatistics;
import org.zj.coin.anlysisapicommon.request.StrategyAssetChartParam;

public interface AnalysisTradeFutureUsdtProfitStatisticsMapper extends BaseMapper<AnalysisTradeFutureUsdtProfitStatistics> {
  int insertBatch(@Param("list") List<AnalysisTradeFutureUsdtProfitStatistics> list);

  List<AnalysisTradeFutureUsdtProfitStatistics> selectChart(@Param("param") StrategyAssetChartParam param);
}
