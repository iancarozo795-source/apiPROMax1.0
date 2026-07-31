package com.pratica.MmsApi.controller;

import com.pratica.MmsApi.dto.UsuarioDto;
import com.pratica.MmsApi.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/usuarios")
@Tag(name = "Usuários", description = "Endpoints para gerenciar usuários")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @Operation(summary = "Criar um novo usuário")
    @PostMapping
    public ResponseEntity<UsuarioDto> insert(@Valid @RequestBody UsuarioDto.Create dto) {
        UsuarioDto created = usuarioService.insert(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Buscar usuário por ID")
    @GetMapping(value = "/{id}")
    public ResponseEntity<UsuarioDto> findById(@PathVariable Long id) {
        return ResponseEntity.ok(usuarioService.findById(id));
    }

    @Operation(summary = "Deletar usuário por ID")
    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteFromId(@PathVariable Long id) {
        usuarioService.deleteFromId(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Atualizar usuário por ID (parcial)")
    @PutMapping(value = "/{id}")
    public ResponseEntity<UsuarioDto> updateFromId(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioDto dto) {
        UsuarioDto updated = usuarioService.update(dto, id);
        return ResponseEntity.ok(updated);
    }
}
