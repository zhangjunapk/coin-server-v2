package org.zj.coin.alysisapiweb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAspectJAutoProxy
@EnableEurekaClient
@SpringBootApplication
@ComponentScan("org.zj.coin")
@MapperScan("org.zj.coin.alysisapiweb.dao")
@EnableFeignClients(basePackages = {"org.zj.coin.configproxy.feign","org.zj.cointradeproxy.feign"})
@EnableScheduling
public class CoinAnalysisApiWebApplication {

  public static void main(String[] args) {
    SpringApplication.run(CoinAnalysisApiWebApplication.class, args);
  }

}
