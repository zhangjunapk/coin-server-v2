package com.binance.client.impl;

import com.binance.client.exception.BinanceApiException;
import com.binance.client.impl.utils.UrlParamsBuilder;
import okhttp3.Request;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 18:22:16
 * @Contract: zhangjun.apk@gmail.com
 */
public class BaseRestApiRequestImpl {

  private String apiKey;
  private String secretKey;
  private String serverUrl;

  BaseRestApiRequestImpl(String apiKey, String secretKey, String serverUrl) {
    this.apiKey = apiKey;
    this.secretKey = secretKey;
    this.serverUrl = serverUrl;
  }

  protected Request createRequestByGet(String address, UrlParamsBuilder builder) {
    System.out.println(serverUrl);
    return createRequestByGet(serverUrl, address, builder);
  }

  protected Request createRequestByGet(String url, String address, UrlParamsBuilder builder) {
    return createRequest(url, address, builder);
  }

  protected Request createRequest(String url, String address, UrlParamsBuilder builder) {
    String requestUrl = url + address;
    System.out.print(requestUrl);
    if (builder != null) {
      if (builder.hasPostParam()) {
        return new Request.Builder().url(requestUrl).post(builder.buildPostBody())
            .addHeader("Content-Type", "application/json")
            .addHeader("client_SDK_Version", "binance_futures-1.0.1-java").build();
      } else {
        return new Request.Builder().url(requestUrl + builder.buildUrl())
            .addHeader("Content-Type", "application/x-www-form-urlencoded")
            .addHeader("client_SDK_Version", "binance_futures-1.0.1-java").build();
      }
    } else {
      return new Request.Builder().url(requestUrl)
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    }
  }

  protected Request createRequestWithSignature(String url, String address,
      UrlParamsBuilder builder) {
    if (builder == null) {
      throw new BinanceApiException(BinanceApiException.RUNTIME_ERROR,
          "[Invoking] Builder is null when create request with Signature");
    }
    String requestUrl = url + address;
    new ApiSignature().createSignature(apiKey, secretKey, builder);
    if (builder.hasPostParam()) {
      requestUrl += builder.buildUrl();
      return new Request.Builder().url(requestUrl).post(builder.buildPostBody())
          .addHeader("Content-Type", "application/json")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    } else if (builder.checkMethod("PUT")) {
      requestUrl += builder.buildUrl();
      return new Request.Builder().url(requestUrl)
          .put(builder.buildPostBody())
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    } else if (builder.checkMethod("DELETE")) {
      requestUrl += builder.buildUrl();
      return new Request.Builder().url(requestUrl)
          .delete()
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .addHeader("X-MBX-APIKEY", apiKey)
          .build();
    } else {
      requestUrl += builder.buildUrl();
      return new Request.Builder().url(requestUrl)
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .addHeader("X-MBX-APIKEY", apiKey)
          .build();
    }
  }

  protected Request createRequestByPostWithSignature(String address, UrlParamsBuilder builder) {
    return createRequestWithSignature(serverUrl, address, builder.setMethod("POST"));
  }

  protected Request createRequestByGetWithSignature(String address, UrlParamsBuilder builder) {
    return createRequestWithSignature(serverUrl, address, builder);
  }

  protected Request createRequestByPutWithSignature(String address, UrlParamsBuilder builder) {
    return createRequestWithSignature(serverUrl, address, builder.setMethod("PUT"));
  }

  protected Request createRequestByDeleteWithSignature(String address, UrlParamsBuilder builder) {
    return createRequestWithSignature(serverUrl, address, builder.setMethod("DELETE"));
  }

  protected Request createRequestWithApikey(String url, String address, UrlParamsBuilder builder) {
    if (builder == null) {
      throw new BinanceApiException(BinanceApiException.RUNTIME_ERROR,
          "[Invoking] Builder is null when create request with Signature");
    }
    String requestUrl = url + address;
    requestUrl += builder.buildUrl();
    if (builder.hasPostParam()) {
      return new Request.Builder().url(requestUrl)
          .post(builder.buildPostBody())
          .addHeader("Content-Type", "application/json")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    } else if (builder.checkMethod("DELETE")) {
      return new Request.Builder().url(requestUrl)
          .delete()
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    } else if (builder.checkMethod("PUT")) {
      return new Request.Builder().url(requestUrl)
          .put(builder.buildPostBody())
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    } else {
      return new Request.Builder().url(requestUrl)
          .addHeader("Content-Type", "application/x-www-form-urlencoded")
          .addHeader("X-MBX-APIKEY", apiKey)
          .addHeader("client_SDK_Version", "binance_futures-1.0.1-java")
          .build();
    }
  }

  protected Request createRequestByGetWithApikey(String address, UrlParamsBuilder builder) {
    return createRequestWithApikey(serverUrl, address, builder);
  }
}
