package org.zj.coin.alysisapiweb.response;

import java.util.List;
import java.util.Map;
import lombok.Data;

/**
 * @author ZhangJun
 */
@Data
public class AssetChartResponse {

  /**
   * 策略列表
   */
  private List<String> strategies;
  /**
   * 策略的资金曲线数据
   */
  private List<Map<String, Object>> datas;
}
