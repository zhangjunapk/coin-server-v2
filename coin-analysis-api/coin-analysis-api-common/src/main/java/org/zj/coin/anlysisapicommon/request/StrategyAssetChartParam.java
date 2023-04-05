package org.zj.coin.anlysisapicommon.request;

import lombok.Data;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */
@Data
public class StrategyAssetChartParam extends UserInfo {


  private Long userSecretId;

  /**
   * yyyy-MM-dd 交易开始时间
   */
  private String fromDate;
  /**
   * yyyy-MM-dd 交易结束时间
   */
  private String toDate;
  /**
   * 单位，一天，还是一周，还是一个月一个统计
   */
  private Integer unit;
  /**
   * 图表类型 1 累计 2 增量
   */
  private Integer type;
}
