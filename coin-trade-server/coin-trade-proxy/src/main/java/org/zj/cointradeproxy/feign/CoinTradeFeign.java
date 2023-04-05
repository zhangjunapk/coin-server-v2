package org.zj.cointradeproxy.feign;

import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;

@FeignClient("coin-trade-server")
public interface CoinTradeFeign {

  @GetMapping("/trade/future/usdt/list")
  List<TradeFutureUsdtListResponse> tradeFutureUsdtList(@RequestParam(value = "fromId",required = false) Long fromId,
      @RequestParam("pageNum") Integer pageNum,@RequestParam("pageSize") Integer pageSize);
}
