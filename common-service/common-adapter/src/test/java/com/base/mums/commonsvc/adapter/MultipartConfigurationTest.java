package com.base.mums.commonsvc.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.autoconfigure.web.servlet.MultipartProperties;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.util.unit.DataSize;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MultipartConfigurationTest {

    @Test
    void allowsFilesAcceptedByTheFrontend() throws IOException {
        StandardEnvironment environment = new StandardEnvironment();
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
                .load("application.yml", new ClassPathResource("application.yml"));
        sources.forEach(source -> environment.getPropertySources().addLast(source));

        MultipartProperties properties = Binder.get(environment)
                .bind("spring.servlet.multipart", Bindable.of(MultipartProperties.class))
                .orElseGet(MultipartProperties::new);

        assertThat(properties.getMaxFileSize()).isEqualTo(DataSize.ofMegabytes(10));
        assertThat(properties.getMaxRequestSize()).isEqualTo(DataSize.ofMegabytes(12));
    }
}
