package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.ubo.UboCompany;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanyCompositionNode;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearch;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearchResult;
import be.valuya.cestzam.api.util.Headers;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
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
