package org.zj.coin.sdk.user.common.util;

import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import de.mkammerer.argon2.Argon2Factory.Argon2Types;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * @author ZhangJun
 */
public class PasswordUtil {


  private Argon2 getArgon2() {
    return Argon2Factory.create(Argon2Types.ARGON2id, 32, 64);
  }

  public String generatePassword(String rawPassword) {
    Argon2 argon2 = getArgon2();
    return argon2.hash(2, 15 * 1024, 1, rawPassword.toCharArray());
  }

  /**
   * @param rawPassword 明文密码
   * @param dbPassword  argon2 hash 后的密码
   * @return
   */
  public boolean isMatch(String rawPassword, String dbPassword) {
    Argon2 argon2 = getArgon2();
    return argon2.verify(dbPassword, rawPassword.toCharArray());
  }

  private String toMd5(String rawPassword){
    try {
      byte[] bytes = rawPassword.getBytes(StandardCharsets.UTF_8);
      MessageDigest md5 = MessageDigest.getInstance("md5");
      byte[] digest = md5.digest(bytes);
      return new String(digest);
    } catch (NoSuchAlgorithmException e) {
      e.printStackTrace();
    }
    return null;
  }


  public static void main(String[] args) {
    PasswordUtil passwordUtil = new PasswordUtil();
    String rawPassword = "zhangjun249";
    rawPassword=passwordUtil.toMd5(rawPassword);
    String hash = passwordUtil.generatePassword(rawPassword);
    System.out.println(hash);
    boolean match = passwordUtil.isMatch(rawPassword, hash);
    System.out.println(match);
  }

}
