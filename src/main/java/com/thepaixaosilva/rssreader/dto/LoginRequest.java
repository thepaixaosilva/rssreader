package com.thepaixaosilva.rssreader.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank(message = "Nome de usuário não pode estar vazio")
    private String username;

    @NotBlank(message = "Senha não pode estar vazia")
    private String password;
}
