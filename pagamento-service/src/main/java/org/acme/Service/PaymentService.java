package org.acme.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.acme.DTOs.PaymentRequestDTO;
import org.acme.Models.Payment;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class PaymentService {

    private static final Logger LOG = Logger.getLogger(PaymentService.class);
    private static final Set<String> VALID_METHODS = Set.of("PIX", "CARD", "BOLETO");
    private static final BigDecimal MAX_AUTO_APPROVAL = new BigDecimal("10000.00");

    @Transactional
    public Payment processPayment(PaymentRequestDTO dto) {
        if (dto == null || dto.orderId == null || dto.amount == null || dto.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Invalid payment data");
        }

        String method = dto.paymentMethod == null ? "" : dto.paymentMethod.trim().toUpperCase();
        boolean approved = VALID_METHODS.contains(method) && dto.amount.compareTo(MAX_AUTO_APPROVAL) <= 0;

        Payment payment = new Payment();
        payment.orderId = dto.orderId;
        payment.amount = dto.amount;
        payment.paymentMethod = method;
        payment.status = approved ? "APPROVED" : "REJECTED";
        payment.transactionDate = LocalDateTime.now();
        payment.persist();

        LOG.infof("Payment %s for order %d (%s - %s)", payment.status, payment.orderId, payment.paymentMethod, payment.amount);
        return payment;
    }

    public List<Payment> listAll() {
        return Payment.listAll();
    }

    public Payment findByOrderId(Long orderId) {
        Payment payment = Payment.find("orderId", orderId).firstResult();
        if (payment == null) {
            throw new NotFoundException("Payment not found for order " + orderId);
        }
        return payment;
    }
}
