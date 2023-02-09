package org.zj.cointradeweb.feign.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class WechatNoticeTokenParam {

    @JsonProperty("corpid")
    private String corpid;
    @JsonProperty("corpsecret")
    private String corpsecret;
}
