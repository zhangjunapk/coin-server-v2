package org.zj.coin.sdk.resultrestfulhandler;

import com.google.gson.Gson;
import java.util.Objects;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.zj.coin.sdk.result.common.constant.ResultConstant;
import org.zj.coin.sdk.result.common.exception.BusinessException;
import org.zj.coin.sdk.resultrestfulcommon.Result;
import org.zj.coin.sdk.resultrestfulcommon.annotation.WrapResponse;

/**
 * restful 接口，通用返回结果处理
 *
 * @author ZhangJun
 */
@ControllerAdvice
public class CustomControllerAdvice<T> implements ResponseBodyAdvice<T> {

  @Override
  public boolean supports(MethodParameter returnType,
      Class<? extends HttpMessageConverter<?>> converterType) {
    //返回的类
    Class<?> nestedParameterType = returnType.getNestedParameterType();
    //controller的类
    Class<?> containingClass = returnType.getContainingClass();

    boolean isRestMethod = Objects.nonNull(returnType.getMethodAnnotation(ResponseBody.class));
    boolean isRestController = containingClass.isAnnotationPresent(ResponseBody.class);

    boolean isChildResult = Result.class.isAssignableFrom(nestedParameterType);

    boolean isWrapMethod = Objects.nonNull(returnType.getMethodAnnotation(WrapResponse.class));
    boolean isWrapClass = containingClass.isAnnotationPresent(WrapResponse.class);

    return (isRestController || isRestMethod) && (isWrapClass || isWrapMethod) || !isChildResult;
  }

  @Override
  public T beforeBodyWrite(T body, MethodParameter returnType,
      MediaType selectedContentType, Class<? extends HttpMessageConverter<?>> selectedConverterType,
      ServerHttpRequest request, ServerHttpResponse response) {
    if (body instanceof String) {
      Gson gson = new Gson();
      return (T) gson.toJson(new Result<>()
          .setCode(ResultConstant.OPERATE_SUCCESS)
          .setMsg(ResultConstant.DEFAULT_SUCCESS_MSG)
          .setData(body));
    }
    return (T) new Result<T>()
        .setCode(ResultConstant.OPERATE_SUCCESS)
        .setMsg(ResultConstant.DEFAULT_SUCCESS_MSG)
        .setData(body);
  }


  @ExceptionHandler(BusinessException.class)
  @ResponseBody
  public Result<T> handleBusinessException() {
    return new Result<T>()
        .setCode(ResultConstant.OPERATE_FAIL)
        .setMsg(ResultConstant.DEFAULT_FAIL_MSG);
  }

}
