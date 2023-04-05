package org.zj.cointradeproxy.feign.model.response;

import lombok.Data;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;

import java.util.List;

@Data
public class TradeFutureUsdtListResponse {
    private TradeFutureOpenOrder tradeFutureOpenOrder;
    private List<TradeFutureCloseOrder> tradeFutureCloseOrderList;
}
