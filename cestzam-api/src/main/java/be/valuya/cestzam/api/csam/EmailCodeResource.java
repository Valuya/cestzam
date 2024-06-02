package be.valuya.cestzam.api.csam;

import be.valuya.cestzam.api.util.Headers;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.Closeable;

@Tag(name = "csam")
@Path("/csam/emailcode")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface EmailCodeResource extends Closeable {

    @POST
    @Path("")
    EmailCodeSession startEmailCodeSession(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            @RequestBody EmailCodeSessionInit emailCodeSessionInit
    );

    @POST
    @Path("/code")
    EmailCodeSession submitEmailCode(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            @RequestBody EmailCodeSessionChallengeResponse challengeResponse
    );

    @POST
    @Path("wait")
    EmailCodeSession waitEmailCodeSessionCompletion(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId
    );

    @POST
    @Path("check")
    EmailCodeSession checkEmailCodeSessionCompletion(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId
    );

}
