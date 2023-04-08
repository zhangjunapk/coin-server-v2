package org.zj.coin.alysisapiweb.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "mock.trade")
public class MockTradeConfig {

  private Future future;

  @Data
  public static class Future {

    private Account usdt;
    private Account coin;
  }

  @Data
  public static class Account {

    private Long id;
    private Integer exchange;
    private String ak;
    private String sk;
  }
}
