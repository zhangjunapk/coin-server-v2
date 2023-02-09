package org.zj.coin.configweb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableDiscoveryClient
@EnableEurekaClient
@SpringBootApplication
@MapperScan("org.zj.coin.configweb.dao")
@EnableFeignClients
public class CoinConfigWebApplication {

  public static void main(String[] args) {
    SpringApplication.run(CoinConfigWebApplication.class, args);
  }

}
