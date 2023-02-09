package org.zj.coineurekaserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@EnableEurekaServer
@SpringBootApplication
public class CoinEurekaServerApplication {
  public static void main(String[] args) {
    SpringApplication.run(CoinEurekaServerApplication.class, args);
  }
}
