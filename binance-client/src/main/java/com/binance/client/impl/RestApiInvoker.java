package com.binance.client.impl;

import com.binance.client.exception.BinanceApiException;
import com.binance.client.impl.utils.JsonWrapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.UnknownHostException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

abstract class RestApiInvoker {

    private static final Logger log = LoggerFactory.getLogger(RestApiInvoker.class);
    private static OkHttpClient client;
    private static OkHttpClient wsClient;

    static {
        //初始化http的客户端连接
        InputStream resourceAsStream = getProperties();

        Optional.ofNullable(resourceAsStream)
                .ifPresent(inputStream -> {
                    Map<String, LinkedHashMap> map = new Yaml().loadAs(resourceAsStream, Map.class);
                    Optional.ofNullable(map)
                            .map(data -> data.get("business"))
                            .map(data -> data.get("vpn-proxy"))
                            .ifPresent(vpnProxy -> {
                                Integer enable = (Integer) ((LinkedHashMap) vpnProxy).get("enable");
                                if (Objects.equals(1, enable)) {
                                    Integer port = (Integer) ((LinkedHashMap) vpnProxy).get("port");
                                    String host = (String) ((LinkedHashMap<?, ?>) vpnProxy).get("host");
                                    if (Objects.nonNull(port)) {
                                        try {
                                            client = new OkHttpClient().newBuilder().proxy(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(InetAddress.getByName(host),port))).build();
                                        } catch (UnknownHostException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                    Integer wsPort = (Integer) ((LinkedHashMap) vpnProxy).get("wsPort");
                                    if (Objects.nonNull(wsPort)) {
                                        try {
                                            wsClient = new OkHttpClient().newBuilder().proxy(new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(InetAddress.getByName(host),port))).build();
                                        } catch (UnknownHostException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                }
                            });
                });
        if (Objects.isNull(client)) {
            client = new OkHttpClient();
        }
        if (Objects.isNull(wsClient)) {
            wsClient = new OkHttpClient();
        }
    }
    static InputStream getProperties(){
        InputStream resourceAsStream = RestApiInvoker.class.getClassLoader().getResourceAsStream("application.yml");
        if(Objects.isNull(resourceAsStream)){
            log.info("null application.yml");
            return null;
        }
        Map<String, LinkedHashMap<String,LinkedHashMap>> map = new Yaml().loadAs(resourceAsStream, Map.class);
        String active = (String) Optional.ofNullable(map)
                .map(item -> item.get("spring"))
                .map(item -> item.get("profiles"))
                .map(item -> item.get("active"))
                .get();
        InputStream resultResourceAsStream = RestApiInvoker.class.getClassLoader().getResourceAsStream(String.format("application-%s.yml",active));
        return resultResourceAsStream;
    }

    static void checkResponse(JsonWrapper json) {
        try {
            if (json.containKey("success")) {
                boolean success = json.getBoolean("success");
                if (!success) {
                    String err_code = json.getStringOrDefault("code", "");
                    String err_msg = json.getStringOrDefault("msg", "");
                    if ("".equals(err_code)) {
                        throw new BinanceApiException(BinanceApiException.EXEC_ERROR, "[Executing] " + err_msg);
                    } else {
                        throw new BinanceApiException(BinanceApiException.EXEC_ERROR,
                                "[Executing] " + err_code + ": " + err_msg);
                    }
                }
            } else if (json.containKey("code")) {

                int code = json.getInteger("code");
                if (code != 200) {
                    String message = json.getStringOrDefault("msg", "");
                    throw new BinanceApiException(BinanceApiException.EXEC_ERROR,
                            "[Executing] " + code + ": " + message);
                }
            }
        } catch (BinanceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new BinanceApiException(BinanceApiException.RUNTIME_ERROR,
                    "[Invoking] Unexpected error: " + e.getMessage());
        }
    }

    static <T> T callSync(RestApiRequest<T> request) {
        try {
            String str;
            log.debug("Request URL " + request.request.url());
            Response response = client.newCall(request.request).execute();
            // System.out.println(response.body().string());
            if (response != null && response.body() != null) {
                str = response.body().string();
                response.close();
            } else {
                throw new BinanceApiException(BinanceApiException.ENV_ERROR,
                        "[Invoking] Cannot get the response from server");
            }
            log.debug("Response =====> " + str);
            JsonWrapper jsonWrapper = JsonWrapper.parseFromString(str);
            checkResponse(jsonWrapper);
            return request.jsonParser.parseJson(jsonWrapper);
        } catch (BinanceApiException e) {
            throw e;
        } catch (Exception e) {
            throw new BinanceApiException(BinanceApiException.ENV_ERROR,
                    "[Invoking] Unexpected error: " + e.getMessage());
        }
    }

    static WebSocket createWebSocket(Request request, WebSocketListener listener) {
        return wsClient.newWebSocket(request, listener);
    }

}
