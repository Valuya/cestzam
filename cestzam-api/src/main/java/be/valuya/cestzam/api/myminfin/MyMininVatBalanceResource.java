package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.vatbalance.MyminfinCurrentVatBalance;
import be.valuya.cestzam.api.util.Headers;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.Closeable;

@Tag(name = "myminfin")
@Path("/myminfin/vatbalance")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyMininVatBalanceResource extends Closeable {

    @POST
    @Path("current")
    MyminfinCurrentVatBalance getCurrentVatBalance(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId
    );

}
