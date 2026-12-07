package org.acme.Controllers;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.acme.DTOs.ProductDTO;
import org.acme.Models.Product;
import org.acme.Service.ProductService;

import java.util.List;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProduteResource {

    @Inject
    ProductService productService;

    @GET
    public List<Product> listAll() {
        return productService.listAll();
    }

    @GET
    @Path("/{id}")
    public Product findById(@PathParam("id") Long id) {
        return productService.findById(id);
    }

    @POST
    public Response create(ProductDTO dto) {
        Product created = productService.createProduct(dto);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @POST
    @Path("/sync")
    public Response sync() {
        List<Product> synced = productService.syncProducts();
        return Response.ok(synced).build();
    }

    @PATCH
    @Path("/{id}/decrease-stock")
    public Product decreaseStock(@PathParam("id") Long id, @QueryParam("quantity") int quantity) {
        return productService.decreaseStock(id, quantity);
    }

    @PATCH
    @Path("/{id}/increase-stock")
    public Product increaseStock(@PathParam("id") Long id, @QueryParam("quantity") int quantity) {
        return productService.increaseStock(id, quantity);
    }
}
