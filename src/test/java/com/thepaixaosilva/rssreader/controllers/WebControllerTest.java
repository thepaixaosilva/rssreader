package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.AuthResponse;
import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UserResponse;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.services.AuthService;
import com.thepaixaosilva.rssreader.services.FeedItemService;
import com.thepaixaosilva.rssreader.services.RssFeedService;
import com.thepaixaosilva.rssreader.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("WebController Tests")
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private RssFeedService rssFeedService;

    @MockitoBean
    private FeedItemService feedItemService;

    @MockitoBean
    private UserService userService;

    private MockHttpSession session;
    private User mockUser;
    private AuthResponse authResponse;
    private RssFeedResponse feedResponse;
    private FeedItemResponse itemResponse;
    private UserResponse userResponse;

    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        session.setAttribute("userId", 1L);
        session.setAttribute("username", "joaosilva");

        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setUsername("joaosilva");
        mockUser.setEmail("joao@example.com");

        authResponse = AuthResponse.builder()
                .token("mock-token")
                .username("joaosilva")
                .email("joao@example.com")
                .build();

        feedResponse = RssFeedResponse.builder()
                .id(1L)
                .title("Tech News")
                .url("https://techcrunch.com/feed")
                .description("Latest tech news")
                .active(true)
                .build();

        itemResponse = FeedItemResponse.builder()
                .id(1L)
                .title("New AI Breakthrough")
                .link("https://example.com/article")
                .description("Amazing AI news")
                .author("John Doe")
                .read(false)
                .favorite(false)
                .build();

        userResponse = UserResponse.builder()
                .id(1L)
                .username("joaosilva")
                .email("joao@example.com")
                .build();
    }

    // ── Login Tests ────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/login - Deve exibir página de login quando não autenticado")
    void shouldDisplayLoginPageWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/web/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @DisplayName("GET /web/login - Deve redirecionar para feeds quando já autenticado")
    void shouldRedirectToFeedsWhenAlreadyAuthenticated() throws Exception {
        mockMvc.perform(get("/web/login").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"));
    }

    @Test
    @DisplayName("POST /web/login - Deve fazer login com sucesso")
    void shouldLoginSuccessfully() throws Exception {
        // arrange
        when(authService.login(any())).thenReturn(authResponse);
        when(userService.findByUsername("joaosilva")).thenReturn(mockUser);

        // act & assert
        mockMvc.perform(post("/web/login")
                .param("username", "joaosilva")
                .param("password", "senha123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"));

        verify(authService).login(any());
        verify(userService).findByUsername("joaosilva");
    }

    @Test
    @DisplayName("POST /web/login - Deve redirecionar com erro em caso de falha")
    void shouldRedirectWithErrorOnFailedLogin() throws Exception {
        // arrange
        when(authService.login(any())).thenThrow(new RuntimeException("Invalid credentials"));

        // act & assert
        mockMvc.perform(post("/web/login")
                .param("username", "wronguser")
                .param("password", "wrongpass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/login"))
                .andExpect(flash().attributeExists("error"));
    }

    // ── Register Tests ────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/register - Deve exibir página de registro quando não autenticado")
    void shouldDisplayRegisterPageWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/web/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    @DisplayName("GET /web/register - Deve redirecionar para feeds quando já autenticado")
    void shouldRedirectToFeedsFromRegisterWhenAuthenticated() throws Exception {
        mockMvc.perform(get("/web/register").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"));
    }

    @Test
    @DisplayName("POST /web/register - Deve registrar novo usuário com sucesso")
    void shouldRegisterNewUserSuccessfully() throws Exception {
        // arrange
        when(authService.register(any())).thenReturn(authResponse);
        when(userService.findByUsername("joaosilva")).thenReturn(mockUser);

        // act & assert
        mockMvc.perform(post("/web/register")
                .param("username", "joaosilva")
                .param("email", "joao@example.com")
                .param("password", "senha123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"));

        verify(authService).register(any());
        verify(userService).findByUsername("joaosilva");
    }

    @Test
    @DisplayName("POST /web/register - Deve redirecionar com erro em caso de falha")
    void shouldRedirectWithErrorOnFailedRegister() throws Exception {
        // arrange
        when(authService.register(any())).thenThrow(new RuntimeException("User already exists"));

        // act & assert
        mockMvc.perform(post("/web/register")
                .param("username", "joaosilva")
                .param("email", "joao@example.com")
                .param("password", "senha123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/register"))
                .andExpect(flash().attributeExists("error"));
    }

    @Test
    @DisplayName("GET /web/logout - Deve fazer logout e invalidar sessão")
    void shouldLogoutAndInvalidateSession() throws Exception {
        mockMvc.perform(get("/web/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/login"));
    }

    // ── Feeds Tests ────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/feeds - Deve retornar página de feeds com sucesso")
    void shouldReturnOkWhenAccessingFeeds() throws Exception {
        // Mock para retornar feeds do usuário
        when(rssFeedService.getUserFeeds(1L)).thenReturn(Arrays.asList(feedResponse));

        // Realiza requisição GET com sessão autenticada
        // Nota: csrf() é desabilitada via @AutoConfigureMockMvc(addFilters=false)
        mockMvc.perform(get("/web/feeds")
                .session(session)
                .with(csrf()))
                .andExpect(status().isOk());

        verify(rssFeedService).getUserFeeds(1L);
    }

    @Test
    @DisplayName("GET /web/feeds - Deve redirecionar para login quando não autenticado")
    void shouldRedirectToLoginFromFeedsWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/web/feeds"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/login"));
    }

    @Test
    @DisplayName("POST /web/feeds - Deve criar novo feed com sucesso")
    void shouldCreateNewFeedSuccessfully() throws Exception {
        // arrange
        when(rssFeedService.createFeed(anyLong(), any())).thenReturn(feedResponse);

        // act & assert
        mockMvc.perform(post("/web/feeds")
                .session(session)
                .param("url", "https://example.com/feed")
                .param("title", "Example Feed")
                .param("description", "An example feed"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"))
                .andExpect(flash().attributeExists("success"));

        verify(rssFeedService).createFeed(eq(1L), any());
    }

    @Test
    @DisplayName("POST /web/feeds - Deve redirecionar com erro quando falha ao criar feed")
    void shouldRedirectWithErrorWhenFailToCreateFeed() throws Exception {
        // arrange
        doThrow(new RuntimeException("Invalid URL")).when(rssFeedService).createFeed(anyLong(), any());

        // act & assert
        mockMvc.perform(post("/web/feeds")
                .session(session)
                .param("url", "invalid-url")
                .param("title", "Invalid Feed"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"))
                .andExpect(flash().attributeExists("error"));

        verify(rssFeedService).createFeed(eq(1L), any());
    }

    @Test
    @DisplayName("POST /web/feeds/{id}/delete - Deve deletar feed com sucesso")
    void shouldDeleteFeedSuccessfully() throws Exception {
        // arrange
        doNothing().when(rssFeedService).deleteFeed(1L, 1L);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/delete").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"))
                .andExpect(flash().attributeExists("success"));

        verify(rssFeedService).deleteFeed(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{id}/refresh - Deve atualizar feed com sucesso")
    void shouldRefreshFeedSuccessfully() throws Exception {
        // arrange
        doNothing().when(rssFeedService).refreshFeed(1L, 1L);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/refresh").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"))
                .andExpect(flash().attributeExists("success"));

        verify(rssFeedService).refreshFeed(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{id}/edit - Deve editar feed com sucesso")
    void shouldEditFeedSuccessfully() throws Exception {
        // arrange
        when(rssFeedService.updateFeed(anyLong(), anyLong(), any())).thenReturn(feedResponse);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/edit")
                .session(session)
                .param("title", "Updated Title")
                .param("description", "Updated Description")
                .param("active", "on"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds"))
                .andExpect(flash().attributeExists("success"));

        verify(rssFeedService).updateFeed(eq(1L), eq(1L), any());
    }

    // ── Feed Items Tests ────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/feeds/{id}/items - Deve exibir items de um feed")
    void shouldDisplayFeedItems() throws Exception {
        // arrange
        when(rssFeedService.getFeedById(1L, 1L)).thenReturn(feedResponse);
        when(feedItemService.getFeedItems(1L, 1L)).thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/web/feeds/1/items").session(session))
                .andExpect(status().isOk());

        verify(rssFeedService).getFeedById(1L, 1L);
        verify(feedItemService).getFeedItems(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{feedId}/items/{itemId}/read - Deve marcar item como lido")
    void shouldMarkItemAsRead() throws Exception {
        // arrange
        when(feedItemService.markAsRead(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/items/1/read").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"));

        verify(feedItemService).markAsRead(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{feedId}/items/{itemId}/unread - Deve marcar item como não lido")
    void shouldMarkItemAsUnread() throws Exception {
        // arrange
        when(feedItemService.markAsUnread(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/items/1/unread").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"));

        verify(feedItemService).markAsUnread(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{feedId}/items/{itemId}/favorite - Deve alternar favorito")
    void shouldToggleFavorite() throws Exception {
        // arrange
        when(feedItemService.toggleFavorite(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/feeds/1/items/1/favorite").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"));

        verify(feedItemService).toggleFavorite(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{id}/mark-all-read - Deve marcar todos como lidos")
    void shouldMarkAllRead() throws Exception {
        // arrange
        when(feedItemService.markAllFeedItemsAsRead(1L, 1L)).thenReturn(2); // retorna quantidade

        // act & assert
        mockMvc.perform(post("/web/feeds/1/mark-all-read").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"))
                .andExpect(flash().attributeExists("success"));

        verify(feedItemService).markAllFeedItemsAsRead(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/feeds/{feedId}/items/{itemId}/delete - Deve deletar item")
    void shouldDeleteFeedItem() throws Exception {
        // arrange
        doNothing().when(feedItemService).deleteItem(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(post("/web/feeds/1/items/1/delete").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds/1/items"));

        verify(feedItemService).deleteItem(1L, 1L);
    }

    // ── Profile Tests ──────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/profile - Deve exibir página de perfil")
    void shouldDisplayProfilePage() throws Exception {
        // arrange
        when(userService.getUserProfile(1L)).thenReturn(userResponse);

        // act & assert
        mockMvc.perform(get("/web/profile").session(session))
                .andExpect(status().isOk());

        verify(userService).getUserProfile(1L);
    }

    @Test
    @DisplayName("POST /web/profile/update - Deve atualizar perfil")
    void shouldUpdateProfile() throws Exception {
        // arrange
        UserResponse updated = UserResponse.builder()
                .id(1L)
                .username("joaosilvanew")
                .email("joao.new@example.com")
                .build();
        when(userService.updateUser(anyLong(), any())).thenReturn(updated);

        // act & assert
        mockMvc.perform(post("/web/profile/update")
                .session(session)
                .param("username", "joaosilvanew")
                .param("email", "joao.new@example.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/profile"))
                .andExpect(flash().attributeExists("success"));

        verify(userService).updateUser(eq(1L), any());
    }

    @Test
    @DisplayName("POST /web/profile/password - Deve alterar senha")
    void shouldChangePassword() throws Exception {
        // arrange
        when(userService.updatePassword(anyLong(), any())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/profile/password")
                .session(session)
                .param("currentPassword", "oldpass")
                .param("newPassword", "newpass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/profile"))
                .andExpect(flash().attributeExists("success"));

        verify(userService).updatePassword(eq(1L), any());
    }

    @Test
    @DisplayName("POST /web/profile/delete - Deve deletar conta")
    void shouldDeleteAccount() throws Exception {
        // arrange
        doNothing().when(userService).deleteUser(1L);

        // act & assert
        mockMvc.perform(post("/web/profile/delete").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/login"));

        verify(userService).deleteUser(1L);
    }

    // ── Global Items Tests ──────────────────────────────────────────────────

    @Test
    @DisplayName("GET /web/items/unread - Deve exibir itens não lidos globais")
    void shouldDisplayUnreadItems() throws Exception {
        // arrange
        when(userService.findById(1L)).thenReturn(mockUser);
        when(feedItemService.getAllUnreadItems(mockUser)).thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/web/items/unread").session(session))
                .andExpect(status().isOk());

        verify(feedItemService).getAllUnreadItems(mockUser);
    }

    @Test
    @DisplayName("GET /web/items/favorites - Deve exibir itens favoritos globais")
    void shouldDisplayFavoriteItems() throws Exception {
        // arrange
        when(userService.findById(1L)).thenReturn(mockUser);
        when(feedItemService.getAllFavoriteItems(mockUser)).thenReturn(Arrays.asList(itemResponse));

        // act & assert
        mockMvc.perform(get("/web/items/favorites").session(session))
                .andExpect(status().isOk());

        verify(feedItemService).getAllFavoriteItems(mockUser);
    }

    @Test
    @DisplayName("POST /web/items/{itemId}/read - Deve marcar item como lido (global)")
    void shouldMarkGlobalItemAsRead() throws Exception {
        // arrange
        when(feedItemService.markAsRead(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/items/1/read")
                .session(session)
                .param("from", "/web/items/unread"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/items/unread"));

        verify(feedItemService).markAsRead(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/items/{itemId}/unread - Deve marcar item como não lido (global)")
    void shouldMarkGlobalItemAsUnread() throws Exception {
        // arrange
        when(feedItemService.markAsUnread(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/items/1/unread")
                .session(session)
                .param("from", "/web/items/unread"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/items/unread"));

        verify(feedItemService).markAsUnread(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/items/{itemId}/favorite - Deve alternar favorito (global)")
    void shouldToggleGlobalFavorite() throws Exception {
        // arrange
        when(feedItemService.toggleFavorite(anyLong(), anyLong())).thenReturn(null);

        // act & assert
        mockMvc.perform(post("/web/items/1/favorite")
                .session(session)
                .param("from", "/web/items/favorites"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/items/favorites"));

        verify(feedItemService).toggleFavorite(1L, 1L);
    }

    @Test
    @DisplayName("POST /web/items/{itemId}/delete - Deve deletar item (global)")
    void shouldDeleteGlobalItem() throws Exception {
        // arrange
        doNothing().when(feedItemService).deleteItem(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(post("/web/items/1/delete")
                .session(session)
                .param("from", "/web/items/unread"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/items/unread"));

        verify(feedItemService).deleteItem(1L, 1L);
    }

    // ── Security Tests ─────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /web/items/{itemId}/read - Deve redirecionar para login sem sessão")
    void shouldRedirectToLoginWhenNoSession() throws Exception {
        mockMvc.perform(post("/web/items/1/read"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/login"));
    }

    @Test
    @DisplayName("POST /web/items/{itemId}/delete com URL externa - Deve usar fallback seguro")
    void shouldUseSafeFromForExternalUrl() throws Exception {
        // arrange
        doNothing().when(feedItemService).deleteItem(anyLong(), anyLong());

        // act & assert
        mockMvc.perform(post("/web/items/1/delete")
                .session(session)
                .param("from", "https://malicious.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/web/feeds")); // Fallback para URL segura

        verify(feedItemService).deleteItem(1L, 1L);
    }
}
