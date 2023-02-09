package org.zj.coin.sdk.resultgraphql.handler;

import graphql.ErrorType;
import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import java.util.HashMap;
import java.util.Map;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;
import org.zj.coin.sdk.result.common.exception.BusinessException;

/**
 * @author ZhangJun
 */
@Component
public class CustomExceptionHandler extends DataFetcherExceptionResolverAdapter {


  public CustomExceptionHandler() {
    System.out.println("-------");
  }

  @Override
  protected GraphQLError resolveToSingleError(Throwable ex, DataFetchingEnvironment env) {
    GraphqlErrorBuilder errorBuilder = GraphqlErrorBuilder.newError()
        .errorType(ErrorType.OperationNotSupported)
        .path(env.getExecutionStepInfo().getPath())
        .location(env.getField().getSourceLocation());
    String message = ex.getMessage();
    ex.printStackTrace();
    if (ex instanceof BusinessException) {
      BusinessException castData = ((BusinessException) ex);
      errorBuilder.message("业务错误:" + message);
      Map<String, Object> data = new HashMap<>();
      data.put("code", castData.getCode().getCode());
      errorBuilder.extensions(data);
    } else {
      errorBuilder.message("系统错误:" + message);
      Map<String, Object> data = new HashMap<>();
      data.put("code", 500);
      errorBuilder.extensions(data);
    }
    return errorBuilder.build();
  }
}
