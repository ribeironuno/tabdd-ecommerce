package isep.tabdd.ecommerce.item.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import isep.tabdd.ecommerce.item.clients.RevolutFeignClient;
import isep.tabdd.ecommerce.item.dtos.Wrapper;
import isep.tabdd.ecommerce.item.dtos.revolut.enums.RevolutWebhookEvent;
import isep.tabdd.ecommerce.item.dtos.revolut.requests.CreateOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.CancelOrderRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.ErrorRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.OrderInfoRevolut;
import isep.tabdd.ecommerce.item.dtos.revolut.responses.RefundOrderRevolut;
import isep.tabdd.ecommerce.item.utils.NumericConversionUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Log4j2
@Service
@RequiredArgsConstructor
public class RevolutService {

    private final RevolutFeignClient revolutClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public Wrapper<OrderInfoRevolut, ErrorRevolut> createOrder(CreateOrderRevolut createOrderDto) {
        try {
            OrderInfoRevolut response = revolutClient.createOrder(createOrderDto);
            return createSuccessWrapper(response);
        } catch (Exception e) {
            return handleFeignException(e);
        }
    }

    public Wrapper<OrderInfoRevolut, ErrorRevolut> captureOrder(String orderId, BigDecimal amount) {
        try {
            int captureIntValue = NumericConversionUtils.bigDecimalToInt(amount, 2);

            OrderInfoRevolut response = revolutClient.captureOrder(orderId, Map.of("amount", captureIntValue));

            return createSuccessWrapper(response);

        } catch (Exception e) {
            return handleFeignException(e);

        }
    }

    public Wrapper<RefundOrderRevolut, ErrorRevolut> refundOrder(String orderId, RefundOrderRevolut refundPaymentDto) {
        try {
            RefundOrderRevolut response = revolutClient.refundOrder(orderId, refundPaymentDto);
            return createSuccessWrapper(response);

        } catch (Exception e) {
            return handleFeignException(e);
        }
    }

    public Wrapper<CancelOrderRevolut, ErrorRevolut> cancelOrder(String orderId) {
        try {
            CancelOrderRevolut response = revolutClient.cancelOrder(orderId);
            return createSuccessWrapper(response);

        } catch (Exception e) {
            return handleFeignException(e);
        }
    }

    public Wrapper<OrderInfoRevolut, ErrorRevolut> getOrder(String orderId) {
        try {
            OrderInfoRevolut response = revolutClient.getOrder(orderId);
            return createSuccessWrapper(response);

        } catch (Exception e) {
            return handleFeignException(e);
        }
    }

    // Utils methods

    private <T> Wrapper<T, ErrorRevolut> createSuccessWrapper(T response) {
        Wrapper<T, ErrorRevolut> wrapperResponse = new Wrapper<>();
        wrapperResponse.setError(false);
        wrapperResponse.setSuccessPayload(response);
        return wrapperResponse;
    }

    private <T> Wrapper<T, ErrorRevolut> handleFeignException(Exception e1) {
        Wrapper<T, ErrorRevolut> wrapperResponse = new Wrapper<>();
        e1.printStackTrace();
        wrapperResponse.setError(true);
        wrapperResponse.setSuccessPayload(null);
        if (e1 instanceof FeignException fe) {
            ErrorRevolut errorResponse = null;
            try {
                if (!fe.contentUTF8().isEmpty()) {
                    errorResponse = objectMapper.readValue(fe.contentUTF8(), ErrorRevolut.class);
                }
            } catch (Exception e2) {
                log.error("Error parsing FeignException content to ErrorRevolutResponse: {}", e2.getMessage());
            }
            wrapperResponse.setStatusCode(HttpStatusCode.valueOf(fe.status()).value());
            wrapperResponse.setErrorPayload(errorResponse);

        } else {
            log.error("Error communicating with revolut : {}", e1.getMessage());

            ErrorRevolut revolutResponse = new ErrorRevolut();
            revolutResponse.setTimestamp(new Date().getTime());
            revolutResponse.setMessage("Generic error. Consult logs.");

            wrapperResponse.setErrorPayload(revolutResponse);
            wrapperResponse.setStatusCode(500);
        }
        return wrapperResponse;
    }
}
