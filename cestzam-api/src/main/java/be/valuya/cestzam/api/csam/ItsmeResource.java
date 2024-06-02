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
@Path("/csam/itsme")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ItsmeResource extends Closeable {

    @POST
    @Path("")
    ItsmeSession startItsmeSession(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            @RequestBody ItsmeSessionInit itsmeSessionInit
    );

    @POST
    @Path("wait")
    ItsmeSession waitItsmeSessionCompletion(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId
    );

    @POST
    @Path("check")
    ItsmeSession checkItsmeSessionCompletion(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId
    );

}
