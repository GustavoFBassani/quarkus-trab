package org.acme.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.acme.Clients.ProductClient;
import org.acme.DTOs.*;
import org.acme.Models.Order;
import org.acme.Models.OrderItem;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class OrderService {

    private static final Logger LOG = Logger.getLogger(OrderService.class);

    @Inject
    @RestClient
    ProductClient productClient;

    @Inject
    PaymentGateway paymentGateway;

    @Transactional
    public Order createOrder(OrderRequestDTO dto) {
        if (dto == null || dto.userId == null || dto.items == null || dto.items.isEmpty()) {
            throw new BadRequestException("Order must contain userId and at least one item");
        }

        Order order = new Order();
        order.userId = dto.userId;
        order.status = "CREATED";
        order.createdAt = LocalDateTime.now();

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequestDTO itemDto : dto.items) {
            if (itemDto.productId == null || itemDto.quantity == null || itemDto.quantity <= 0) {
                throw new BadRequestException("Invalid order item");
            }
            ProductDTO product = productClient.findById(itemDto.productId);
            if (product.stock < itemDto.quantity) {
                throw new BadRequestException("Insufficient stock for product " + product.id);
            }

            productClient.decreaseStock(itemDto.productId, itemDto.quantity);

            OrderItem item = new OrderItem();
            item.order = order;
            item.productId = product.id;
            item.quantity = itemDto.quantity;
            item.unitPrice = product.price;
            order.items.add(item);

            total = total.add(product.price.multiply(BigDecimal.valueOf(itemDto.quantity)));
        }

        order.totalAmount = total;
        order.persist();

        PaymentResponseDTO payment = paymentGateway.process(
                new PaymentRequestDTO(order.id, order.totalAmount, dto.paymentMethod)
        );

        if ("APPROVED".equalsIgnoreCase(payment.status)) {
            order.status = "PAID";
        } else if ("PENDING".equalsIgnoreCase(payment.status)) {
            order.status = "AWAITING_PAYMENT";
        } else {
            order.status = "CANCELLED";
            restoreStock(order);
        }

        LOG.infof("Order %d created with status %s (total: %s)", order.id, order.status, order.totalAmount);
        return order;
    }

    public List<Order> listAll() {
        return Order.listAll();
    }

    public Order findById(Long id) {
        return findExistingOrder(id);
    }

    @Transactional
    public Order cancelOrder(Long id) {
        Order order = findExistingOrder(id);
        if ("CANCELLED".equalsIgnoreCase(order.status)) {
            throw new BadRequestException("Order is already cancelled");
        }
        restoreStock(order);
        order.status = "CANCELLED";
        LOG.infof("Order %d cancelled and stock restored", order.id);
        return order;
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.items) {
            productClient.increaseStock(item.productId, item.quantity);
        }
    }

    private Order findExistingOrder(Long id) {
        Order order = Order.findById(id);
        if (order == null) {
            throw new NotFoundException("Order not found");
        }
        return order;
    }
}
