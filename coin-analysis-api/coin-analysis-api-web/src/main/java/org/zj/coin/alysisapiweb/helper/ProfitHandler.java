package org.zj.coin.alysisapiweb.helper;

import java.util.HashMap;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.zj.coin.alysisapiweb.helper.future.usdt.profit.IUsdtProfitHandler;
import org.zj.coin.anlysisapicommon.po.AnalysisTradeFutureUsdtProfitRecord;
import org.zj.coin.config.common.constant.ExchangeEnum;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Component
public class ProfitHandler {
    @Autowired
    private List<IUsdtProfitHandler> usdtProfitHandlers;

    private Map<ExchangeEnum, IUsdtProfitHandler> profitHandlerMap=new HashMap<>();

    @PostConstruct
    public void init() {
        if (CollectionUtils.isEmpty(usdtProfitHandlers)) {
            return;
        }
        for (IUsdtProfitHandler usdtProfitHandler : usdtProfitHandlers) {
            ExchangeEnum accept = usdtProfitHandler.accept();
            profitHandlerMap.put(accept, usdtProfitHandler);
        }
    }


    public List<AnalysisTradeFutureUsdtProfitRecord> handleProfit(ExchangeEnum exchangeEnum, String date, UserSecret userSecret, List<TradeFutureUsdtListResponse> mValue) {
        IUsdtProfitHandler iUsdtProfitHandler = profitHandlerMap.get(exchangeEnum);
        if (Objects.isNull(iUsdtProfitHandler)) {
            log.info("exchange not implement:{}", exchangeEnum);
            return new ArrayList<>();
        }
        return iUsdtProfitHandler.handleProfit(date, userSecret, mValue);
    }
}
