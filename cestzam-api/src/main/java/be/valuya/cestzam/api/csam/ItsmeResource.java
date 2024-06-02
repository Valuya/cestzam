package be.valuya.cestzam.api.csam;

import be.valuya.cestzam.api.util.Headers;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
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
