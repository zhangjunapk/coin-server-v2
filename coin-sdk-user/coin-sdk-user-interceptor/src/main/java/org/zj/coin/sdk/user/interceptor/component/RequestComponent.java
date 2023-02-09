package org.zj.coin.sdk.user.interceptor.component;

import java.util.Objects;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @author ZhangJun
 */
@Component
public class RequestComponent {

  /**
   * 获取本次请求数据
   *
   * @return
   */
  public HttpServletRequest getRequest() {
    RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
    if (requestAttributes instanceof ServletRequestAttributes) {
      return ((ServletRequestAttributes) requestAttributes).getRequest();
    }
    return null;
  }

  /**
   * 获取请求头里面的数据
   *
   * @param key
   * @return
   */
  public String getHeader(String key) {
    HttpServletRequest request = getRequest();
    assert Objects.nonNull(request);
    return request.getHeader(key);
  }
}
