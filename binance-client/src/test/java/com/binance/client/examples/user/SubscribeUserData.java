package com.binance.client.examples.user;

import com.alibaba.fastjson.JSON;
import com.binance.client.*;
import com.binance.client.examples.constants.PrivateConfig;
import com.binance.client.exception.BinanceApiException;
import com.binance.client.model.user.UserDataUpdateEvent;

public class SubscribeUserData {

    public static void main(String[] args) {

        RequestOptions options = new RequestOptions();
        SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
            .create(PrivateConfig.API_KEY, PrivateConfig.SECRET_KEY,
                options);

        // Start user data stream
        String listenKey = syncFapiRequestClient.startUserDataStream();
        System.out.println("listenKey: " + listenKey);

        // Keep user data stream
        syncFapiRequestClient.keepUserDataStream(listenKey);

        // Close user data stream
        syncFapiRequestClient.closeUserDataStream(listenKey);

        SubscriptionClient client = SubscriptionClient.create();

   
        client.subscribeUserDataEvent(listenKey, new SubscriptionListener<UserDataUpdateEvent>() {
            @Override
            public void onReceive(UserDataUpdateEvent data) {
                System.out.println("接收到消息");
                System.out.println(JSON.toJSONString(data));
            }
        }, new SubscriptionErrorHandler() {
            @Override
            public void onError(BinanceApiException exception) {
                exception.printStackTrace();
            }
        });

    }

}