package be.valuya.cestzam.api.myminfin;


import be.valuya.cestzam.api.model.myminfin.session.MyminfinCapacityInit;
import be.valuya.cestzam.api.model.myminfin.session.CestzmMyminfinSession;
import be.valuya.cestzam.api.util.CestzamHeaders;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.io.Closeable;

@Tag(name = "myminfin")
@Path("/myminfin/session")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyminfinSessionResource extends Closeable {

    @POST
    @Path("init")
    CestzmMyminfinSession startSession();

    @POST
    @Path("/capacity/init")
    CestzmMyminfinSession setSessionCapacity(
            @HeaderParam(CestzamHeaders.HEADER_SESSION_ID) String sessionId,
            @RequestBody MyminfinCapacityInit capacityInit
    );

}
