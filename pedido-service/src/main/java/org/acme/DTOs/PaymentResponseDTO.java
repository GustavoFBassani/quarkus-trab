package org.acme.DTOs;

import java.math.BigDecimal;

public class PaymentResponseDTO {
    public Long id;
    public Long orderId;
    public BigDecimal amount;
    public String paymentMethod;
    public String status;
}
