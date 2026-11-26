package ch.admin.bazg.prezius.validation.adapter.in.rest.ui.urls;

import ch.admin.bazg.prezius.validation.common.ITBase;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class GetServiceUrlsUiRestControllerIT extends ITBase {

    @Autowired
    private MockMvc mockMvc;

    private static final String BASE_URL = "/ui-api/service-urls";

    @Test
    void getServiceUrls_thenAllUrlsAreReturned() throws Exception {
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preziusAnalysisServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusAuditServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusBillingServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusReportingServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusApplicationServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusRegisterServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusMatchmakingServiceBaseUrl").exists())
                .andExpect(jsonPath("$.preziusOrderServiceBaseUrl").exists());
    }

    @Test
    void getServiceUrls_thenResponseMatchesTestJsonFile() throws Exception {
        final Map<String, Object> expectedResponse = readJsonFile();

        final MvcResult result = mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andReturn();

        final ObjectMapper objectMapper = new ObjectMapper();
        final Map<String, Object> actualResponse = objectMapper.readValue(result.getResponse().getContentAsString(), Map.class);

        expectedResponse.forEach((key, value) ->
                org.junit.jupiter.api.Assertions.assertEquals(value, actualResponse.get(key),
                        "URL mismatch for key: " + key)
        );
    }

    private Map<String, Object> readJsonFile() throws Exception {
        final String filePath = "src/test/resources/rest-bodies/response/get-service-urls.json";
        final String content = Files.readString(Paths.get(filePath));
        final ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(content, Map.class);
    }
}
