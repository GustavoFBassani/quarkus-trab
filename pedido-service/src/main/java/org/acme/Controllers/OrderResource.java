package org.acme.Controllers;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.DTOs.OrderRequestDTO;
import org.acme.Models.Order;
import org.acme.Service.OrderService;

import java.util.List;

@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    OrderService orderService;

    @POST
    public Response create(OrderRequestDTO dto) {
        Order created = orderService.createOrder(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    public List<Order> listAll() {
        return orderService.listAll();
    }

    @GET
    @Path("/{id}")
    public Order findById(@PathParam("id") Long id) {
        return orderService.findById(id);
    }

    @PATCH
    @Path("/{id}/cancel")
    public Order cancel(@PathParam("id") Long id) {
        return orderService.cancelOrder(id);
    }
}
