package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.mandate.MandateActivationRequest;
import be.valuya.cestzam.api.model.myminfin.mandate.MyMinfinMandate;
import be.valuya.cestzam.api.model.myminfin.mandate.MyminfinMandateSearch;
import be.valuya.cestzam.api.model.myminfin.session.CestzmMyminfinSession;
import be.valuya.cestzam.api.util.ResultPage;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.io.Closeable;

@Tag(name = "myminfin")
@Path("/myminfin/mandate")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyminfinMandateResource extends Closeable {

    @POST
    @Path("/list")
    ResultPage<MyMinfinMandate> listMandates(MyminfinMandateSearch mandateSearch);

    @POST
    @Path("/activate")
    CestzmMyminfinSession activateMandate(MandateActivationRequest mandateActivationRequest);

    @POST
    @Path("/deactivate")
    CestzmMyminfinSession deactivateMandate();

}
