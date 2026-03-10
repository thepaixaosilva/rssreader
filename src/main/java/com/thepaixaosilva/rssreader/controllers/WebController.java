package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.dto.LoginRequest;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.dto.UpdateUserRequest;
import com.thepaixaosilva.rssreader.services.AuthService;
import com.thepaixaosilva.rssreader.services.FeedItemService;
import com.thepaixaosilva.rssreader.services.RssFeedService;
import com.thepaixaosilva.rssreader.services.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/web")
public class WebController {

    private final AuthService authService;
    private final RssFeedService rssFeedService;
    private final FeedItemService feedItemService;
    private final UserService userService;

    public WebController(AuthService authService, RssFeedService rssFeedService,
            FeedItemService feedItemService, UserService userService) {
        this.authService = authService;
        this.rssFeedService = rssFeedService;
        this.feedItemService = feedItemService;
        this.userService = userService;
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("userId") != null)
            return "redirect:/web/feeds";
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes ra) {
        try {
            var response = authService.login(
                    LoginRequest.builder().username(username).password(password).build());
            var user = userService.findByUsername(response.getUsername());
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", response.getUsername());
            return "redirect:/web/feeds";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Usuário ou senha inválidos");
            return "redirect:/web/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("userId") != null)
            return "redirect:/web/feeds";
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes ra) {
        try {
            var response = authService.register(
                    RegisterRequest.builder().username(username).email(email).password(password).build());
            var user = userService.findByUsername(response.getUsername());
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", response.getUsername());
            return "redirect:/web/feeds";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/web/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/web/login";
    }

    // ── Feeds ─────────────────────────────────────────────────────────────────

    @GetMapping("/feeds")
    public String feedsPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";

        List<RssFeedResponse> feeds = rssFeedService.getUserFeeds(userId);
        model.addAttribute("feeds", feeds);
        model.addAttribute("username", session.getAttribute("username"));
        return "feeds";
    }

    @PostMapping("/feeds")
    public String createFeed(@RequestParam String url,
            @RequestParam String title,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";

        try {
            rssFeedService.createFeed(userId, CreateFeedRequest.builder()
                    .url(url).title(title).description(description).build());
            ra.addFlashAttribute("success", "Feed adicionado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/feeds";
    }

    @PostMapping("/feeds/{id}/delete")
    public String deleteFeed(@PathVariable long id,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";

        try {
            rssFeedService.deleteFeed(userId, id);
            ra.addFlashAttribute("success", "Feed removido.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/feeds";
    }

    @PostMapping("/feeds/{id}/refresh")
    public String refreshFeed(@PathVariable long id,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";

        try {
            rssFeedService.refreshFeed(userId, id);
            ra.addFlashAttribute("success", "Feed atualizado!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Erro ao atualizar feed: " + e.getMessage());
        }
        return "redirect:/web/feeds/" + id + "/items";
    }

    // ── Feed Items ────────────────────────────────────────────────────────────

    @GetMapping("/feeds/{id}/items")
    public String feedItemsPage(@PathVariable long id,
            HttpSession session,
            Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";

        try {
            RssFeedResponse feed = rssFeedService.getFeedById(userId, id);
            List<FeedItemResponse> items = feedItemService.getFeedItems(userId, id);
            model.addAttribute("feed", feed);
            model.addAttribute("items", items);
            model.addAttribute("username", session.getAttribute("username"));
        } catch (Exception e) {
            return "redirect:/web/feeds";
        }
        return "feed-items";
    }

    @PostMapping("/feeds/{feedId}/items/{itemId}/read")
    public String markAsRead(@PathVariable long feedId,
            @PathVariable long itemId,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.markAsRead(userId, itemId);
        return "redirect:/web/feeds/" + feedId + "/items";
    }

    @PostMapping("/feeds/{feedId}/items/{itemId}/unread")
    public String markAsUnread(@PathVariable long feedId,
            @PathVariable long itemId,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.markAsUnread(userId, itemId);
        return "redirect:/web/feeds/" + feedId + "/items";
    }

    @PostMapping("/feeds/{feedId}/items/{itemId}/favorite")
    public String toggleFavorite(@PathVariable long feedId,
            @PathVariable long itemId,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.toggleFavorite(userId, itemId);
        return "redirect:/web/feeds/" + feedId + "/items";
    }

    @PostMapping("/feeds/{id}/mark-all-read")
    public String markAllRead(@PathVariable long id, HttpSession session, RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        try {
            feedItemService.markAllFeedItemsAsRead(userId, id);
            ra.addFlashAttribute("success", "Todos os itens marcados como lidos.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/feeds/" + id + "/items";
    }

    @PostMapping("/feeds/{feedId}/items/{itemId}/delete")
    public String deleteItem(@PathVariable long feedId,
            @PathVariable long itemId,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.deleteItem(userId, itemId);
        return "redirect:/web/feeds/" + feedId + "/items";
    }

    @PostMapping("/feeds/{id}/edit")
    public String editFeed(@PathVariable long id,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String active,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        try {
            rssFeedService.updateFeed(userId, id, UpdateFeedRequest.builder()
                    .title(title)
                    .description(description)
                    .active(active != null && !active.isBlank())
                    .build());
            ra.addFlashAttribute("success", "Feed atualizado!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/feeds";
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        model.addAttribute("user", userService.getUserProfile(userId));
        model.addAttribute("username", session.getAttribute("username"));
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String username,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        try {
            var updated = userService.updateUser(userId,
                    UpdateUserRequest.builder().username(username).email(email).build());
            session.setAttribute("username", updated.getUsername());
            ra.addFlashAttribute("success", "Perfil atualizado com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(@RequestParam String currentPassword,
            @RequestParam String newPassword,
            HttpSession session,
            RedirectAttributes ra) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        try {
            userService.updatePassword(userId, UpdateUserRequest.builder()
                    .currentPassword(currentPassword)
                    .newPassword(newPassword)
                    .build());
            ra.addFlashAttribute("success", "Senha alterada com sucesso!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/profile";
    }

    @PostMapping("/profile/delete")
    public String deleteAccount(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        userService.deleteUser(userId);
        session.invalidate();
        return "redirect:/web/login";
    }

    // ── Global item views ─────────────────────────────────────────────────────

    @GetMapping("/items/unread")
    public String unreadPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        var user = userService.findById(userId);
        model.addAttribute("items", feedItemService.getAllUnreadItems(user));
        model.addAttribute("pageTitle", "Não lidos");
        model.addAttribute("returnTo", "/web/items/unread");
        model.addAttribute("username", session.getAttribute("username"));
        return "items-global";
    }

    @GetMapping("/items/favorites")
    public String favoritesPage(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        var user = userService.findById(userId);
        model.addAttribute("items", feedItemService.getAllFavoriteItems(user));
        model.addAttribute("pageTitle", "Favoritos");
        model.addAttribute("returnTo", "/web/items/favorites");
        model.addAttribute("username", session.getAttribute("username"));
        return "items-global";
    }

    // ── Global item actions (chamadas das páginas globais) ────────────────────

    @PostMapping("/items/{itemId}/read")
    public String markGlobalRead(@PathVariable long itemId,
            @RequestParam(defaultValue = "/web/feeds") String from,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.markAsRead(userId, itemId);
        return "redirect:" + safeFrom(from);
    }

    @PostMapping("/items/{itemId}/unread")
    public String markGlobalUnread(@PathVariable long itemId,
            @RequestParam(defaultValue = "/web/feeds") String from,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.markAsUnread(userId, itemId);
        return "redirect:" + safeFrom(from);
    }

    @PostMapping("/items/{itemId}/favorite")
    public String toggleGlobalFavorite(@PathVariable long itemId,
            @RequestParam(defaultValue = "/web/feeds") String from,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.toggleFavorite(userId, itemId);
        return "redirect:" + safeFrom(from);
    }

    @PostMapping("/items/{itemId}/delete")
    public String deleteGlobalItem(@PathVariable long itemId,
            @RequestParam(defaultValue = "/web/feeds") String from,
            HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null)
            return "redirect:/web/login";
        feedItemService.deleteItem(userId, itemId);
        return "redirect:" + safeFrom(from);
    }

    /** Previne open redirect: só aceita URLs internas da interface web. */
    private String safeFrom(String from) {
        if (from != null && from.startsWith("/web/"))
            return from;
        return "/web/feeds";
    }

}
