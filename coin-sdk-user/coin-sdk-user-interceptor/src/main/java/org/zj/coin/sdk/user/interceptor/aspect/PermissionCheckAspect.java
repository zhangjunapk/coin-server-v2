package org.zj.coin.sdk.user.interceptor.aspect;

import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.zj.coin.sdk.result.common.constant.ExceptionCodeEnum;
import org.zj.coin.sdk.result.common.exception.BusinessException;
import org.zj.coin.sdk.user.common.model.UserInfo;
import org.zj.coin.sdk.user.common.util.RequestUtil;
import org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck;

/**
 * @author ZhangJun
 */
@Slf4j
@Aspect
@Component
public class PermissionCheckAspect {

  public PermissionCheckAspect() {
    System.out.println("-----");
  }

  @Pointcut(value = "execution(* org.zj.coin..*.*(..)) && @annotation(org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck)")
  public void pointcut() {

  }

  @Around("pointcut() && @annotation(permissionCheck)")
  public Object around(ProceedingJoinPoint joinPoint, PermissionCheck permissionCheck)
      throws Throwable {
    UserInfo loginUser = new RequestUtil().getLoginUser();
    if (Objects.isNull(loginUser)) {
      throw new BusinessException(ExceptionCodeEnum.NotLogin);
    }
    return joinPoint.proceed(joinPoint.getArgs());
  }
}
