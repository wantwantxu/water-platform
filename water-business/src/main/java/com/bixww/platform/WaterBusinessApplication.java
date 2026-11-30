package com.bixww.platform;

import com.bixww.auth.oauth.annotation.EnableResourceServer;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@ComponentScan(basePackages = "com.bixww", excludeFilters = @ComponentScan.Filter(
        type = FilterType.REGEX,
        pattern = {"com\\.bixww\\.auth\\.oauth\\..*", "com\\.bixww\\.auth\\.basic\\..*",
                "com\\.bixww\\.auth\\.core\\..*", "com\\.bixww\\.business\\.abac\\..*"}))
@EnableTransactionManagement
@EnableCaching
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.bixww")
@EnableResourceServer
@MapperScan({"com.bixww.**.mapper", "com.bixww.**.dao"})
public class WaterBusinessApplication {

    public static void main(String[] args) {
        SpringApplication.run(WaterBusinessApplication.class, args);
    }
}
