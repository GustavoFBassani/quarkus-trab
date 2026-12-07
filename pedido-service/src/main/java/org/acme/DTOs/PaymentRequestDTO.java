package org.acme.DTOs;

import java.math.BigDecimal;

public class PaymentRequestDTO {
    public Long orderId;
    public BigDecimal amount;
    public String paymentMethod;

    public PaymentRequestDTO() {
    }

    public PaymentRequestDTO(Long orderId, BigDecimal amount, String paymentMethod) {
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }
}
