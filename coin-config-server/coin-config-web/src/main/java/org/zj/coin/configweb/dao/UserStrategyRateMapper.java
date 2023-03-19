package org.zj.coin.configweb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.zj.coin.config.common.po.UserStrategy;
import org.zj.coin.config.common.request.UpdateAssetRateParam;
import org.zj.coin.config.common.vo.UserStrategyRateVo;

/**
 * @author ZhangJun
 */
public interface UserStrategyRateMapper extends BaseMapper<UserStrategy> {

  /**
   * 根据策略编码获取用户的配置信息
   *
   * @param strategyCode
   * @return
   */
  List<UserStrategyRateVo> selectStrateRateList(@Param("strategyCode") String strategyCode);

  /**
   * incr asset rate
   * @param param
   */
  void incrAssetRate(@Param("param") UpdateAssetRateParam param);
}
