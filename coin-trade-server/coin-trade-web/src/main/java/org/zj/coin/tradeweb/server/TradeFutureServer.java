package org.zj.coin.tradeweb.server;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zj.coin.tradeweb.service.TradeServerService;
import org.zj.cointradeproxy.feign.CoinTradeFeign;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

import java.util.List;

@RestController
@RequestMapping("/future")
public class TradeFutureServer implements CoinTradeFeign {

    @Autowired
    private TradeServerService tradeServerService;


    @Override
    @GetMapping("/usdt/list")
    public List<TradeFutureUsdtListResponse> tradeFutureUsdtList(@RequestParam(value = "fromId",required = false) Long fromId,
        @RequestParam("pageNum") Integer pageNum,@RequestParam("pageSize") Integer pageSize) {
        return tradeServerService.getTradeFutureUsdtList(fromId,pageNum,pageSize);
    }


}
