package isep.tabdd.ecommerce.item.dtos.revolut.enums;

import lombok.Getter;

@Getter
public enum RevolutWebhookEvent {
    ORDER_COMPLETED("ORDER_COMPLETED"),
    ORDER_AUTHORISED("ORDER_AUTHORISED"),
    ORDER_CANCELLED("ORDER_CANCELLED"),
    ORDER_PAYMENT_AUTHENTICATED("ORDER_PAYMENT_AUTHENTICATED"),
    ORDER_PAYMENT_DECLINED("ORDER_PAYMENT_DECLINED"),
    ORDER_PAYMENT_FAILED("ORDER_PAYMENT_FAILED");

    private final String value;

    RevolutWebhookEvent(String value) {
        this.value = value;
    }

}