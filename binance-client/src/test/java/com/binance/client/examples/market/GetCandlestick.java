package com.binance.client.examples.market;

import com.binance.client.SyncFapiRequestClient;
import com.binance.client.model.enums.CandlestickInterval;

import com.binance.client.RequestOptions;

import com.binance.client.examples.constants.PrivateConfig;

public class GetCandlestick {
    public static void main(String[] args) {
        RequestOptions options = new RequestOptions();
        SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
            .create(PrivateConfig.API_KEY, PrivateConfig.SECRET_KEY,
                options);
        System.out.println(syncFapiRequestClient
            .getCandlestick("BTCUSDT", CandlestickInterval.ONE_MINUTE, null, null, 5));
    }
}
