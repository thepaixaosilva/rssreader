package com.thepaixaosilva.rssreader.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateFeedRequest {
    @NotBlank(message = "URL do feed não pode estar vazia")
    @Pattern(regexp = "((http|https)://)(www.)?[a-zA-Z0-9@:%._\\+~#?&//=]{2,256}\\.[a-z]{2,6}\\b([-a-zA-Z0-9@:%._\\+~#?&//=]*)",
             message = "URL de feed inválida")
    private String url;

    @NotBlank(message = "Título do feed não pode estar vazio")
    private String title;

    private String description;
}
