package com.backend_frameworks.minha_estante.controller;

import com.backend_frameworks.minha_estante.service.LivroService;
import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivroController.class)
@ImportAutoConfiguration({
        SpringDocConfiguration.class, SpringDocConfigProperties.class, SpringDocWebMvcConfiguration.class
})
class LivroOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LivroService livroService;

    @Test
    void deveDocumentarAsRespostasEContratosDosLivros() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/livros'].post.responses.keys()",
                        containsInAnyOrder("201", "400")))
                .andExpect(jsonPath("$.paths['/livros'].get.responses.keys()",
                        containsInAnyOrder("200", "400")))
                .andExpect(jsonPath("$.paths['/livros/{id}'].get.responses.keys()",
                        containsInAnyOrder("200", "400", "404")))
                .andExpect(jsonPath("$.paths['/livros/{id}'].put.responses.keys()",
                        containsInAnyOrder("200", "400", "404")))
                .andExpect(jsonPath("$.paths['/livros/{id}'].delete.responses.keys()",
                        containsInAnyOrder("204", "400", "404")))
                .andExpect(jsonPath("$.paths['/livros'].post.requestBody.content['application/json'].schema['$ref']")
                        .value("#/components/schemas/LivroRequest"))
                .andExpect(jsonPath("$.paths['/livros'].get.responses['200'].content['*/*'].schema.items['$ref']")
                        .value("#/components/schemas/LivroResponse"))
                .andExpect(jsonPath("$.paths['/livros'].get.parameters[*].name",
                        containsInAnyOrder("titulo", "autor", "genero", "tipoLeitura", "statusLeitura")))
                .andExpect(jsonPath("$.paths['/livros/{id}'].get.parameters[0].schema.format").value("uuid"))
                .andExpect(jsonPath("$.paths['/livros/{id}'].delete.responses['204'].content").doesNotExist());
    }
}
