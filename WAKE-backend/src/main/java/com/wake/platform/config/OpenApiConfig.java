package com.wake.platform.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "WAKE 平台接口文档",
                description = "威客任务平台后端接口文档，供前后端联调与管理后台开发使用。",
                version = "1.0.0",
                contact = @Contact(name = "WAKE 后端"),
                license = @License(name = "内部使用")
        ),
        servers = @Server(url = "http://127.0.0.1:8080", description = "本地开发服务")
)
public class OpenApiConfig {
}
