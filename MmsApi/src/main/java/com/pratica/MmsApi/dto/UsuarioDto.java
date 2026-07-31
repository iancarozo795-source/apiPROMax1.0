package com.pratica.MmsApi.dto;

import com.pratica.MmsApi.entities.Usuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.beans.BeanUtils;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UsuarioDto {

    static final int NAME_MIN = 2;
    static final int NAME_MAX = 200;
    static final String NAME_SIZE_MSG = "O nome deve ter entre 2 e 200 caracteres";

    static final int CPF_MIN = 11;
    static final int CPF_MAX = 14;
    static final String CPF_SIZE_MSG = "CPF inválido (deve ter entre 11 e 14 caracteres)";
    static final String CPF_REGEX = "\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}";
    static final String CPF_FORMAT_MSG = "CPF deve conter 11 dígitos numéricos, com ou sem máscara (ex: 12345678900 ou 123.456.789-00)";

    private Long id;

    @Size(min = NAME_MIN, max = NAME_MAX, message = NAME_SIZE_MSG)
    private String name;

    @Size(min = CPF_MIN, max = CPF_MAX, message = CPF_SIZE_MSG)
    @Pattern(regexp = CPF_REGEX, message = CPF_FORMAT_MSG)
    private String cpf;

    public UsuarioDto(Usuario usuario) {
        BeanUtils.copyProperties(usuario, this);
    }


    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    @Setter
    public static class Create {

        @NotNull(message = "O nome é obrigatório")
        @NotBlank(message = "O nome não pode estar vazio")
        @Size(min = NAME_MIN, max = NAME_MAX, message = NAME_SIZE_MSG)
        private String name;

        @NotNull(message = "O CPF é obrigatório")
        @NotBlank(message = "O CPF não pode estar vazio")
        @Size(min = CPF_MIN, max = CPF_MAX, message = CPF_SIZE_MSG)
        @Pattern(regexp = CPF_REGEX, message = CPF_FORMAT_MSG)
        private String cpf;
    }
}
