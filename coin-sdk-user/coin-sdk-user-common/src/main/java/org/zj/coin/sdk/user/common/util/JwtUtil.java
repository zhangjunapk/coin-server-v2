package org.zj.coin.sdk.user.common.util;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import org.jose4j.jwe.ContentEncryptionAlgorithmIdentifiers;
import org.jose4j.jwe.JsonWebEncryption;
import org.jose4j.jwe.KeyManagementAlgorithmIdentifiers;
import org.jose4j.keys.AesKey;
import org.jose4j.lang.JoseException;
import org.zj.coin.sdk.user.common.model.UserInfo;

/**
 * @author ZhangJun
 */
public class JwtUtil {

  private String aesKey;

  public JwtUtil key(String aesKey) {
    this.aesKey = aesKey;
    return this;
  }

  private Key getKey() {
    return new AesKey(aesKey.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * 生成token
   *
   * @param data
   * @return
   * @throws JoseException
   */
  public String getToken(Object data) throws JoseException {
    String jsonData = new Gson().toJson(data);
    Key key = getKey();
    JsonWebEncryption jwe = new JsonWebEncryption();
    jwe.setPayload(jsonData);
    jwe.setAlgorithmHeaderValue(KeyManagementAlgorithmIdentifiers.A128GCMKW);
    jwe.setEncryptionMethodHeaderParameter(
        ContentEncryptionAlgorithmIdentifiers.AES_128_CBC_HMAC_SHA_256);
    jwe.setKey(key);
    return jwe.getCompactSerialization();
  }

  /**
   * 解析token
   *
   * @param token
   * @param c
   * @param <T>
   * @return
   */
  public <T> T parse(String token, Class c) throws JoseException {
    JsonWebEncryption jwe = new JsonWebEncryption();
    jwe.setAlgorithmHeaderValue(KeyManagementAlgorithmIdentifiers.A128GCMKW);
    jwe.setEncryptionMethodHeaderParameter(
        ContentEncryptionAlgorithmIdentifiers.AES_128_CBC_HMAC_SHA_256);
    jwe.setKey(getKey());
    jwe.setCompactSerialization(token);
    String payload = jwe.getPayload();
    Gson gson = new Gson();
    return (T) gson.fromJson(payload, c);
  }

  public static void main(String[] args) throws JoseException {
    UserInfo userInfo = new UserInfo();
    userInfo.setUserId(1232323L);
    Gson gson = new Gson();
    String jsonData = gson.toJson(userInfo);
    JwtUtil jwt = new JwtUtil().key("e45s125878dfjxcn");
    String token = jwt.getToken(jsonData);
    System.out.println("加密出来" + token);
    UserInfo parse = jwt.parse(token, UserInfo.class);
    System.out.println("解密出来:" + parse.getUserId());
  }


  public static String getAesKey(String account) {
    if (account.length() == 16) {
      return account;
    } else if (account.length() > 16) {
      return account.substring(0, 16);
    } else {
      return Strings.padStart(account, 16, '0');
    }
  }

}
