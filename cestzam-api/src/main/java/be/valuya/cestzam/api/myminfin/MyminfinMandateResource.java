package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.mandate.MandateActivationRequest;
import be.valuya.cestzam.api.model.myminfin.mandate.MyMinfinMandate;
import be.valuya.cestzam.api.model.myminfin.mandate.MyminfinMandateSearch;
import be.valuya.cestzam.api.model.myminfin.session.MyminfinSession;
import be.valuya.cestzam.api.util.Headers;
import be.valuya.cestzam.api.util.ResultPage;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.Closeable;

@Tag(name = "myminfin")
@Path("/myminfin/mandate")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyminfinMandateResource extends Closeable {

    @POST
    @Path("/list")
    ResultPage<MyMinfinMandate> listMandates(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            MyminfinMandateSearch mandateSearch);

    @POST
    @Path("/activate")
    MyminfinSession activateMandate(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            MandateActivationRequest mandateActivationRequest);

    @POST
    @Path("/deactivate")
    MyminfinSession deactivateMandate(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId);

}
