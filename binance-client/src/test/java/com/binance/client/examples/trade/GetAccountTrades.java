package com.binance.client.examples.trade;

import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;

import com.binance.client.examples.constants.PrivateConfig;

public class GetAccountTrades {
    public static void main(String[] args) {
        RequestOptions options = new RequestOptions();
        SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
            .create(PrivateConfig.API_KEY, PrivateConfig.SECRET_KEY,
                options);
        System.out.println(syncFapiRequestClient.getAccountTrades("BTCUSDT", null, null, null, null));
    }
}