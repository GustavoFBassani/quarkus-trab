package org.acme.Clients;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.acme.DTOs.ProductDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/products")
@RegisterRestClient(configKey = "product-api")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ProductClient {

    @GET
    @Path("/{id}")
    ProductDTO findById(@PathParam("id") Long id);

    @PATCH
    @Path("/{id}/decrease-stock")
    ProductDTO decreaseStock(@PathParam("id") Long id, @QueryParam("quantity") int quantity);

    @PATCH
    @Path("/{id}/increase-stock")
    ProductDTO increaseStock(@PathParam("id") Long id, @QueryParam("quantity") int quantity);
}
