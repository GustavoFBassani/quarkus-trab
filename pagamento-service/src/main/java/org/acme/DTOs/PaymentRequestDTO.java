package org.acme.DTOs;

import java.math.BigDecimal;

public class PaymentRequestDTO {
    public Long orderId;
    public BigDecimal amount;
    public String paymentMethod;
}
