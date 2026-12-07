package org.acme.Service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.acme.Clients.PaymentClient;
import org.acme.DTOs.PaymentRequestDTO;
import org.acme.DTOs.PaymentResponseDTO;
import org.eclipse.microprofile.faulttolerance.Fallback;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class PaymentGateway {

    private static final Logger LOG = Logger.getLogger(PaymentGateway.class);

    @Inject
    @RestClient
    PaymentClient paymentClient;

    @Timeout(5000)
    @Retry(maxRetries = 2, delay = 500)
    @Fallback(fallbackMethod = "paymentFallback")
    public PaymentResponseDTO process(PaymentRequestDTO request) {
        return paymentClient.processPayment(request);
    }

    public PaymentResponseDTO paymentFallback(PaymentRequestDTO request) {
        LOG.warnf("Payment service unavailable for order %d; setting status to PENDING", request.orderId);
        PaymentResponseDTO fallback = new PaymentResponseDTO();
        fallback.orderId = request.orderId;
        fallback.amount = request.amount;
        fallback.paymentMethod = request.paymentMethod;
        fallback.status = "PENDING";
        return fallback;
    }
}
