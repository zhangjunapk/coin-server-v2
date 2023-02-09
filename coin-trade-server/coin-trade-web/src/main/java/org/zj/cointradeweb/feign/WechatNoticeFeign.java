package org.zj.cointradeweb.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.zj.cointradeweb.feign.model.WechatNoticeSendMessageParam;
import org.zj.cointradeweb.feign.model.WechatNoticeSendMessageResponse;
import org.zj.cointradeweb.feign.model.WechatNoticeTokenParam;
import org.zj.cointradeweb.feign.model.WechatNoticeTokenResponse;

@FeignClient(value = "wechat-remote-client", url = "${notice.wechat.domain}")
public interface WechatNoticeFeign {
    /**
     * 获取token
     * @param param
     * @return
     */
    @GetMapping("/cgi-bin/gettoken")
    WechatNoticeTokenResponse getToken(WechatNoticeTokenParam param);

    /**
     * 发送通知
     * @param accessToken
     * @param param
     * @return
     */
    @PostMapping("/cgi-bin/message/send")
    WechatNoticeSendMessageResponse sendMessage(@RequestParam("access_token") String accessToken, @RequestBody WechatNoticeSendMessageParam param);
}
