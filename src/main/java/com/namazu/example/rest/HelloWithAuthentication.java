package com.namazu.example.rest;

import dev.getelements.elements.sdk.Element;
import dev.getelements.elements.sdk.ElementSupplier;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import static com.namazu.example.HelloWorldApplication.OPENAPI_TAG;
import static dev.getelements.elements.sdk.jakarta.rs.AuthSchemes.SESSION_SECRET;

import com.namazu.example.service.GreetingService;


@Tag(name = OPENAPI_TAG)
@Path("/hellowithauthentication")
public class HelloWithAuthentication {

    private final Element element = ElementSupplier
            .getElementLocal(HelloWithAuthentication.class)
            .get();

    private final GreetingService greetingService = element
            .getServiceLocator()
            .getInstance(GreetingService.class);


    @GET
    @Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
    @Consumes({MediaType.TEXT_PLAIN, MediaType.APPLICATION_JSON})
    @Operation(
            summary = "Greeting with login check",
            description = "Checks if the session token in the header corresponds to at least a USER level user.",
            security = { @SecurityRequirement(name = SESSION_SECRET) }
    )
    public String sayHelloWithAuth() {
        return greetingService.getGreeting();
    }


    @GET
    @Path("/metadata/{key}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            summary = "Get metadata value by key",
            description = "Retrieves the value stored with the provided key in the metadata collection.",
            security = { @SecurityRequirement(name = SESSION_SECRET) }
    )
    public Object getMetadataValue(@PathParam("key") String key) {
        return greetingService.getMetadataValue(key).orElse(null);
    }

    @POST
    @Path("/metadata/{key}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            summary = "Set metadata value by key",
            description = "Sets the given value under the specified key in the metadata collection.",
            security = { @SecurityRequirement(name = SESSION_SECRET) }
    )
    public void setMetadataValue(@PathParam("key") String key, Object value) {
        greetingService.putMetadataValue(key, value);
    }

}
