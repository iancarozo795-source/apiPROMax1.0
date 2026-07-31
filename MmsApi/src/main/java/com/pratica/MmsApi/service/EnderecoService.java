package com.pratica.MmsApi.service;

import com.pratica.MmsApi.dto.EnderecoRequestDTO;
import com.pratica.MmsApi.dto.EnderecoResponseDTO;
import com.pratica.MmsApi.entities.Endereco;
import com.pratica.MmsApi.entities.Usuario;
import com.pratica.MmsApi.repository.EnderecoRepository;
import com.pratica.MmsApi.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnderecoService {

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public EnderecoResponseDTO insert(Long usuarioId, EnderecoRequestDTO dto) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com id: " + usuarioId));

        Endereco endereco = new Endereco();
        endereco.setLogradouro(dto.getLogradouro());
        endereco.setNumero(dto.getNumero());
        endereco.setComplemento(dto.getComplemento());
        endereco.setBairro(dto.getBairro());
        endereco.setCidade(dto.getCidade());
        endereco.setEstado(dto.getEstado());
        endereco.setCep(dto.getCep());
        endereco.setUsuario(usuario);

        return new EnderecoResponseDTO(enderecoRepository.save(endereco));
    }

    public List<EnderecoResponseDTO> findByUsuarioId(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new EntityNotFoundException("Usuário não encontrado com id: " + usuarioId);
        }
        return enderecoRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(EnderecoResponseDTO::new)
                .toList();
    }

    public EnderecoResponseDTO findById(Long id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado com id: " + id));
        return new EnderecoResponseDTO(endereco);
    }

    public EnderecoResponseDTO update(Long id, EnderecoRequestDTO dto) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Endereço não encontrado com id: " + id));

        // Atualização parcial: só sobrescreve o que veio preenchido no body,
        // evitando gravar null em colunas NOT NULL (logradouro, cidade, estado, cep).
        if (dto.getLogradouro() != null && !dto.getLogradouro().isBlank()) {
            endereco.setLogradouro(dto.getLogradouro());
        }
        if (dto.getNumero() != null) {
            endereco.setNumero(dto.getNumero());
        }
        if (dto.getComplemento() != null) {
            endereco.setComplemento(dto.getComplemento());
        }
        if (dto.getBairro() != null) {
            endereco.setBairro(dto.getBairro());
        }
        if (dto.getCidade() != null && !dto.getCidade().isBlank()) {
            endereco.setCidade(dto.getCidade());
        }
        if (dto.getEstado() != null && !dto.getEstado().isBlank()) {
            endereco.setEstado(dto.getEstado());
        }
        if (dto.getCep() != null && !dto.getCep().isBlank()) {
            endereco.setCep(dto.getCep());
        }

        return new EnderecoResponseDTO(enderecoRepository.save(endereco));
    }

    public void delete(Long id) {
        if (!enderecoRepository.existsById(id)) {
            throw new EntityNotFoundException("Endereço não encontrado com id: " + id);
        }
        enderecoRepository.deleteById(id);
    }
}
