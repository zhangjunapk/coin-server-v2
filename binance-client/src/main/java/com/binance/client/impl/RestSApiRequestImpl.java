package com.binance.client.impl;

import com.alibaba.fastjson.JSONArray;
import com.binance.client.SapiRequestOptions;
import com.binance.client.impl.utils.JsonWrapperArray;
import com.binance.client.impl.utils.UrlParamsBuilder;
import com.binance.client.model.trade.SapiFundingAsset;
import com.binance.client.model.trade.SapiTransfer;
import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 18:10:03
 * @Contract: zhangjun.apk@gmail.com
 */
public class RestSApiRequestImpl extends BaseRestApiRequestImpl {

  RestSApiRequestImpl(String apiKey, String secretKey, SapiRequestOptions options) {
    super(apiKey, secretKey, options.getUrl());
  }

  RestApiRequest<List<SapiFundingAsset>> getFundingAsset(String asset) {
    RestApiRequest<List<SapiFundingAsset>> request = new RestApiRequest<>();
    UrlParamsBuilder builder = UrlParamsBuilder.build();
    request.request = createRequestByPostWithSignature("/sapi/v1/asset/get-funding-asset", builder);

    request.jsonParser = (jsonWrapper -> {
      List<SapiFundingAsset> result = new LinkedList<>();
      if (jsonWrapper.getJson().isEmpty()) {
        return result;
      }
      JsonWrapperArray dataArray = new JsonWrapperArray(new JSONArray());
      if (jsonWrapper.containKey("data")) {
        dataArray = jsonWrapper.getJsonArray("data");
      } else {
        dataArray.add(jsonWrapper.convert2JsonObject());
      }
      dataArray.forEach((item) -> {
        SapiFundingAsset element = new SapiFundingAsset();
        element.setAsset(item.getString("asset"));
        element.setFree(item.getBigDecimal("free"));
        element.setLocked(item.getString("locked"));
        element.setFreeze(item.getString("freeze"));
        element.setWithdrawing(item.getString("withdrawing"));
        element.setBtcValuation(item.getString("withdrawing"));
        result.add(element);
      });

      return result;
    });
    return request;
  }

  RestApiRequest<SapiTransfer> transfer(String type, String asset, BigDecimal amount){

    RestApiRequest<SapiTransfer> request = new RestApiRequest<>();
    UrlParamsBuilder builder = UrlParamsBuilder.build()
        .putToUrl("type",type)
        .putToUrl("asset",asset)
        .putToUrl("amount",amount);
    request.request = createRequestByPostWithSignature("/sapi/v1/asset/transfer", builder);

    request.jsonParser = (jsonWrapper -> {
      SapiTransfer result =new SapiTransfer();
      if (jsonWrapper.getJson().isEmpty()) {
        return result;
      }
      JsonWrapperArray dataArray = new JsonWrapperArray(new JSONArray());
      if (jsonWrapper.containKey("data")) {
        dataArray = jsonWrapper.getJsonArray("data");
      } else {
        dataArray.add(jsonWrapper.convert2JsonObject());
      }
      dataArray.forEach((item) -> {
        result.setTranId(item.getLong("tranId"));
      });

      return result;
    });
    return request;
  }

}
