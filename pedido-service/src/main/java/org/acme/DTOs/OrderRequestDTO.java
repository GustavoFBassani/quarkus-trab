package org.acme.DTOs;

import java.util.List;

public class OrderRequestDTO {
    public Long userId;
    public String paymentMethod;
    public List<OrderItemRequestDTO> items;
}
