package com.thepaixaosilva.rssreader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;
import com.thepaixaosilva.rssreader.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("RSS Feed Management Integration Tests")
class RssFeedManagementIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RssFeedRepository rssFeedRepository;

    private String authToken;
    private Long userId;

    @BeforeEach
    void setUp() throws Exception {
        rssFeedRepository.deleteAll();
        userRepository.deleteAll();

        // Criar e autenticar usuário
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("senha123")
                .build();

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse authResponse = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                AuthResponse.class);

        authToken = authResponse.getToken();
        User user = userRepository.findByUsername("testuser").orElseThrow();
        userId = user.getId();
    }

    @Test
    @DisplayName("Deve completar fluxo CRUD completo de feed RSS")
    void shouldCompleteFullCrudFlowForRssFeed() throws Exception {
        // 1. Criar feed
        CreateFeedRequest createRequest = CreateFeedRequest.builder()
                .url("https://techcrunch.com/feed/")
                .title("TechCrunch")
                .description("Latest tech news")
                .build();

        MvcResult createResult = mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("TechCrunch"))
                .andExpect(jsonPath("$.url").value("https://techcrunch.com/feed/"))
                .andReturn();

        RssFeedResponse createdFeed = objectMapper.readValue(
                createResult.getResponse().getContentAsString(),
                RssFeedResponse.class);
        Long feedId = createdFeed.getId();

        // 2. Listar feeds
        mockMvc.perform(get("/api/feeds")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("TechCrunch"));

        // 3. Buscar feed específico
        mockMvc.perform(get("/api/feeds/" + feedId)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(feedId))
                .andExpect(jsonPath("$.title").value("TechCrunch"));

        // 4. Atualizar feed
        UpdateFeedRequest updateRequest = UpdateFeedRequest.builder()
                .title("Updated Title")
                .description("Updated description")
                .build();

        mockMvc.perform(put("/api/feeds/" + feedId)
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"));

        // 5. Deletar feed
        mockMvc.perform(delete("/api/feeds/" + feedId)
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNoContent());

        // 6. Verificar que foi deletado
        mockMvc.perform(get("/api/feeds")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("Não deve permitir criar feed duplicado para mesmo usuário")
    void shouldNotAllowDuplicateFeedForSameUser() throws Exception {
        // arrange
        CreateFeedRequest feedRequest = CreateFeedRequest.builder()
                .url("https://techcrunch.com/feed/")
                .title("TechCrunch")
                .build();

        // act: Criar primeiro feed
        mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feedRequest)))
                .andExpect(status().isCreated());

        // act: Tentar criar feed duplicado
        mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feedRequest)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Deve permitir URLs de feed diferentes para mesmo usuário")
    void shouldAllowDifferentFeedUrlsForSameUser() throws Exception {
        // arrange
        CreateFeedRequest feed1 = CreateFeedRequest.builder()
                .url("https://techcrunch.com/feed/")
                .title("TechCrunch")
                .build();

        CreateFeedRequest feed2 = CreateFeedRequest.builder()
                .url("https://wired.com/feed/")
                .title("Wired")
                .build();

        // act
        mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feed1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feed2)))
                .andExpect(status().isCreated());

        // assert
        mockMvc.perform(get("/api/feeds")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Não deve permitir acesso a feed de outro usuário")
    void shouldNotAllowAccessToOtherUserFeed() throws Exception {
        // arrange: Criar outro usuário
        RegisterRequest user2Request = RegisterRequest.builder()
                .username("otheruser")
                .email("other@example.com")
                .password("senha123")
                .build();

        MvcResult user2Result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user2Request)))
                .andExpect(status().isCreated())
                .andReturn();

        AuthResponse user2Auth = objectMapper.readValue(
                user2Result.getResponse().getContentAsString(),
                AuthResponse.class);
        String user2Token = user2Auth.getToken();

        // Criar feed para primeiro usuário
        CreateFeedRequest feedRequest = CreateFeedRequest.builder()
                .url("https://techcrunch.com/feed/")
                .title("TechCrunch")
                .build();

        MvcResult feedResult = mockMvc.perform(post("/api/feeds")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(feedRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        RssFeedResponse feed = objectMapper.readValue(
                feedResult.getResponse().getContentAsString(),
                RssFeedResponse.class);

        // act: Tentar atualizar feed de outro usuário
        UpdateFeedRequest updateRequest = UpdateFeedRequest.builder()
                .title("Hacked")
                .build();

        mockMvc.perform(put("/api/feeds/" + feed.getId())
                        .header("Authorization", "Bearer " + user2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Deve requerer autenticação para todas as operações de feed")
    void shouldRequireAuthenticationForAllFeedOperations() throws Exception {
        // Create
        mockMvc.perform(post("/api/feeds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // List
        mockMvc.perform(get("/api/feeds"))
                .andExpect(status().isUnauthorized());

        // Get
        mockMvc.perform(get("/api/feeds/1"))
                .andExpect(status().isUnauthorized());

        // Update
        mockMvc.perform(put("/api/feeds/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        // Delete
        mockMvc.perform(delete("/api/feeds/1"))
                .andExpect(status().isUnauthorized());
    }
}
