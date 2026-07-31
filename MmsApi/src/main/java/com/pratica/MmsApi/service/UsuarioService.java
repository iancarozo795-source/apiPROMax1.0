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

    // Remove pontuação (pontos e traço) do CPF, garantindo que "123.456.789-00"
    // e "12345678900" sejam sempre tratados como o mesmo valor.
    private String normalizeCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }

    public UsuarioDto insert(UsuarioDto.Create dto) {
        String cpf = normalizeCpf(dto.getCpf());
        if (usuarioRepository.existsByCpf(cpf)) {
            throw new IllegalArgumentException("Já existe um usuário com o CPF informado.");
        }
        Usuario usuario = new Usuario();
        usuario.setName(dto.getName());
        usuario.setCpf(cpf);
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
            String cpf = normalizeCpf(dto.getCpf());

            if (!cpf.equals(usuario.getCpf()) && usuarioRepository.existsByCpf(cpf)) {
                throw new IllegalArgumentException("Já existe um usuário com o CPF informado.");
            }
            usuario.setCpf(cpf);
        }

        return new UsuarioDto(usuarioRepository.save(usuario));
    }
}
