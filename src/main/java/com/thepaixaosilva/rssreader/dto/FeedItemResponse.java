package com.thepaixaosilva.rssreader.dto;

import java.time.LocalDateTime;

import com.thepaixaosilva.rssreader.models.FeedItem;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedItemResponse {
    private Long id;
    private String title;
    private String link;
    private String description;
    private String author;
    private LocalDateTime publishedAt;
    private boolean read;
    private boolean favorite;

    public static FeedItemResponse fromEntity(FeedItem item) {
        FeedItemResponse response = new FeedItemResponse();

        // Ajuste os campos conforme os atributos reais do seu DTO/entidade:
        response.setId(item.getId());
        response.setTitle(item.getTitle());
        response.setLink(item.getLink());
        response.setDescription(item.getDescription());
        response.setPublishedAt(item.getPublishedAt());
        response.setRead(item.isRead());
        response.setFavorite(item.isFavorite());

        return response;
    };
}
