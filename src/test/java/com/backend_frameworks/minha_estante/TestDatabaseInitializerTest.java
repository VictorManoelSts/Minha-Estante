package com.backend_frameworks.minha_estante;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestDatabaseInitializerTest {

    private final TestDatabaseInitializer initializer = new TestDatabaseInitializer();

    @Test
    void deveUsarCredenciaisExclusivasDosTestes() {
        String url = "jdbc:postgresql://localhost:5432/minha_estante_test";
        try (var context = contextoCom(Map.of(
                "DB_URL", "jdbc:postgresql://localhost:5432/minha_estante",
                "DB_USER", "usuario_principal",
                "DB_PASSWORD", "valor-principal",
                "TEST_DB_URL", url,
                "TEST_DB_USER", "usuario_teste",
                "TEST_DB_PASSWORD", "valor-teste"))) {
            initializer.initialize(context);

            assertEquals(url, context.getEnvironment().getProperty("spring.datasource.url"));
            assertEquals("usuario_teste", context.getEnvironment().getProperty("spring.datasource.username"));
            assertEquals("valor-teste", context.getEnvironment().getProperty("spring.datasource.password"));
        }
    }

    @Test
    void deveRejeitarBancoPrincipalSemExporAUrl() {
        String url = "jdbc:postgresql://localhost:5432/minha_estante";
        try (var context = contextoCom(Map.of(
                "TEST_DB_URL", url,
                "TEST_DB_USER", "usuario_teste",
                "TEST_DB_PASSWORD", "valor-teste"))) {
            var erro = assertThrows(IllegalStateException.class, () -> initializer.initialize(context));

            assertFalse(erro.getMessage().contains(url));
        }
    }

    @Test
    void deveRejeitarConfiguracaoAusenteMesmoComBancoPrincipalConfigurado() {
        try (var context = contextoCom(Map.of(
                "DB_URL", "jdbc:postgresql://localhost:5432/minha_estante",
                "DB_USER", "usuario_principal",
                "DB_PASSWORD", "valor-principal"))) {
            assertThrows(IllegalStateException.class, () -> initializer.initialize(context));
        }
    }

    private GenericApplicationContext contextoCom(Map<String, Object> variaveis) {
        var context = new GenericApplicationContext();
        String nome = StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME;
        context.getEnvironment().getPropertySources().replace(
                nome, new SystemEnvironmentPropertySource(nome, variaveis));
        return context;
    }
}
