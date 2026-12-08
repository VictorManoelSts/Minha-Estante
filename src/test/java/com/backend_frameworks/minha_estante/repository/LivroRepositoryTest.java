
package com.backend_frameworks.minha_estante.repository;

import com.backend_frameworks.minha_estante.TestDatabaseInitializer;
import com.backend_frameworks.minha_estante.enums.Genero;
import com.backend_frameworks.minha_estante.enums.StatusLeitura;
import com.backend_frameworks.minha_estante.enums.TipoLeitura;
import com.backend_frameworks.minha_estante.model.Livro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ContextConfiguration;

import java.util.List;
import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@ContextConfiguration(initializers = TestDatabaseInitializer.class)
class LivroRepositoryTest {

    @Autowired
    private LivroRepository livroRepository;

    private Livro correspondente;
    private Livro comOutroTitulo;
    private Livro comOutroAutor;
    private Livro comOutroGenero;
    private Livro comOutroTipo;
    private Livro comOutroStatus;

    @BeforeEach
    void prepararDados() {
        // Cada livro de controle diverge em apenas um dos cinco filtros.
        correspondente = criarLivro("O Hobbit", "J.R.R. Tolkien",
                Genero.FANTASIA, TipoLeitura.FISICO, StatusLeitura.LENDO);
        comOutroTitulo = criarLivro("A Sociedade do Anel", "J.R.R. Tolkien",
                Genero.FANTASIA, TipoLeitura.FISICO, StatusLeitura.LENDO);
        comOutroAutor = criarLivro("O Hobbit", "Outro Autor",
                Genero.FANTASIA, TipoLeitura.FISICO, StatusLeitura.LENDO);
        comOutroGenero = criarLivro("O Hobbit", "J.R.R. Tolkien",
                Genero.AVENTURA, TipoLeitura.FISICO, StatusLeitura.LENDO);
        comOutroTipo = criarLivro("O Hobbit", "J.R.R. Tolkien",
                Genero.FANTASIA, TipoLeitura.EBOOK, StatusLeitura.LENDO);
        comOutroStatus = criarLivro("O Hobbit", "J.R.R. Tolkien",
                Genero.FANTASIA, TipoLeitura.FISICO, StatusLeitura.LIDO);
        livroRepository.saveAllAndFlush(List.of(correspondente, comOutroTitulo, comOutroAutor,
                comOutroGenero, comOutroTipo, comOutroStatus));
    }

    private Livro criarLivro(
            String titulo,
            String autor,
            Genero genero,
            TipoLeitura tipo,
            StatusLeitura status
    ) {
        Livro livro = new Livro();
        livro.setTitulo(titulo);
        livro.setAutor(autor);
        livro.setPaginas(300);
        livro.setPaginaAtual(100);
        livro.setGenero(genero);
        livro.setTipoLeitura(tipo);
        livro.setStatusLeitura(status);

        return livro;
    }

    @Test
    void deveListarTodosOsLivros() {

        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, null, null, null, null
        );

        verificarLivros(resultado, correspondente, comOutroTitulo, comOutroAutor,
                comOutroGenero, comOutroTipo, comOutroStatus);
    }

    @Test
    void deveFiltrarPorTitulo() {

        // Arrange
        String titulo = "hobbit";

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                titulo, null, null, null, null
        );

        // Assert
        verificarLivros(resultado, correspondente, comOutroAutor, comOutroGenero, comOutroTipo, comOutroStatus);
    }

    @Test
    void deveFiltrarPorAutor() {

        // Arrange
        String autor = "tolkien";

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, autor, null, null, null
        );

        // Assert
        verificarLivros(resultado, correspondente, comOutroTitulo, comOutroGenero, comOutroTipo, comOutroStatus);
    }

    @Test
    void deveFiltrarPorGenero() {

        // Arrange
        Genero genero = Genero.FANTASIA;

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, null, genero, null, null
        );

        // Assert
        verificarLivros(resultado, correspondente, comOutroTitulo, comOutroAutor, comOutroTipo, comOutroStatus);
    }

    @Test
    void deveFiltrarPorTipoLeitura() {

        // Arrange
        TipoLeitura tipo = TipoLeitura.FISICO;

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, null, null, tipo, null
        );

        // Assert
        verificarLivros(resultado, correspondente, comOutroTitulo, comOutroAutor, comOutroGenero, comOutroStatus);
    }

    @Test
    void deveFiltrarPorStatusLeitura() {

        // Arrange
        StatusLeitura status = StatusLeitura.LIDO;

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, null, null, null, status
        );

        // Assert
        verificarLivros(resultado, comOutroStatus);
    }

    @Test
    void deveCombinarAutorEStatus() {

        // Arrange
        String autor = "tolkien";
        StatusLeitura status = StatusLeitura.LENDO;

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                null, autor, null, null, status
        );

        // Assert
        verificarLivros(resultado, correspondente, comOutroTitulo, comOutroGenero, comOutroTipo);
    }

    @Test
    void deveCombinarOsCincoFiltros() {
        List<Livro> resultado = livroRepository.buscarComFiltros(
                "hobbit", "tolkien", Genero.FANTASIA, TipoLeitura.FISICO, StatusLeitura.LENDO
        );

        verificarLivros(resultado, correspondente);
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoEncontrar() {

        // Arrange
        String titulo = "Livro inexistente 123";

        // Act
        List<Livro> resultado = livroRepository.buscarComFiltros(
                titulo, null, null, null, null
        );

        // Assert
        assertThat(resultado).isEmpty();
    }

    private void verificarLivros(List<Livro> resultado, Livro... esperados) {
        assertThat(resultado).extracting(Livro::getId)
                .containsExactlyInAnyOrderElementsOf(Arrays.stream(esperados).map(Livro::getId).toList());
    }
}
