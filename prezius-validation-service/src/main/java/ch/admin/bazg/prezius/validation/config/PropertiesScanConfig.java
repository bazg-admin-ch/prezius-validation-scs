package ch.admin.bazg.prezius.validation.config;

import ch.admin.bazg.prezius.validation.ValidationServiceApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationPropertiesScan(basePackageClasses = ValidationServiceApplication.class)
public class PropertiesScanConfig {
}