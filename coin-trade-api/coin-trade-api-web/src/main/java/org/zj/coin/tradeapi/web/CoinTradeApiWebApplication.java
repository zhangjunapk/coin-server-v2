package org.zj.coin.tradeapi.web;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy
@SpringBootApplication
@MapperScan("org.zj.coin.tradeapi.web.dao")
@ComponentScan({"org.zj.coin"})
@EnableFeignClients(basePackages = {"org.zj.coin"})
@EnableEurekaClient
public class CoinTradeApiWebApplication {

  public static void main(String[] args) {
    SpringApplication.run(CoinTradeApiWebApplication.class, args);
  }

}
