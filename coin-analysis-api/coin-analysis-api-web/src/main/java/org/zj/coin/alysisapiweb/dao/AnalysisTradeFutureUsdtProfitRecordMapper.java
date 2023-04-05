package org.zj.coin.alysisapiweb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitRecord;

import java.util.List;

public interface AnalysisTradeFutureUsdtProfitRecordMapper extends BaseMapper<AnalysisTradeFutureUsdtProfitRecord> {
    int insertBatch(@Param("list") List<AnalysisTradeFutureUsdtProfitRecord> recordList);
}
