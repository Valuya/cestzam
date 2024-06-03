package be.valuya.cestzam.myminfin;

import be.valuya.cestzam.ConfigParam;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompany;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanyCompositionNode;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearch;
import be.valuya.cestzam.api.model.myminfin.ubo.UboCompanySearchResult;
import be.valuya.cestzam.api.myminfin.MyminfinUboResource;
import be.valuya.cestzam.core.client.error.CestzamClientError;
import be.valuya.cestzam.core.client.request.CestzamRequestService;
import be.valuya.cestzam.core.service.myminfin.rest.MyminfinUboRestClientService;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompaniesSearchRequest;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompaniesSearchResults;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.Company;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompositionTreeNode;
import be.valuya.cestzam.core.service.myminfin.rest.ubo.CompositionTreeRequest;
import be.valuya.cestzam.core.session.CestzamSession;
import be.valuya.cestzam.myminfin.converter.UboCompanyCompositionConverter;
import be.valuya.cestzam.myminfin.converter.UboCompanyConverter;
import be.valuya.cestzam.myminfin.converter.UboCompanySearchConverter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Path;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@ApplicationScoped
@Path("/myminfin/ubo")
public class MyminfinUboController implements MyminfinUboResource {

    @Inject
    CestzamSession cestzamSession;
    @Inject
    MyminfinUboRestClientService myminfinUboRestClientService;
    @Inject
    UboCompanySearchConverter uboCompanySearchConverter;
    @Inject
    UboCompanyCompositionConverter uboCompanyCompositionConverter;
    @Inject
    UboCompanyConverter uboCompanyConverter;
    @Inject
    CestzamRequestService cestzamRequestService;
    @BeanParam
    ConfigParam configParam;


    @Override
    public UboCompanySearchResult searchCompanies(UboCompanySearch companySearch) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        CompaniesSearchRequest searchRequest = uboCompanySearchConverter.convertCompanySearch(companySearch);

        try {
            CompaniesSearchResults companiesSearchResults = myminfinUboRestClientService.getCompaniesSearchResults(cestzamSession.getCookies(), searchRequest);
            return uboCompanySearchConverter.convertCompanySearchResult(companiesSearchResults);
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public UboCompanyCompositionNode getCompanyComposition(String companyId) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        CompositionTreeRequest searchRequest = new CompositionTreeRequest();
        Optional.ofNullable(configParam.getLanguage())
                .ifPresent(searchRequest::setLanguage);

        try {
            CompositionTreeNode companyCompositionTree = myminfinUboRestClientService.getCompanyCompositionTree(cestzamSession.getCookies(), companyId, searchRequest);
            return uboCompanyCompositionConverter.convertCompositionNode(companyCompositionTree);
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public UboCompany confirmCompanyComposition(String companyId) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            Company company = myminfinUboRestClientService.confirmCompany(cestzamSession.getCookies(), companyId);
            return uboCompanyConverter.convertUboCompany(company);
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public InputStream getDocumentContent(Long documentId) {
        Optional.ofNullable(configParam.getTimeout())
                .ifPresent(cestzamRequestService::setClientTimeout);

        try {
            InputStream inputStream = myminfinUboRestClientService.getDocument(cestzamSession.getCookies(), documentId);
            return inputStream;
        } catch (CestzamClientError cestzamClientError) {
            throw new BadRequestException(cestzamClientError);
        }
    }

    @Override
    public void close() throws IOException {

    }
}
