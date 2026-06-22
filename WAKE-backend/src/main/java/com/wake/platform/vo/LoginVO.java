package com.wake.platform.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "登录返回信息", description = "登录成功后返回的 token 和用户信息")
public record LoginVO(String token, UserVO user) {
}
