package org.zj.cointradeproxy.feign;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.zj.coin.trade.common.mq.TradeFutureOpenMq;
import org.zj.coin.trade.common.request.TransferRequest;
import org.zj.coin.trade.common.vo.TradeFutureUsdtVo;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@FeignClient("coin-trade-server")
public interface CoinTradeFeign {

  @GetMapping("/trade/future/usdt/list")
  List<TradeFutureUsdtListResponse> tradeFutureUsdtList(
      @RequestParam(value = "fromId", required = false) Long fromId,
      @RequestParam("pageNum") Integer pageNum, @RequestParam("pageSize") Integer pageSize);

  @GetMapping("/trade/funding/assetFree")
  BigDecimal getFundingAssetFree(@RequestParam("userSecretId") Long userSecretId,
      @RequestParam("symbol") String symbol);

  @PostMapping("/trade/transfer")
  Boolean transfer(@RequestBody TransferRequest request);


  @PostMapping("/trade/future/process")
  List<TradeFutureUsdtVo> trade(@RequestBody TradeFutureOpenMq tradeFutureOpenMq);

  @PostMapping("/trade/future/clean")
  Boolean cleanOrders(@RequestParam("cleanOrderIds")List<String> cleanOrderIds);
}
