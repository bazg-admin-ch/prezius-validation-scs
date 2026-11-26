package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.urls;

import ch.admin.bazg.prezius.validation.api.ui.api.ServiceUrlsUiApiApi;
import ch.admin.bazg.prezius.validation.api.ui.model.ServiceUrlsResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class GetServiceUrlsUiRestController implements ServiceUrlsUiApiApi {

    private final PreziusServicesUrlProperties preziusServicesUrlProperties;

    @Override
    public ResponseEntity<ServiceUrlsResponseDto> getServiceUrls() {
        final ServiceUrlsResponseDto dto = ServiceUrlsResponseDto.builder()
                .preziusAnalysisServiceBaseUrl(preziusServicesUrlProperties.analysisServiceRootUrl().toString())
                .preziusAuditServiceBaseUrl(preziusServicesUrlProperties.auditServiceRootUrl().toString())
                .preziusBillingServiceBaseUrl(preziusServicesUrlProperties.billingServiceRootUrl().toString())
                .preziusReportingServiceBaseUrl(preziusServicesUrlProperties.reportingServiceRootUrl().toString())
                .preziusRegisterServiceBaseUrl(preziusServicesUrlProperties.registerServiceRootUrl().toString())
                .preziusApplicationServiceBaseUrl(preziusServicesUrlProperties.applicationServiceRootUrl().toString())
                .preziusMatchmakingServiceBaseUrl(preziusServicesUrlProperties.matchmakingServiceRootUrl().toString())
                .preziusOrderServiceBaseUrl(preziusServicesUrlProperties.orderServiceRootUrl().toString())
                .build();
        return ResponseEntity.status(HttpStatus.OK).body(dto);
    }
}
