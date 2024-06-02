package be.valuya.cestzam.api.myminfin;

import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocument;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentProvider;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsDownloadRequest;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsProvidersSearch;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsSearch;
import be.valuya.cestzam.api.util.Headers;
import be.valuya.cestzam.api.util.ResultPage;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import javax.ws.rs.Consumes;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.io.Closeable;
import java.io.InputStream;

@Tag(name = "myminfin")
@Path("/myminfin/documents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface MyminfinDocumentsResource extends Closeable {

    @POST
    @Path("providers")
    ResultPage<MyminfinDocumentProvider> searchDocumentProviders(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            MyminfinDocumentsProvidersSearch providersSearch);

    @POST
    @Path("search")
    ResultPage<MyminfinDocument> searchDocuments(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            MyminfinDocumentsSearch documentsSearch);

    @POST
    @Path("download")
    InputStream downloadDocument(
            @HeaderParam(Headers.HEADER_SESSION_ID) String sessionId,
            MyminfinDocumentsDownloadRequest downloadRequest);


}
