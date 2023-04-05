package org.zj.coin.alysisapiweb.task;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.zj.coin.alysisapiweb.service.TradeAnalysisTaskService;

@Component
public class TradeAnalysisTask {
    @Autowired
    private TradeAnalysisTaskService tradeAnalysisTaskService;

    @Scheduled(cron = "0 0/30 * * * ?")
    public void tradeFutureUsdtAnalysis() {
        tradeAnalysisTaskService.handleTradeFutureUsdtAnalysis();
    }
}
