package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.ConfigParam;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocument;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentKey;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentProvider;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsDownloadRequest;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsProvidersSearch;
import be.valuya.cestzam.api.model.myminfin.document.MyminfinDocumentsSearch;
import be.valuya.cestzam.api.myminfin.MyminfinDocumentsResource;
import be.valuya.cestzam.api.util.ResultPage;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.client.request.CestzamRequestService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinDocumentsRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentKey;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentProvidersResponse;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentStream;
import be.valuya.cestzam.core.service.myminfin.rest.documents.DocumentsListResponse;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.myminfin.converter.MymininDocumentConverter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
@Path("/myminfin/documents")
public class MyminfinDocumentController implements MyminfinDocumentsResource {

    @Inject
    CestzamSession cestzamSession;
    @Inject
    MyminfinDocumentsRestClientService myminfinDocumentsRestClientService;
    @Inject
    MymininDocumentConverter mymininDocumentConverter;
    @Inject
    CestzamRequestService cestzamRequestService;
    @BeanParam
    ConfigParam configParam;


    @Override
    public ResultPage<MyminfinDocumentProvider> searchDocumentProviders(MyminfinDocumentsProvidersSearch providersSearch) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            DocumentProvidersResponse providers = myminfinDocumentsRestClientService.getProviders(cestzamSession);
            List<MyminfinDocumentProvider> myminfinDocumentProviders = providers.getGroupsByProvider().entrySet()
                    .stream()
                    .map(e -> mymininDocumentConverter.toMyminfinDocumentProvider(e.getKey(), e.getValue()))
                    .collect(Collectors.toList());
            ResultPage<MyminfinDocumentProvider> resultPage = new ResultPage<>(myminfinDocumentProviders.size(), myminfinDocumentProviders);
            return resultPage;
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public ResultPage<MyminfinDocument> searchDocuments(MyminfinDocumentsSearch documentsSearch) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);


        try {
            String provider = documentsSearch.getProvider();
            DocumentsListResponse documentsListResponse = myminfinDocumentsRestClientService.listProviderDocuments(cestzamSession, provider);
            List<MyminfinDocument> myminfinDocuments = documentsListResponse.getDocumentDescriptionList()
                    .stream()
                    .map(e -> mymininDocumentConverter.toMyminfinDocument(e))
                    .collect(Collectors.toList());
            ResultPage<MyminfinDocument> resultPage = new ResultPage<>(myminfinDocuments.size(), myminfinDocuments);
            return resultPage;
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public Response downloadDocument(MyminfinDocumentsDownloadRequest downloadRequest) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        MyminfinDocumentKey myminfinDocumentKey = downloadRequest.getDocumentKey();
        DocumentKey documentKey = mymininDocumentConverter.toDocumentKey(myminfinDocumentKey);
        try {
            DocumentStream documentStream = myminfinDocumentsRestClientService.downloadDocument(cestzamSession, documentKey);
            InputStream inputStream = documentStream.getInputStream();
            String fileName = documentStream.getFileName();
            String mimeType = documentStream.getMimeType();

            return Response.ok()
                    .entity(inputStream)
                    .header("content-type", mimeType)
                    .header("content-disposition", "attachment; filename=" + fileName)
                    .build();
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public void close() throws IOException {

    }
}
