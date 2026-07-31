package com.pratica.MmsApi.controller;

import com.pratica.MmsApi.dto.EnderecoRequestDTO;
import com.pratica.MmsApi.dto.EnderecoResponseDTO;
import com.pratica.MmsApi.service.EnderecoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Endereços", description = "Endpoints para gerenciar endereços de usuários")
public class EnderecoController {

    @Autowired
    private EnderecoService enderecoService;

    @Operation(summary = "Criar endereço para um usuário")
    @PostMapping(value = "/usuarios/{id}/enderecos")
    public ResponseEntity<EnderecoResponseDTO> insert(
            @PathVariable Long id,
            @Valid @RequestBody EnderecoRequestDTO dto) {
        EnderecoResponseDTO created = enderecoService.insert(id, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Listar endereços de um usuário")
    @GetMapping(value = "/usuarios/{id}/enderecos")
    public ResponseEntity<List<EnderecoResponseDTO>> findByUsuarioId(@PathVariable Long id) {
        return ResponseEntity.ok(enderecoService.findByUsuarioId(id));
    }

    @Operation(summary = "Buscar endereço por ID")
    @GetMapping(value = "/enderecos/{id}")
    public ResponseEntity<EnderecoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(enderecoService.findById(id));
    }

    @Operation(summary = "Atualizar endereço por ID")
    @PutMapping(value = "/enderecos/{id}")
    public ResponseEntity<EnderecoResponseDTO> update(
            @PathVariable Long id,
            @RequestBody EnderecoRequestDTO dto) {
        return ResponseEntity.ok(enderecoService.update(id, dto));
    }

    @Operation(summary = "Excluir endereço por ID")
    @DeleteMapping(value = "/enderecos/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        enderecoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
