package org.zj.coin.sdk.user.interceptor.aspect;

import java.lang.reflect.Method;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.jose4j.lang.JoseException;
import org.springframework.aop.aspectj.MethodInvocationProceedingJoinPoint;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.zj.coin.sdk.user.common.constant.UserConstant;
import org.zj.coin.sdk.user.common.model.UserInfo;
import org.zj.coin.sdk.user.common.util.JwtUtil;
import org.zj.coin.sdk.user.interceptor.annotation.InflateUser;
import org.zj.coin.sdk.user.interceptor.component.RequestComponent;

/**
 * 用户信息塞进去的切面处理
 *
 * @author ZhangJun
 */
@Slf4j
@Aspect
@Component
public class UserInflateAspect {

  @Autowired
  private RequestComponent requestComponent;


  public UserInflateAspect() {
    System.out.println("-----------");
  }

  @Pointcut(value = "execution(* org.zj.coin..*.*(..)) && @annotation(org.zj.coin.sdk.user.interceptor.annotation.InflateUser)")
  public void pointcut() {

  }

  @Around("pointcut() && @annotation(inflateUserAnnotation)")
  public Object around(ProceedingJoinPoint joinPoint, InflateUser inflateUserAnnotation)
      throws Throwable {
    String token = requestComponent.getHeader(UserConstant.HEAD_USER_TOKEN);
    String account = requestComponent.getHeader(UserConstant.HEAD_USER_ACCOUNT);
    if (StringUtils.isNotBlank(token)) {
      //处理参数
      handleParam(joinPoint, token, account);
    }
    return joinPoint.proceed(joinPoint.getArgs());
  }

  /**
   * 处理参数注入
   *
   * @param joinPoint
   */
  private void handleParam(ProceedingJoinPoint joinPoint, String token, String account) {
    if (joinPoint instanceof MethodInvocationProceedingJoinPoint) {
      MethodInvocationProceedingJoinPoint castJoinPoint = ((MethodInvocationProceedingJoinPoint) joinPoint);
      MethodSignature methodSignature = (MethodSignature) castJoinPoint.getSignature();
      Method method = methodSignature.getMethod();
      Class<?>[] parameterTypes = method.getParameterTypes();
      for (int i = 0; i < parameterTypes.length; i++) {
        Class<?> parameterType = parameterTypes[i];
        if (UserInfo.class.isAssignableFrom(parameterType)) {
          inject(parameterType,joinPoint.getArgs(), i, token, account);
        }
      }
    }
  }

  private void inject(Class<?> parameterType,Object[] param, int index, String token, String account) {
    Object target = null;
    UserInfo userInfo = null;
    try {
      userInfo = new JwtUtil().key(JwtUtil.getAesKey(account)).parse(token, UserInfo.class);
    } catch (JoseException e) {
      e.printStackTrace();
    }
    try {
      target = parameterType.getConstructor().newInstance();
      Object origin = param[index];
      if(Objects.nonNull(origin)) {
        BeanUtils.copyProperties(origin, target);
      }
      BeanUtils.copyProperties(userInfo, target);
    } catch (Exception e) {
      e.printStackTrace();
    }
    param[index] = target;
  }
}
