package com.wake.platform.service;

import com.wake.platform.common.BizException;
import com.wake.platform.config.AlipayProperties;
import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AlipayServiceTest {

    @Test
    void queryRejectsAppPublicKeyConfiguredAsAlipayPublicKey() {
        KeyPair keyPair = generateRsaKeyPair();
        AlipayProperties properties = new AlipayProperties();
        properties.setAppId("test-app-id");
        properties.setGatewayUrl("https://openapi-sandbox.dl.alipaydev.com/gateway.do");
        properties.setPrivateKey(encodeKey(keyPair.getPrivate().getEncoded()));
        properties.setAlipayPublicKey(encodeKey(keyPair.getPublic().getEncoded()));
        properties.setCharset("UTF-8");
        properties.setFormat("json");
        properties.setSignType("RSA2");

        AlipayService alipayService = new AlipayService(properties);

        assertThatThrownBy(() -> alipayService.query("TEST_ORDER"))
                .isInstanceOf(BizException.class)
                .hasMessage("支付宝配置错误：wake.alipay.alipay-public-key 当前填的是应用公钥，请改为支付宝公钥");
    }

    @Test
    void verifyNotifyRejectsAppPublicKeyConfiguredAsAlipayPublicKey() {
        KeyPair keyPair = generateRsaKeyPair();
        AlipayProperties properties = new AlipayProperties();
        properties.setPrivateKey(encodeKey(keyPair.getPrivate().getEncoded()));
        properties.setAlipayPublicKey(encodeKey(keyPair.getPublic().getEncoded()));
        properties.setCharset("UTF-8");
        properties.setSignType("RSA2");

        AlipayService alipayService = new AlipayService(properties);

        assertThatThrownBy(() -> alipayService.verifyNotify(Map.of("foo", "bar")))
                .isInstanceOf(BizException.class)
                .hasMessage("支付宝配置错误：wake.alipay.alipay-public-key 当前填的是应用公钥，请改为支付宝公钥");
    }

    private static KeyPair generateRsaKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(2048);
            return keyPairGenerator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate test key pair", ex);
        }
    }

    private static String encodeKey(byte[] keyBytes) {
        return Base64.getEncoder().encodeToString(keyBytes);
    }
}
