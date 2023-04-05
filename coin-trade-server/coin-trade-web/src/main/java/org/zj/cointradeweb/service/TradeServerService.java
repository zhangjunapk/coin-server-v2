package org.zj.cointradeweb.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.zj.coin.trade.common.po.TradeFutureCloseOrder;
import org.zj.coin.trade.common.po.TradeFutureOpenOrder;
import org.zj.cointradeproxy.feign.model.request.TradeFutureUsdtListRequest;
import org.zj.cointradeproxy.feign.model.response.TradeFutureUsdtListResponse;
import org.zj.cointradeweb.dao.TradeFutureCloseOrderMapper;
import org.zj.cointradeweb.dao.TradeFutureOpenOrderMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TradeServerService {

    @Autowired
    private TradeFutureOpenOrderMapper tradeFutureOpenOrderMapper;
    @Autowired
    private TradeFutureCloseOrderMapper tradeFutureCloseOrderMapper;

    public List<TradeFutureUsdtListResponse> getTradeFutureUsdtList( Long fromId, Integer pageNum,Integer pageSize) {
        List<TradeFutureUsdtListResponse> result = new ArrayList<>();
        Page<TradeFutureOpenOrder> page = new Page<>();
        page.setCurrent(pageNum);
        page.setSize(pageSize);
        Page<TradeFutureOpenOrder> tradeFutureOpenOrderPage = tradeFutureOpenOrderMapper.selectPage(page, Wrappers.<TradeFutureOpenOrder>lambdaQuery()
                .gt(Objects.nonNull(fromId),TradeFutureOpenOrder::getId, fromId).orderByAsc(TradeFutureOpenOrder::getId));
        if (Objects.isNull(tradeFutureOpenOrderPage) || CollectionUtils.isEmpty(tradeFutureOpenOrderPage.getRecords())) {
            return new ArrayList<>();
        }
        List<TradeFutureOpenOrder> records = tradeFutureOpenOrderPage.getRecords();
        List<String> openOrderIds = records.stream().map(TradeFutureOpenOrder::getCustomOrderId).collect(Collectors.toList());
        List<TradeFutureCloseOrder> tradeFutureCloseOrders = tradeFutureCloseOrderMapper.selectList(Wrappers.<TradeFutureCloseOrder>lambdaQuery().in(TradeFutureCloseOrder::getParentCustomOrderId, openOrderIds));
        if (!CollectionUtils.isEmpty(tradeFutureCloseOrders)) {
            Map<String, List<TradeFutureCloseOrder>> closeOrderParentMap = tradeFutureCloseOrders.stream().collect(Collectors.groupingBy(TradeFutureCloseOrder::getParentCustomOrderId));
            for (TradeFutureOpenOrder record : records) {
                TradeFutureUsdtListResponse tradeFutureUsdtListResponse = new TradeFutureUsdtListResponse();
                tradeFutureUsdtListResponse.setTradeFutureOpenOrder(record);
                tradeFutureUsdtListResponse.setTradeFutureCloseOrderList(closeOrderParentMap.get(record.getCustomOrderId()));
                result.add(tradeFutureUsdtListResponse);
            }
        }
        return result;
    }
}
