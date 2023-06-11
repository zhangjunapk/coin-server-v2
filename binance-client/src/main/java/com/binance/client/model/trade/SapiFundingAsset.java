package com.binance.client.model.trade;

import java.math.BigDecimal;

/**
 * @Created by IntelliJ IDEA.
 * @User: root
 * @Time: 2023/5/20 18:15:36
 * @Contract: zhangjun.apk@gmail.com
 */

public class SapiFundingAsset {
  private String asset;
  private BigDecimal free;
  private String locked;
  private String freeze;
  private String withdrawing;
  private String btcValuation;

  public String getAsset() {
    return asset;
  }

  public void setAsset(String asset) {
    this.asset = asset;
  }

  public BigDecimal getFree() {
    return free;
  }

  public void setFree(BigDecimal free) {
    this.free = free;
  }

  public String getLocked() {
    return locked;
  }

  public void setLocked(String locked) {
    this.locked = locked;
  }

  public String getFreeze() {
    return freeze;
  }

  public void setFreeze(String freeze) {
    this.freeze = freeze;
  }

  public String getWithdrawing() {
    return withdrawing;
  }

  public void setWithdrawing(String withdrawing) {
    this.withdrawing = withdrawing;
  }

  public String getBtcValuation() {
    return btcValuation;
  }

  public void setBtcValuation(String btcValuation) {
    this.btcValuation = btcValuation;
  }
}
