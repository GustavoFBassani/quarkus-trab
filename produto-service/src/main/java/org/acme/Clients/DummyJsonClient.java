package org.acme.Clients;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.acme.DTOs.DummyJsonResponseDTO;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/products")
@RegisterRestClient(baseUri = "https://dummyjson.com")
public interface DummyJsonClient {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    DummyJsonResponseDTO getProducts();
}
