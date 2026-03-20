package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.security.RateLimited;
import com.thepaixaosilva.rssreader.services.FeedItemService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class FeedItemController {

    private final FeedItemService feedItemService;

    public FeedItemController(FeedItemService feedItemService) {
        this.feedItemService = feedItemService;
    }

    @GetMapping("/api/feeds/{feedId}/items")
    @RateLimited
    public ResponseEntity<?> getFeedItems(
            @PathVariable long feedId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        if (page != null) {
            Page<FeedItemResponse> result = feedItemService.getFeedItemsPaginated(
                    userId, feedId, PageRequest.of(page, size != null ? size : 10));
            return ResponseEntity.ok(result);
        }
        List<FeedItemResponse> items = feedItemService.getFeedItems(userId, feedId);
        return ResponseEntity.ok(items);
    }

    @GetMapping("/api/feeds/{feedId}/items/unread")
    @RateLimited
    public ResponseEntity<?> getUnreadFeedItems(
            @PathVariable long feedId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(feedItemService.getUnreadFeedItems(userId, feedId));
    }

    @GetMapping("/api/feeds/{feedId}/items/favorites")
    @RateLimited
    public ResponseEntity<?> getFavoriteFeedItems(
            @PathVariable long feedId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(feedItemService.getFavoriteFeedItems(userId, feedId));
    }

    @PostMapping("/api/feeds/{feedId}/items/mark-all-read")
    @RateLimited
    public ResponseEntity<?> markAllAsRead(
            @PathVariable long feedId,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        int count = feedItemService.markAllFeedItemsAsRead(userId, feedId);
        return ResponseEntity.ok(Map.of("markedCount", count));
    }

    @PatchMapping("/api/items/{id}/read")
    @RateLimited
    public ResponseEntity<?> markAsRead(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        feedItemService.markAsRead(userId, id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/api/items/{id}/unread")
    @RateLimited
    public ResponseEntity<?> markAsUnread(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();

        feedItemService.markAsUnread(userId, id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/api/items/{id}/favorite")
    @RateLimited
    public ResponseEntity<?> toggleFavorite(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();

        feedItemService.toggleFavorite(userId, id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/api/items/{id}")
    @RateLimited
    public ResponseEntity<?> deleteItem(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        feedItemService.deleteItem(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/api/items/unread")
    @RateLimited
    public ResponseEntity<?> getAllUnreadItems(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        User user = User.builder().id(userId).build();
        return ResponseEntity.ok(feedItemService.getAllUnreadItems(user));
    }

    @GetMapping("/api/items/favorites")
    @RateLimited
    public ResponseEntity<?> getAllFavoriteItems(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        User user = User.builder().id(userId).build();
        return ResponseEntity.ok(feedItemService.getAllFavoriteItems(user));
    }
}
