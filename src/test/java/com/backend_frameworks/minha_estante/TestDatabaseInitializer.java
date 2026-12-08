package com.backend_frameworks.minha_estante;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;

import java.util.Map;
import java.util.regex.Pattern;

public final class TestDatabaseInitializer
        implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Pattern TEST_DATABASE_URL = Pattern.compile(
            "jdbc:postgresql://(?:[a-zA-Z0-9.-]+|\\[[0-9a-fA-F:]+\\])(?::[0-9]+)?/minha_estante_test");

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        var propertySources = context.getEnvironment().getPropertySources();
        var systemEnvironment = propertySources.get(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        String url = requireVariable(systemEnvironment, "TEST_DB_URL");
        if (!TEST_DATABASE_URL.matcher(url).matches()) {
            throw new IllegalStateException(
                    "TEST_DB_URL deve apontar para minha_estante_test em uma URL JDBC PostgreSQL sem parâmetros.");
        }

        String user = requireVariable(systemEnvironment, "TEST_DB_USER");
        String password = requireVariable(systemEnvironment, "TEST_DB_PASSWORD");
        propertySources.addFirst(new MapPropertySource("testDatabase", Map.of(
                "spring.datasource.url", url,
                "spring.datasource.username", user,
                "spring.datasource.password", password,
                "spring.jpa.hibernate.ddl-auto", "update"
        )));
    }

    private static String requireVariable(PropertySource<?> environment, String name) {
        if (environment != null && environment.getProperty(name) instanceof String value && !value.isBlank()) {
            return value;
        }
        throw new IllegalStateException("Defina a variável de ambiente " + name + " para os testes de integração.");
    }
}
