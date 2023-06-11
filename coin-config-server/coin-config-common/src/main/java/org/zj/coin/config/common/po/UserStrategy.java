package org.zj.coin.config.common.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.math.BigDecimal;
import lombok.Data;

/**
 * 用户策略资金使用率配置
 *
 * @author ZhangJun
 */
@Data
public class UserStrategy {

  /**
   * id
   */
  @TableId(type = IdType.AUTO)
  private Long id;
  /**
   * userSecretId
   */
  private Long userSecretId;
  /**
   * 策略编码
   */
  private String strategyCode;

  /**
   * rate fixed 0disable 1 enable
   */
  private Integer rateFixed;
  /**
   * 最大资金使用比例
   */
  private BigDecimal maxAssetRate;
}
