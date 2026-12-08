
package com.backend_frameworks.minha_estante.controller;

import com.backend_frameworks.minha_estante.dto.request.LivroRequest;
import com.backend_frameworks.minha_estante.dto.response.LivroResponse;
import com.backend_frameworks.minha_estante.enums.*;
import com.backend_frameworks.minha_estante.exception.GlobalExceptionHandler;
import com.backend_frameworks.minha_estante.repository.LivroRepository;
import com.backend_frameworks.minha_estante.service.LivroService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LivroControllerTest {

    @Mock
    private LivroService livroService;

    @InjectMocks
    private LivroController livroController;

    private MockMvc mockMvc;

    private final UUID livroId = UUID.randomUUID();

    private final Genero genero = Genero.FANTASIA;
    private final TipoLeitura tipo = TipoLeitura.FISICO;

    @BeforeEach
    void configurar() {
        mockMvc = criarMockMvc(livroController);
    }

    private MockMvc criarMockMvc(LivroController controller) {
        return MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private String criarJson() {
        return """
            {
              "titulo": "O Hobbit",
              "autor": "J.R.R. Tolkien",
              "paginas": 310,
              "paginaAtual": 150,
              "genero": "%s",
              "tipoLeitura": "%s",
              "statusLeitura": "LENDO"
            }
            """.formatted(genero, tipo);
    }

    private LivroResponse criarResponse() {
        return new LivroResponse(
                livroId,
                "O Hobbit",
                "J.R.R. Tolkien",
                310,
                150,
                genero,
                tipo,
                StatusLeitura.LENDO
        );
    }

    @Test
    void deveCadastrarLivro() throws Exception {

        // Arrange
        when(livroService.cadastrar(any(LivroRequest.class)))
                .thenReturn(criarResponse());

        // Act e Assert
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("O Hobbit"))
                .andExpect(jsonPath("$.autor").value("J.R.R. Tolkien"))
                .andExpect(jsonPath("$.paginas").value(310));

        verify(livroService).cadastrar(any(LivroRequest.class));
    }


    @Test
    void deveListarLivros() throws Exception {

        // Arrange
        when(livroService.listar(
                null, null, null, null, null
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("O Hobbit"))
                .andExpect(jsonPath("$[0].autor").value("J.R.R. Tolkien"));

        verify(livroService).listar(
                null, null, null, null, null
        );
    }





    @Test
    void deveFiltrarPorTitulo() throws Exception {

        // Arrange
        when(livroService.listar(
                "hobbit", null, null, null, null
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("titulo", "hobbit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("O Hobbit"));

        verify(livroService).listar(
                "hobbit", null, null, null, null
        );
    }

    @Test
    void deveFiltrarPorAutor() throws Exception {

        // Arrange
        when(livroService.listar(
                null, "tolkien", null, null, null
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("autor", "tolkien"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].autor").value("J.R.R. Tolkien"));

        verify(livroService).listar(
                null, "tolkien", null, null, null
        );
    }

    @Test
    void deveFiltrarPorGenero() throws Exception {

        // Arrange
        when(livroService.listar(
                null, null, Genero.FANTASIA, null, null
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("genero", "FANTASIA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].genero").value("FANTASIA"));

        verify(livroService).listar(
                null, null, Genero.FANTASIA, null, null
        );
    }

    @Test
    void deveFiltrarPorTipoLeitura() throws Exception {

        // Arrange
        when(livroService.listar(
                null, null, null, TipoLeitura.FISICO, null
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("tipoLeitura", "FISICO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipoLeitura").value("FISICO"));

        verify(livroService).listar(
                null, null, null, TipoLeitura.FISICO, null
        );
    }

    @Test
    void deveFiltrarPorStatusLeitura() throws Exception {

        // Arrange
        when(livroService.listar(
                null, null, null, null, StatusLeitura.LENDO
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("statusLeitura", "LENDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statusLeitura").value("LENDO"));

        verify(livroService).listar(
                null, null, null, null, StatusLeitura.LENDO
        );
    }

    @Test
    void deveCombinarGeneroEStatusLeitura() throws Exception {

        // Arrange
        when(livroService.listar(
                null, null, Genero.FANTASIA,
                null, StatusLeitura.LENDO
        )).thenReturn(List.of(criarResponse()));

        // Act e Assert
        mockMvc.perform(get("/livros")
                        .param("genero", "FANTASIA")
                        .param("statusLeitura", "LENDO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("O Hobbit"));

        verify(livroService).listar(
                null, null, Genero.FANTASIA,
                null, StatusLeitura.LENDO
        );
    }


    @Test
    void deveBuscarLivroPorId() throws Exception {

        // Arrange
        when(livroService.buscarPorId(livroId))
                .thenReturn(criarResponse());

        // Act e Assert
        mockMvc.perform(get("/livros/{id}", livroId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(livroId.toString()))
                .andExpect(jsonPath("$.titulo").value("O Hobbit"))
                .andExpect(jsonPath("$.autor").value("J.R.R. Tolkien"));

        verify(livroService).buscarPorId(livroId);
    }


    @Test
    void deveRejeitarLivroComAutorVazio() throws Exception {

        // Arrange
        String json = """
            {
              "titulo": "O Hobbit",
              "autor": "",
              "paginas": 310,
              "paginaAtual": 100,
              "genero": "FANTASIA",
              "tipoLeitura": "FISICO",
              "statusLeitura": "LENDO"
            }
            """;

        // Act e Assert
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"))
                .andExpect(resultado -> assertThat(resultado.getResolvedException())
                        .isInstanceOfSatisfying(MethodArgumentNotValidException.class,
                                erro -> assertThat(erro.getFieldError("autor")).isNotNull()));

        verify(livroService, never())
                .cadastrar(any(LivroRequest.class));
    }


    @Test
    void deveRejeitarLivroComPaginasInvalidas() throws Exception {

        // Arrange
        String json = """
            {
              "titulo": "O Hobbit",
              "autor": "J.R.R. Tolkien",
              "paginas": 0,
              "paginaAtual": 0,
              "genero": "FANTASIA",
              "tipoLeitura": "FISICO",
              "statusLeitura": "LENDO"
            }
            """;

        // Act e Assert
        mockMvc.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"))
                .andExpect(resultado -> assertThat(resultado.getResolvedException())
                        .isInstanceOfSatisfying(MethodArgumentNotValidException.class,
                                erro -> assertThat(erro.getFieldError("paginas")).isNotNull()));

        verify(livroService, never())
                .cadastrar(any(LivroRequest.class));
    }


    @Test
    void deveAtualizarLivro() throws Exception {

        // Arrange
        when(livroService.atualizar(
                eq(livroId), any(LivroRequest.class)))
                .thenReturn(criarResponse());

        // Act e Assert
        mockMvc.perform(put("/livros/{id}", livroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("O Hobbit"))
                .andExpect(jsonPath("$.autor").value("J.R.R. Tolkien"));

        verify(livroService).atualizar(
                eq(livroId), any(LivroRequest.class));
    }

    @Test
    void deveExcluirLivro() throws Exception {

        // Act e Assert
        mockMvc.perform(delete("/livros/{id}", livroId))
                .andExpect(status().isNoContent());

        verify(livroService).excluir(livroId);
    }

    @Test
    void deveRejeitarPaginaAtualAcimaDoTotalNoCadastro() throws Exception {
        LivroRepository repository = mock(LivroRepository.class);
        MockMvc mvcComServicoReal = criarMockMvc(new LivroController(new LivroService(repository)));

        mvcComServicoReal.perform(post("/livros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson().replace("150", "311")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro")
                        .value("A página atual deve estar entre zero e o total de páginas"));

        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"genero", "tipoLeitura", "statusLeitura"})
    void deveRejeitarFiltroComValorInvalido(String filtro) throws Exception {
        mockMvc.perform(get("/livros").param(filtro, "INVALIDO"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(livroService);
    }

    @Test
    void deveRejeitarUuidInvalidoNasOperacoesPorId() throws Exception {
        mockMvc.perform(get("/livros/{id}", "invalido")).andExpect(status().isBadRequest());
        mockMvc.perform(put("/livros/{id}", "invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson()))
                .andExpect(status().isBadRequest());
        mockMvc.perform(delete("/livros/{id}", "invalido")).andExpect(status().isBadRequest());

        verifyNoInteractions(livroService);
    }

    @Test
    void deveRetornarNaoEncontradoNasOperacoesPorId() throws Exception {
        when(livroService.buscarPorId(livroId))
                .thenThrow(new EntityNotFoundException("Livro não encontrado"));
        when(livroService.atualizar(eq(livroId), any(LivroRequest.class)))
                .thenThrow(new EntityNotFoundException("Livro não encontrado"));
        doThrow(new EntityNotFoundException("Livro não encontrado")).when(livroService).excluir(livroId);

        mockMvc.perform(get("/livros/{id}", livroId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Livro não encontrado"));
        mockMvc.perform(put("/livros/{id}", livroId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(criarJson()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Livro não encontrado"));
        mockMvc.perform(delete("/livros/{id}", livroId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Livro não encontrado"));
    }
}
