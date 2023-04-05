package org.zj.coin.alysisapiweb.controller;

import java.text.ParseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zj.coin.alysisapiweb.response.AssetChartResponse;
import org.zj.coin.alysisapiweb.service.AssetChartService;
import org.zj.coin.anlysisapicommon.request.StrategyAssetChartParam;
import org.zj.coin.sdk.resultrestfulcommon.annotation.WrapResponse;
import org.zj.coin.sdk.user.common.constant.Permission;
import org.zj.coin.sdk.user.interceptor.annotation.InflateUser;
import org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck;

/**
 * @author ZhangJun
 */
@WrapResponse
@RestController
@RequestMapping("/asset")
public class AssetChartConroller {

  @Autowired
  private AssetChartService assetChartService;

  /**
   * 获取策略的资金曲线
   *
   * @param param
   */
  @RequestMapping("/chart")
  @QueryMapping
  @InflateUser
  @PermissionCheck(Permission.LOGIN)
  public AssetChartResponse assetChart( StrategyAssetChartParam param)
      throws ParseException {
    return assetChartService.assetChartV2(param);
  }
}
