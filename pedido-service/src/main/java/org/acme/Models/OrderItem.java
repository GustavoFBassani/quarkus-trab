package org.acme.Models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

@Entity
public class OrderItem extends PanacheEntity {

    @ManyToOne
    @JoinColumn(name = "order_id")
    @JsonIgnore
    public Order order;

    public Long productId;
    public Integer quantity;
    public BigDecimal unitPrice;
}
