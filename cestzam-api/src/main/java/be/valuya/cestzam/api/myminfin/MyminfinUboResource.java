package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.ubo.UboCompany;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanyCompositionNode;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearch;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearchResult;
import be.valuya.cestzam.api.util.Headers;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.io.Closeable;
import java.io.InputStream;

@Tag(name = "myminfin")
@Path("/myminfin/ubo")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyminfinUboResource extends Closeable {

    @POST
    @Path("companies/search")
    UboCompanySearchResult searchCompanies(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            UboCompanySearch companySearch);

    @POST
    @Path("company/{companyId}/composition")
    UboCompanyCompositionNode getCompanyComposition(@PathParam("companyId") String companyId,
                                                    @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId);

    @POST
    @Path("company/{companyId}/confirm")
    UboCompany confirmCompanyComposition(@PathParam("companyId") String companyId,
                                         @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId);

    @POST
    @Path("document/{documentId}/content")
    @Produces(MediaType.WILDCARD)
    InputStream getDocumentContent(@PathParam("documentId") Long documentId,
                                   @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId);

}
