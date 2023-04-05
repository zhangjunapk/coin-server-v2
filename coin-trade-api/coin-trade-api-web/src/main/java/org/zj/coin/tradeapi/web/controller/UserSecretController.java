package org.zj.coin.tradeapi.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.zj.coin.config.common.po.UserSecret;
import org.zj.coin.sdk.user.common.constant.Permission;
import org.zj.coin.sdk.user.common.model.UserInfo;
import org.zj.coin.sdk.user.interceptor.annotation.InflateUser;
import org.zj.coin.sdk.user.interceptor.annotation.PermissionCheck;
import org.zj.coin.tradeapi.web.service.UserSecretService;

import java.util.List;

@Controller
public class UserSecretController {

    @Autowired
    private UserSecretService userSecretService;

    @PermissionCheck(Permission.LOGIN)
    @InflateUser
    @QueryMapping
    public List<UserSecret> getUserSecretList(@Argument UserInfo userInfo) {
        return userSecretService.getUserSecretList(userInfo);
    }

}
