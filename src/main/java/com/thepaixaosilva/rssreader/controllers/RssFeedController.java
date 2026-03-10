package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.services.RssFeedService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/feeds")
public class RssFeedController {

    private final RssFeedService rssFeedService;

    public RssFeedController(RssFeedService rssFeedService) {
        this.rssFeedService = rssFeedService;
    }

    @PostMapping
    public ResponseEntity<RssFeedResponse> createFeed(
            @Valid @RequestBody CreateFeedRequest body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.status(201).body(rssFeedService.createFeed(userId, body));
    }

    @GetMapping
    public ResponseEntity<List<RssFeedResponse>> getUserFeeds(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rssFeedService.getUserFeeds(userId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<RssFeedResponse>> getActiveFeeds(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rssFeedService.getActiveUserFeeds(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RssFeedResponse> getFeedById(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rssFeedService.getFeedById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RssFeedResponse> updateFeed(
            @PathVariable long id,
            @Valid @RequestBody UpdateFeedRequest body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rssFeedService.updateFeed(userId, id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeed(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        rssFeedService.deleteFeed(userId, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/refresh")
    public ResponseEntity<Void> refreshFeed(
            @PathVariable long id,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        rssFeedService.refreshFeed(userId, id);
        return ResponseEntity.ok().build();
    }
}
