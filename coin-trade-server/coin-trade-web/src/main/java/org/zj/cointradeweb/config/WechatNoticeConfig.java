package org.zj.cointradeweb.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "notice.wechat")
public class WechatNoticeConfig {

    private String domain;
    private String agentid;
    private String corpid;
    private String corpsecret;
}
