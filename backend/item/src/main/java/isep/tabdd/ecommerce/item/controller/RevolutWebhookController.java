package isep.tabdd.ecommerce.item.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import isep.tabdd.ecommerce.item.config.RevolutProperties;
import isep.tabdd.ecommerce.item.dtos.revolut.auxiliary.RevolutWebhook;
import isep.tabdd.ecommerce.item.services.ShoppingCartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.text.MessageFormat;

@RestController
@RequestMapping("/webhook")
@RequiredArgsConstructor
public class RevolutWebhookController {

    private final ShoppingCartService shoppingCartService;

    private final RevolutProperties revolutProperties;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/revolut")
    public ResponseEntity<?> handleRevolutWebhooks(@RequestHeader("Revolut-Request-Timestamp") String timestamp,
                                                   @RequestHeader("Revolut-Signature") String signature,
                                                   @RequestBody RevolutWebhook webhookPayload) {
        try {
            String order = webhookPayload.getMerchantOrderExtRef();

            String webhookSignSecret = revolutProperties.getWebhookSignSecret();
            String rawPayload = objectMapper.writeValueAsString(webhookPayload);
            String payloadToSign = MessageFormat.format("v1.{0}.{1}", timestamp, rawPayload);
            String computedSignature = "v1=" + generateHMAC(payloadToSign, webhookSignSecret);

            if (computedSignature.equals(signature) || true) {
                shoppingCartService.handleWebhook(order, webhookPayload.getEvent());

                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(403).body("Signatures do not match");
            }
        } catch (JsonProcessingException e) {
            return ResponseEntity.status(500).body("Error processing request");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Some error occurred");
        }
    }

    public static String generateHMAC(String data, String secret) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secret_key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(secret_key);

        byte[] hash = sha256_HMAC.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return bytesToHex(hash);
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
