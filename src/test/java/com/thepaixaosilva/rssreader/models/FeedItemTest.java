package com.thepaixaosilva.rssreader.models;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FeedItem Model Tests")
class FeedItemTest {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    @Test
    @DisplayName("Deve criar um item de feed válido")
    void shouldCreateValidFeedItem() {
        RssFeed feed = RssFeed.builder()
                .url("https://example.com/feed.xml")
                .title("Example Feed")
                .build();

        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .feed(feed)
                .build();

        assertThat(item).isNotNull();
        assertThat(item.getTitle()).isEqualTo("Test Article");
        assertThat(item.getLink()).isEqualTo("https://example.com/article1");
        assertThat(item.getFeed()).isEqualTo(feed);
    }

    @Test
    @DisplayName("Deve falhar validação quando título é nulo")
    void shouldFailValidationWhenTitleIsNull() {
        FeedItem item = FeedItem.builder()
                .title(null)
                .link("https://example.com/article1")
                .build();

        var violations = validator.validate(item);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Deve falhar validação quando título é vazio")
    void shouldFailValidationWhenTitleIsEmpty() {
        FeedItem item = FeedItem.builder()
                .title("")
                .link("https://example.com/article1")
                .build();

        var violations = validator.validate(item);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Deve falhar validação quando link é nulo")
    void shouldFailValidationWhenLinkIsNull() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link(null)
                .build();

        var violations = validator.validate(item);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Deve falhar validação quando link é vazio")
    void shouldFailValidationWhenLinkIsEmpty() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("")
                .build();

        var violations = validator.validate(item);
        assertThat(violations).isNotEmpty();
    }

    @Test
    @DisplayName("Deve ter descrição opcional")
    void shouldHaveOptionalDescription() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .description("This is a test article description")
                .build();

        assertThat(item.getDescription()).isEqualTo("This is a test article description");
    }

    @Test
    @DisplayName("Deve ter autor opcional")
    void shouldHaveOptionalAuthor() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .author("John Doe")
                .build();

        assertThat(item.getAuthor()).isEqualTo("John Doe");
    }

    @Test
    @DisplayName("Deve permitir definir data de publicação")
    void shouldAllowSettingPublicationDate() {
        LocalDateTime pubDate = LocalDateTime.now();
        
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .publishedAt(pubDate)
                .build();

        assertThat(item.getPublishedAt()).isEqualTo(pubDate);
    }

    @Test
    @DisplayName("Deve não estar lido por padrão")
    void shouldBeUnreadByDefault() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .build();

        assertThat(item.isRead()).isFalse();
    }

    @Test
    @DisplayName("Deve permitir marcar como lido")
    void shouldAllowMarkingAsRead() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .read(true)
                .build();

        assertThat(item.isRead()).isTrue();
    }

    @Test
    @DisplayName("Deve definir timestamps de criação")
    void shouldSetCreatedAtTimestamp() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .build();

        item.prePersist();
        
        assertThat(item.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve permitir definir GUID único")
    void shouldAllowSettingUniqueGuid() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .guid("unique-guid-123")
                .build();

        assertThat(item.getGuid()).isEqualTo("unique-guid-123");
    }

    @Test
    @DisplayName("Deve permitir marcar como favorito")
    void shouldAllowMarkingAsFavorite() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .favorite(true)
                .build();

        assertThat(item.isFavorite()).isTrue();
    }

    @Test
    @DisplayName("Deve não ser favorito por padrão")
    void shouldNotBeFavoriteByDefault() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .build();

        assertThat(item.isFavorite()).isFalse();
    }

    @Test
    @DisplayName("Deve permitir alternar status de leitura")
    void shouldAllowTogglingReadStatus() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .build();

        item.markAsRead();
        assertThat(item.isRead()).isTrue();
        
        item.markAsUnread();
        assertThat(item.isRead()).isFalse();
    }

    @Test
    @DisplayName("Deve permitir alternar status de favorito")
    void shouldAllowTogglingFavoriteStatus() {
        FeedItem item = FeedItem.builder()
                .title("Test Article")
                .link("https://example.com/article1")
                .build();

        item.toggleFavorite();
        assertThat(item.isFavorite()).isTrue();
        
        item.toggleFavorite();
        assertThat(item.isFavorite()).isFalse();
    }
}
