package com.wake.platform.service;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.wake.platform.common.BizException;
import com.wake.platform.config.AlipayProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AlipayService {

    private final AlipayProperties properties;

    public String pagePay(String orderNo, String subject, BigDecimal amount) {
        try {
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(properties.getNotifyUrl());
            request.setReturnUrl(properties.getReturnUrl());
            JSONObject bizContent = new JSONObject();
            bizContent.put("out_trade_no", orderNo);
            bizContent.put("total_amount", amount.toPlainString());
            bizContent.put("subject", subject);
            bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
            request.setBizContent(bizContent.toJSONString());
            return client().pageExecute(request).getBody();
        } catch (AlipayApiException ex) {
            throw BizException.badRequest("支付宝下单失败：" + ex.getMessage());
        }
    }

    public boolean verifyNotify(Map<String, String> params) {
        validateAlipayPublicKeyConfig();
        try {
            return AlipaySignature.rsaCheckV1(params, properties.getAlipayPublicKey(),
                    properties.getCharset(), properties.getSignType());
        } catch (AlipayApiException ex) {
            throw BizException.badRequest("支付宝通知验签失败：" + ex.getMessage());
        }
    }

    public AlipayTradeQueryResponse query(String orderNo) {
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            JSONObject bizContent = new JSONObject();
            bizContent.put("out_trade_no", orderNo);
            request.setBizContent(bizContent.toJSONString());
            return client().execute(request);
        } catch (AlipayApiException ex) {
            throw BizException.badRequest("支付宝查询失败：" + ex.getMessage());
        }
    }

    public AlipayTradeRefundResponse refund(String orderNo, BigDecimal amount, String reason) {
        try {
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            JSONObject bizContent = new JSONObject();
            bizContent.put("out_trade_no", orderNo);
            bizContent.put("refund_amount", amount.toPlainString());
            bizContent.put("refund_reason", reason);
            request.setBizContent(bizContent.toJSONString());
            return client().execute(request);
        } catch (AlipayApiException ex) {
            throw BizException.badRequest("支付宝退款失败：" + ex.getMessage());
        }
    }

    private AlipayClient client() {
        if (!StringUtils.hasText(properties.getPrivateKey()) || !StringUtils.hasText(properties.getAlipayPublicKey())) {
            throw BizException.badRequest("支付宝私钥或公钥未配置");
        }
        validateAlipayPublicKeyConfig();
        return new DefaultAlipayClient(properties.getGatewayUrl(), properties.getAppId(), properties.getPrivateKey(),
                properties.getFormat(), properties.getCharset(), properties.getAlipayPublicKey(), properties.getSignType());
    }

    private void validateAlipayPublicKeyConfig() {
        if (isConfiguredWithAppPublicKey()) {
            throw BizException.badRequest("支付宝配置错误：wake.alipay.alipay-public-key 当前填的是应用公钥，请改为支付宝公钥");
        }
    }

    private boolean isConfiguredWithAppPublicKey() {
        if (!StringUtils.hasText(properties.getPrivateKey()) || !StringUtils.hasText(properties.getAlipayPublicKey())) {
            return false;
        }
        try {
            String appPublicKey = deriveAppPublicKey(properties.getPrivateKey());
            return normalizeKey(appPublicKey).equals(normalizeKey(properties.getAlipayPublicKey()));
        } catch (Exception ignored) {
            return false;
        }
    }

    private String deriveAppPublicKey(String privateKey) throws Exception {
        byte[] privateKeyBytes = Base64.getMimeDecoder().decode(normalizeKey(privateKey));
        RSAPrivateCrtKey rsaPrivateKey = (RSAPrivateCrtKey) KeyFactory.getInstance("RSA")
                .generatePrivate(new PKCS8EncodedKeySpec(privateKeyBytes));
        RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(
                rsaPrivateKey.getModulus(),
                rsaPrivateKey.getPublicExponent()
        );
        byte[] publicKeyBytes = KeyFactory.getInstance("RSA")
                .generatePublic(publicKeySpec)
                .getEncoded();
        return Base64.getEncoder().encodeToString(publicKeyBytes);
    }

    private String normalizeKey(String key) {
        return key.replaceAll("\\s+", "")
                .replace("-----BEGINPUBLICKEY-----", "")
                .replace("-----ENDPUBLICKEY-----", "")
                .replace("-----BEGINPRIVATEKEY-----", "")
                .replace("-----ENDPRIVATEKEY-----", "")
                .replace("-----BEGINRSAPRIVATEKEY-----", "")
                .replace("-----ENDRSAPRIVATEKEY-----", "")
                .trim();
    }
}
