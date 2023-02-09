package org.zj.cointradeweb.feign.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class WechatNoticeSendMessageParam {

    @JsonProperty("touser")
    private String touser;
    @JsonProperty("msgtype")
    private String msgtype;
    @JsonProperty("agentid")
    private String agentid;
    @JsonProperty("text")
    private TextDTO text;
    @JsonProperty("safe")
    private Integer safe;

    @NoArgsConstructor
    @Data
    public static class TextDTO {
        @JsonProperty("content")
        private String content;
    }
}
