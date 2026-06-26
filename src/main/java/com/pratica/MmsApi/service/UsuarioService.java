package com.pratica.MmsApi.service;

import com.pratica.MmsApi.dto.UsuarioDto;
import com.pratica.MmsApi.entities.Usuario;
import com.pratica.MmsApi.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public UsuarioDto insert(UsuarioDto.Create dto) {
        if (usuarioRepository.existsByCpf(dto.getCpf())) {
            throw new IllegalArgumentException("Já existe um usuário com o CPF informado.");
        }
        Usuario usuario = new Usuario();
        usuario.setName(dto.getName());
        usuario.setCpf(dto.getCpf());
        return new UsuarioDto(usuarioRepository.save(usuario));
    }

    public UsuarioDto findById(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com id: " + id));
        return new UsuarioDto(usuario);
    }

    public void deleteFromId(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new EntityNotFoundException("Usuário não encontrado com id: " + id);
        }
        usuarioRepository.deleteById(id);
    }

    public UsuarioDto update(UsuarioDto dto, Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com id: " + id));

        if (dto.getName() != null && !dto.getName().isBlank()) {
            usuario.setName(dto.getName());
        }
        if (dto.getCpf() != null && !dto.getCpf().isBlank()) {

            if (!dto.getCpf().equals(usuario.getCpf()) && usuarioRepository.existsByCpf(dto.getCpf())) {
                throw new IllegalArgumentException("Já existe um usuário com o CPF informado.");
            }
            usuario.setCpf(dto.getCpf());
        }

        return new UsuarioDto(usuarioRepository.save(usuario));
    }
}
