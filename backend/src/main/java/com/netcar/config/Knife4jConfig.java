package com.netcar.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Knife4j / Swagger 接口文档配置
 *
 * <p>访问 /doc.html 查看在线接口文档。Spring Boot 2.6+ 需在
 * application.yml 中配置 pathmatch.matching-strategy=ant_path_matcher。</p>
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public Docket netcarApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.netcar.controller"))
                .paths(PathSelectors.any())
                .build();
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("悠悠网约车平台接口文档")
                .description("乘客端 / 司机端 / 管理后台三角色接口，基于 JWT 鉴权")
                .version("1.0")
                .build();
    }
}
