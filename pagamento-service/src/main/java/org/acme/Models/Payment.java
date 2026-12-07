package org.acme.Models;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class Payment extends PanacheEntity {
    public Long orderId;
    public BigDecimal amount;
    public String paymentMethod;
    public String status;
    public LocalDateTime transactionDate;
}
