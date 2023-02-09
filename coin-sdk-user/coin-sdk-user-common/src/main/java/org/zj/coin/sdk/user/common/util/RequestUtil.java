package org.zj.coin.sdk.user.common.util;

import java.util.Objects;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.jose4j.lang.JoseException;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.zj.coin.sdk.user.common.constant.UserConstant;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */
public class RequestUtil {

  public HttpServletRequest getRequest() {
    RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
    if (requestAttributes instanceof ServletRequestAttributes) {
      return ((ServletRequestAttributes) requestAttributes).getRequest();
    }
    return null;
  }

  /**
   * 获取请求头的值
   *
   * @param key
   * @return
   */
  public String getHeader(String key) {
    HttpServletRequest request = getRequest();
    assert Objects.nonNull(request);
    return request.getHeader(key);
  }

  /**
   * 从请求头里面获取到当前登录的用户信息
   *
   * @return
   * @throws JoseException
   */
  public UserInfo getLoginUser() throws JoseException {
    String header = getHeader(UserConstant.HEAD_USER_TOKEN);
    String account = getHeader(UserConstant.HEAD_USER_ACCOUNT);
    if (StringUtils.isBlank(header)) {
      return null;
    }
    return new JwtUtil().key(JwtUtil.getAesKey(account)).parse(header, UserInfo.class);
  }


}
