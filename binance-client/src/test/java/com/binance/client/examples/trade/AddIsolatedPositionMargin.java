package com.binance.client.examples.trade;

import com.binance.client.RequestOptions;
import com.binance.client.SyncFapiRequestClient;
import com.binance.client.examples.constants.PrivateConfig;
import com.binance.client.model.enums.PositionSide;

/**
 * @author : wangwanlu
 * @since : 2020/4/23, Thu
 **/
public class AddIsolatedPositionMargin {

    static int INCREASE_MARGIN_TYPE = 1;
    static int DECREASE_MARGIN_TYPE = 2;

    public static void main(String[] args) {
        RequestOptions options = new RequestOptions();
        SyncFapiRequestClient syncFapiRequestClient = SyncFapiRequestClient
            .create(PrivateConfig.API_KEY, PrivateConfig.SECRET_KEY,
                options);

        System.out.println(syncFapiRequestClient
            .addIsolatedPositionMargin("BTCUSDT", INCREASE_MARGIN_TYPE, "100", PositionSide.BOTH));
    }
}
