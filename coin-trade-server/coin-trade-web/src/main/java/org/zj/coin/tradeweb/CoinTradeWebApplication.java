package org.zj.coin.tradeweb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@EnableEurekaClient
@EnableFeignClients(basePackages = {"org.zj.coin.configproxy.feign", "org.zj.coin.tradeweb.feign"})
@MapperScan("org.zj.coin.tradeweb.dao")
@ComponentScan(basePackages = "org.zj.coin")
@SpringBootApplication
public class CoinTradeWebApplication {

  public static void main(String[] args) {
    SpringApplication.run(CoinTradeWebApplication.class, args);
  }

}
