package ch.admin.bazg.prezius.validation.adapter.in.frontendconfig.configuration;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
class ConfigurationDTO {
    String authority;
    String applicationUrl;
    String clientId;
    String redirectUrl;
    boolean mockPams;
    String pamsEnvironment;
    List<String> tokenAwarePatterns;
}
