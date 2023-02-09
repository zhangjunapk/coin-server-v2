package org.zj.cointradeweb.service;

import com.binance.client.model.enums.OrderType;
import java.text.MessageFormat;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zj.cointradeweb.config.WechatNoticeConfig;
import org.zj.cointradeweb.feign.WechatNoticeFeign;
import org.zj.cointradeweb.feign.model.WechatNoticeSendMessageParam;
import org.zj.cointradeweb.feign.model.WechatNoticeTokenParam;
import org.zj.cointradeweb.feign.model.WechatNoticeTokenResponse;
import org.zj.cointradeweb.event.model.TradeFutureUsdtOpenSuccessVo;

@Service
public class NoticeServiceImpl {

  private String message = "策略:{0}\r\n交易类型:{1}";

  @Autowired
  private WechatNoticeFeign wechatNoticeFeign;

  @Autowired
  private WechatNoticeConfig wechatNoticeConfig;

  /**
   * 发送企业微信消息
   *
   * @param message
   */
  public void sendWechatNotice(TradeFutureUsdtOpenSuccessVo message) {
    String content = generateContent(message);
    sendCustomNotice(content);
  }

  /**
   * 发送自定义消息
   *
   * @param content
   */
  public void sendCustomNotice(String content) {
    WechatNoticeTokenParam wechatNoticeTokenParam = new WechatNoticeTokenParam();
    wechatNoticeTokenParam.setCorpid(wechatNoticeConfig.getCorpid());
    wechatNoticeTokenParam.setCorpsecret(wechatNoticeConfig.getCorpsecret());
    WechatNoticeTokenResponse token = wechatNoticeFeign.getToken(wechatNoticeTokenParam);

    WechatNoticeSendMessageParam wechatNoticeSendMessageParam = new WechatNoticeSendMessageParam();
    wechatNoticeSendMessageParam.setTouser("@all");
    wechatNoticeSendMessageParam.setMsgtype("text");
    wechatNoticeSendMessageParam.setAgentid(wechatNoticeConfig.getAgentid());
    WechatNoticeSendMessageParam.TextDTO textDTO = new WechatNoticeSendMessageParam.TextDTO();
    textDTO.setContent(content);
    wechatNoticeSendMessageParam.setText(textDTO);
    wechatNoticeSendMessageParam.setSafe(0);
    wechatNoticeFeign.sendMessage(token.getAccessToken(), wechatNoticeSendMessageParam);
  }


  private String generateContent(TradeFutureUsdtOpenSuccessVo message) {
    String format = MessageFormat
        .format(this.message, message.getStrategyCode(), "USDT合约");
    StringBuilder sb = new StringBuilder(format).append(System.lineSeparator())
        .append("------------------------").append(System.lineSeparator());
    sb.append("交易对:").append(message.getSymbol()).append(System.lineSeparator());
    handleOrderType(sb, message);
    handleCost(sb, message);
    handleDirection(sb, message);
    handleProfitStop(sb, message);
    return sb.toString();
  }

  private void handleProfitStop(StringBuilder sb, TradeFutureUsdtOpenSuccessVo datum) {
    if (Objects.nonNull(datum.getProfitRate())) {
      sb.append("止盈比率:").append(datum.getProfitRate()).append(System.lineSeparator());
    }
    if (Objects.nonNull(datum.getStopRate())) {
      sb.append("止损比率:").append(datum.getStopRate()).append(System.lineSeparator());
    }
  }

  private void handleOrderType(StringBuilder sb, TradeFutureUsdtOpenSuccessVo datum) {
    OrderType orderType = OrderType.valueOf(datum.getType());
    sb.append("交易类型:");
    if (Objects.equals(OrderType.MARKET, orderType)) {
      sb.append("市价\r\n");
    } else if (Objects.equals(OrderType.LIMIT, orderType)) {
      sb.append("限价\r\n");
    }
  }

  private void handleCost(StringBuilder sb, TradeFutureUsdtOpenSuccessVo datum) {
    sb.append("下单量:").append(datum.getCost()).append(" USDT").append(System.lineSeparator());

  }

  private void handleDirection(StringBuilder sb, TradeFutureUsdtOpenSuccessVo datum) {
    sb.append("方向:");
    if (Objects.equals("BUY", datum.getSide())) {
      if (Objects.equals("LONG", datum.getPositionSide())) {
        sb.append("做多").append(System.lineSeparator());
      } else {
        sb.append("平空").append(System.lineSeparator());
      }
    } else {
      if (Objects.equals("LONG", datum.getPositionSide())) {
        sb.append("平多").append(System.lineSeparator());
      } else {
        sb.append("开空").append(System.lineSeparator());
      }
    }
  }
}
