package org.zj.coin.userapiweb.model;

import lombok.Getter;
import lombok.Setter;
import org.zj.coin.sdk.user.common.model.UserInfo;

@Getter
@Setter
public class UserStrategyRequest extends UserInfo {

  private Long userSecretId;
}
