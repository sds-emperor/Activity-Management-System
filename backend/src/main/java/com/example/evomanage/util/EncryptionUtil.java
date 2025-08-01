package com.example.evomanage.util;

import org.jasypt.encryption.pbe.StandardPBEStringEncryptor;

public class EncryptionUtil {

    public static void main(String[] args) {
        StandardPBEStringEncryptor encryptor = new StandardPBEStringEncryptor();
        // 1. 设置加密主密钥，必须与 bootstrap.yml 中 jasypt.encryptor.password 的值一致
        encryptor.setPassword("EvoManageSuperSecretKeyForJasypt2024!P@$$wOrd");
        // 2. 设置加密算法，必须与 bootstrap.yml 中 jasypt.encryptor.algorithm 的值一致 (如果指定了的话)
        encryptor.setAlgorithm("PBEWithMD5AndDES");

        // 3. 定义需要加密的明文字符串
        String mysqlPassword = "sds22060343";
        String redisPassword = "sds22060343"; // 您提到也使用此密码
        String jwtSecret = "mySecretKey1234567890";

        // 4. 执行加密
        String encryptedMysqlPassword = encryptor.encrypt(mysqlPassword);
        String encryptedRedisPassword = encryptor.encrypt(redisPassword);
        String encryptedJwtSecret = encryptor.encrypt(jwtSecret);

        // 5. 打印加密后的字符串
        System.out.println("Encrypted MySQL Password: " + encryptedMysqlPassword);
        System.out.println("Encrypted Redis Password: " + encryptedRedisPassword);
        System.out.println("Encrypted JWT Secret: " + encryptedJwtSecret);
        
        System.out.println("\n--- 使用方法 ---");
        System.out.println("将上面生成的加密字符串（不包含 'Encrypted MySQL Password: ' 等前缀）替换到 application.yml 中对应的属性值。");
        System.out.println("例如：spring.datasource.password: " + encryptedMysqlPassword);
        System.out.println("确保 application.yml 中的值是 ENC(加密后的值) 的形式，Jasypt 会自动处理，您只需要填入加密后的密文即可。但更常见的做法是直接填入密文，Jasypt会自动解密。");
        System.out.println("实际项目中，Jasypt Spring Boot Starter 会自动识别配置文件中 ENC(...) 包裹的值并解密，或者直接解密未被ENC包裹的、之前已用相同密钥加密的值。");
        System.out.println("为了清晰，推荐在 application.yml 中使用 ENC() 包裹加密值，如： ENC(" + encryptedMysqlPassword + ")");
    }
} 