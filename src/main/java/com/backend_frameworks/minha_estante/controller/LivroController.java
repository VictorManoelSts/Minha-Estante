
package com.backend_frameworks.minha_estante.controller;

import com.backend_frameworks.minha_estante.dto.request.LivroRequest;
import com.backend_frameworks.minha_estante.dto.response.LivroResponse;
import com.backend_frameworks.minha_estante.service.LivroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.backend_frameworks.minha_estante.enums.Genero;
import com.backend_frameworks.minha_estante.enums.TipoLeitura;
import com.backend_frameworks.minha_estante.enums.StatusLeitura;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/livros")
@RequiredArgsConstructor
@Tag(name = "Livros", description = "Cadastro, consulta, atualização e exclusão de livros da estante")
public class LivroController {

    private static final String LIVRO_NAO_ENCONTRADO = "{\"erro\":\"Livro não encontrado\"}";

    private final LivroService livroService;

    @PostMapping
    @Operation(summary = "Cadastrar um livro",
            description = "A página atual deve estar entre zero e o total de páginas.")
    @ApiResponse(responseCode = "201", description = "Livro cadastrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Corpo da requisição ou dados do livro inválidos",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"),
                    examples = @ExampleObject(value = "{\"erro\":\"Dados inválidos\"}")))
    public ResponseEntity<LivroResponse> cadastrar(
            @Valid @RequestBody LivroRequest request) {

        LivroResponse resposta = livroService.cadastrar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }


    @GetMapping
    @Operation(summary = "Listar livros",
            description = "Os filtros são opcionais e cumulativos. Título e autor aceitam trechos sem distinção de maiúsculas e minúsculas.")
    @ApiResponse(responseCode = "200", description = "Lista de livros que correspondem aos filtros",
            useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Valor inválido para gênero, tipo ou status de leitura",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    public ResponseEntity<List<LivroResponse>> listar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Genero genero,
            @RequestParam(required = false) TipoLeitura tipoLeitura,
            @RequestParam(required = false) StatusLeitura statusLeitura
    ) {
        return ResponseEntity.ok(
                livroService.listar(
                        titulo,
                        autor,
                        genero,
                        tipoLeitura,
                        statusLeitura
                )
        );
    }


    @GetMapping("/{id}")
    @Operation(summary = "Buscar um livro por ID")
    @ApiResponse(responseCode = "200", description = "Livro encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID com formato de UUID inválido",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    @ApiResponse(responseCode = "404", description = "Livro não encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = "object", additionalPropertiesSchema = String.class),
                    examples = @ExampleObject(value = LIVRO_NAO_ENCONTRADO)))
    public ResponseEntity<LivroResponse> buscarPorId(
            @PathVariable UUID id) {

        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um livro",
            description = "A página atual deve estar entre zero e o total de páginas.")
    @ApiResponse(responseCode = "200", description = "Livro atualizado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "ID com formato de UUID inválido, corpo ou dados do livro inválidos",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object"),
                    examples = @ExampleObject(value = "{\"erro\":\"Dados inválidos\"}")))
    @ApiResponse(responseCode = "404", description = "Livro não encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = "object", additionalPropertiesSchema = String.class),
                    examples = @ExampleObject(value = LIVRO_NAO_ENCONTRADO)))
    public ResponseEntity<LivroResponse> atualizar(
            @PathVariable UUID id,
            @Valid @RequestBody LivroRequest request) {

        return ResponseEntity.ok(livroService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir um livro")
    @ApiResponse(responseCode = "204", description = "Livro excluído", content = @Content)
    @ApiResponse(responseCode = "400", description = "ID com formato de UUID inválido",
            content = @Content(mediaType = "application/json", schema = @Schema(type = "object")))
    @ApiResponse(responseCode = "404", description = "Livro não encontrado",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(type = "object", additionalPropertiesSchema = String.class),
                    examples = @ExampleObject(value = LIVRO_NAO_ENCONTRADO)))
    public ResponseEntity<Void> excluir(@PathVariable UUID id) {
        livroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
