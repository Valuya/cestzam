package be.valuya.cestzam.api.csam;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.io.Closeable;

@Tag(name = "csam")
@Path("/csam/itsme")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ItsmeResource extends Closeable {

    @POST
    @Path("")
    ItsmeSession startItsmeSession(
            @RequestBody ItsmeSessionInit itsmeSessionInit
    );

    @POST
    @Path("wait")
    ItsmeSession waitItsmeSessionCompletion();

    @POST
    @Path("check")
    ItsmeSession checkItsmeSessionCompletion();

}
