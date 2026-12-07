package org.acme.Controllers;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.DTOs.PaymentRequestDTO;
import org.acme.Models.Payment;
import org.acme.Service.PaymentService;

import java.util.List;

@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentResource {

    @Inject
    PaymentService paymentService;

    @POST
    public Response processPayment(PaymentRequestDTO dto) {
        Payment payment = paymentService.processPayment(dto);
        return Response.status(Response.Status.CREATED).entity(payment).build();
    }

    @GET
    public List<Payment> listAll() {
        return paymentService.listAll();
    }

    @GET
    @Path("/order/{orderId}")
    public Payment findByOrderId(@PathParam("orderId") Long orderId) {
        return paymentService.findByOrderId(orderId);
    }
}
