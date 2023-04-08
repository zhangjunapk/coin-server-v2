package org.zj.coin.alysisapiweb.task;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.zj.coin.alysisapiweb.service.TradeAnalysisTaskService;

@Component
@Slf4j
public class TradeAnalysisTask {
    @Autowired
    private TradeAnalysisTaskService tradeAnalysisTaskService;

    @Scheduled(cron = "0 0/30 * * * ?")
    public void tradeFutureUsdtAnalysis() {
        log.info("start analysis trade record");
        tradeAnalysisTaskService.handleTradeFutureUsdtAnalysis();
    }
}
