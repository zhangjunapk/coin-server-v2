package org.zj.coin.tradeweb.server;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.coin.trade.common.request.TransferRequest;
import org.zj.coin.tradeweb.helper.TradeHelper;
import org.zj.coin.tradeweb.service.TradeServerService;
import org.zj.cointradeproxy.feign.CoinTradeFeign;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@RestController
public class TradeServer implements CoinTradeFeign {

  @Autowired
  private TradeServerService tradeServerService;
  @Autowired
  private TradeHelper tradeHelper;

  @Override
  @GetMapping("/future/usdt/list")
  public List<TradeFutureUsdtListResponse> tradeFutureUsdtList(
      @RequestParam(value = "fromId", required = false) Long fromId,
      @RequestParam("pageNum") Integer pageNum, @RequestParam("pageSize") Integer pageSize) {
    return tradeServerService.getTradeFutureUsdtList(fromId, pageNum, pageSize);
  }


  @Override
  @GetMapping("/funding/assetFree")
  public BigDecimal getFundingAssetFree(
      @RequestParam("userSecretId") Long userSecretId,
      @RequestParam("symbol") String symbol) {
    return tradeServerService.getFundingFree(userSecretId, symbol);
  }

  @Override
  @PostMapping("/transfer")
  public Boolean transfer(@RequestBody TransferRequest request) {
    return tradeServerService.transfer(request);
  }

  @Override
  @PostMapping("/process")
  public Boolean trade(TradeFutureOpenMq tradeFutureOpenMq) {
    tradeHelper.tradeUsdtFuture(tradeFutureOpenMq);
    return true;
  }


}
