package com.binance.client;

import com.binance.client.constant.BinanceApiConstants;
import com.binance.client.exception.BinanceApiException;
import java.net.URL;

/**
 * The configuration for the request APIs
 */
public class SapiRequestOptions {

    private String url = BinanceApiConstants.SAPI_BASE_USR;

    public SapiRequestOptions() {
    }

    public SapiRequestOptions(String url){
        this.url=url;
    }

    public SapiRequestOptions(SapiRequestOptions option) {
        this.url = option.url;
    }

    /**
     * Set the URL for request.
     *
     * @param url The URL name like "https://fapi.binance.com".
     */
    public void setUrl(String url) {
        try {
            URL u = new URL(url);
            this.url = u.toString();
        } catch (Exception e) {
            throw new BinanceApiException(BinanceApiException.INPUT_ERROR, "The URI is incorrect: " + e.getMessage());
        }
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
