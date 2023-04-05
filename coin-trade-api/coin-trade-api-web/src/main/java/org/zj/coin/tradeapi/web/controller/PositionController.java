package org.zj.coin.tradeapi.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.zj.coin.sdk.user.common.constant.Permission;
import org.zj.coin.sdk.user.interceptor.annotation.InflateUser;
import org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck;
import org.zj.coin.tradeapi.common.request.PositionCleanRequest;
import org.zj.coin.tradeapi.common.request.PositionListRequest;
import org.zj.coin.tradeapi.common.response.PositionInfo;
import org.zj.coin.tradeapi.web.service.PositionService;

import java.util.List;

/**
 * @author ZhangJun
 */
@Controller
public class PositionController {

  @Autowired
  private PositionService positionService;

  /**
   * 登录后才能访问接口
   *
   * @param request
   * @return
   */
  @PermissionCheck({Permission.LOGIN})
  @InflateUser
  @QueryMapping
  public List<PositionInfo> positionInfos(@Argument PositionListRequest request) {
    return positionService.positionInfos(request);
  }

  /**
   * 手动清仓
   *
   * @param request
   * @return
   */
  @PermissionCheck({Permission.LOGIN})
  @InflateUser
  @MutationMapping
  public Boolean cleanPosition(@Argument PositionCleanRequest request) {
    return positionService.cleanPosition(request);
  }
}
