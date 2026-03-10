package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.services.RssFeedService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RssFeedController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("RssFeedController Tests")
class RssFeedControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private RssFeedService rssFeedService;

        private RssFeedResponse feedResponse;
        private CreateFeedRequest createRequest;
        private UpdateFeedRequest updateRequest;

        @BeforeEach
        void setUp() {
                feedResponse = RssFeedResponse.builder()
                                .id(1L)
                                .title("TechCrunch")
                                .url("https://techcrunch.com/feed/")
                                .description("Latest technology news")
                                .active(true)
                                .createdAt(LocalDateTime.now())
                                .updatedAt(LocalDateTime.now())
                                .build();

                createRequest = CreateFeedRequest.builder()
                                .url("https://techcrunch.com/feed/")
                                .title("TechCrunch")
                                .description("Latest technology news")
                                .build();

                updateRequest = UpdateFeedRequest.builder()
                                .title("Updated Title")
                                .description("Updated description")
                                .active(false)
                                .build();
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("POST /api/feeds - Deve criar novo feed com sucesso")
        void shouldCreateNewFeed() throws Exception {
                // arrange
                when(rssFeedService.createFeed(anyLong(), any(CreateFeedRequest.class)))
                                .thenReturn(feedResponse);

                // act & assert
                mockMvc.perform(post("/api/feeds")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest))
                                .requestAttr("userId", 1L))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.title").value("TechCrunch"))
                                .andExpect(jsonPath("$.url").value("https://techcrunch.com/feed/"));
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("POST /api/feeds - Deve retornar 400 quando URL é inválida")
        void shouldReturn400WhenUrlIsInvalid() throws Exception {
                // arrange
                CreateFeedRequest invalidRequest = CreateFeedRequest.builder()
                                .url("url-invalida")
                                .title("Feed")
                                .build();

                // act & assert
                mockMvc.perform(post("/api/feeds")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidRequest)))
                                .andExpect(status().isBadRequest());
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("POST /api/feeds - Deve retornar 409 quando feed já existe")
        void shouldReturn409WhenFeedAlreadyExists() throws Exception {
                // arrange
                when(rssFeedService.createFeed(anyLong(), any(CreateFeedRequest.class)))
                                .thenThrow(new IllegalArgumentException("Você já possui este feed"));

                // act & assert
                mockMvc.perform(post("/api/feeds")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest))
                                .requestAttr("userId", 1L))
                                .andExpect(status().isConflict());
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("GET /api/feeds - Deve listar todos os feeds do usuário")
        void shouldListAllUserFeeds() throws Exception {
                // arrange
                RssFeedResponse feed2 = RssFeedResponse.builder()
                                .id(2L)
                                .title("Wired")
                                .url("https://wired.com/feed/")
                                .active(true)
                                .build();

                when(rssFeedService.getUserFeeds(anyLong()))
                                .thenReturn(Arrays.asList(feedResponse, feed2));

                // act & assert
                mockMvc.perform(get("/api/feeds")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(2))
                                .andExpect(jsonPath("$[0].title").value("TechCrunch"))
                                .andExpect(jsonPath("$[1].title").value("Wired"));
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("GET /api/feeds/{id} - Deve buscar feed por ID")
        void shouldGetFeedById() throws Exception {
                // arrange
                when(rssFeedService.getFeedById(anyLong(), anyLong()))
                                .thenReturn(feedResponse);

                // act & assert
                mockMvc.perform(get("/api/feeds/1")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.title").value("TechCrunch"));
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("GET /api/feeds/{id} - Deve retornar 404 quando feed não existe")
        void shouldReturn404WhenFeedNotFound() throws Exception {
                // arrange
                when(rssFeedService.getFeedById(anyLong(), anyLong()))
                                .thenThrow(new RuntimeException("Feed não encontrado"));

                // act & assert
                mockMvc.perform(get("/api/feeds/999")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("PUT /api/feeds/{id} - Deve atualizar feed")
        void shouldUpdateFeed() throws Exception {
                // arrange
                RssFeedResponse updatedResponse = RssFeedResponse.builder()
                                .id(1L)
                                .title("Updated Title")
                                .url("https://techcrunch.com/feed/")
                                .description("Updated description")
                                .active(false)
                                .build();

                when(rssFeedService.updateFeed(anyLong(), anyLong(), any(UpdateFeedRequest.class)))
                                .thenReturn(updatedResponse);

                // act & assert
                mockMvc.perform(put("/api/feeds/1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updateRequest))
                                .requestAttr("userId", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.title").value("Updated Title"))
                                .andExpect(jsonPath("$.active").value(false));
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("DELETE /api/feeds/{id} - Deve deletar feed")
        void shouldDeleteFeed() throws Exception {
                // arrange
                doNothing().when(rssFeedService).deleteFeed(anyLong(), anyLong());

                // act & assert
                mockMvc.perform(delete("/api/feeds/1")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isNoContent());
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("POST /api/feeds/{id}/refresh - Deve buscar novos itens do feed")
        void shouldRefreshFeed() throws Exception {
                // arrange
                doNothing().when(rssFeedService).refreshFeed(anyLong(), anyLong());

                // act & assert
                mockMvc.perform(post("/api/feeds/1/refresh")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isOk());
        }

        @Test
        @DisplayName("POST /api/feeds - Deve retornar 401 quando não autenticado")
        void shouldReturn401WhenNotAuthenticated() throws Exception {
                // act & assert
                mockMvc.perform(post("/api/feeds")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(createRequest)))
                                .andExpect(status().isUnauthorized());
        }

        @Test
        @WithMockUser(username = "joaosilva")
        @DisplayName("GET /api/feeds/active - Deve listar apenas feeds ativos")
        void shouldListOnlyActiveFeeds() throws Exception {
                // arrange
                when(rssFeedService.getActiveUserFeeds(anyLong()))
                                .thenReturn(Arrays.asList(feedResponse));

                // act & assert
                mockMvc.perform(get("/api/feeds/active")
                                .requestAttr("userId", 1L))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].active").value(true));
        }
}
