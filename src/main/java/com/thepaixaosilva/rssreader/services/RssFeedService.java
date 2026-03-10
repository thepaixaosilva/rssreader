package com.thepaixaosilva.rssreader.services;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.thepaixaosilva.rssreader.dto.CreateFeedRequest;
import com.thepaixaosilva.rssreader.dto.RssFeedResponse;
import com.thepaixaosilva.rssreader.dto.UpdateFeedRequest;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;
import com.thepaixaosilva.rssreader.repositories.UserRepository;

@Service
public class RssFeedService {
    private final RssFeedRepository rssFeedRepository;
    private final UserRepository userRepository;
    private final RssFeedFetcherService rssFeedFetcherService;

    public RssFeedService(RssFeedRepository rssFeedRepository, UserRepository userRepository,
            RssFeedFetcherService rssFeedFetcherService) {
        this.rssFeedRepository = rssFeedRepository;
        this.userRepository = userRepository;
        this.rssFeedFetcherService = rssFeedFetcherService;
    }

    public RssFeedResponse createFeed(Long userId, CreateFeedRequest rssFeed) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }
        if (rssFeedRepository.existsByUrlAndUser(rssFeed.getUrl(), user)) {
            throw new IllegalArgumentException("Você já possui este feed");
        }

        if (!rssFeedFetcherService.validateFeedUrl(rssFeed.getUrl())) {
            throw new IllegalArgumentException("URL de feed inválida");
        }

        RssFeed newFeed = new RssFeed();
        newFeed.setUrl(rssFeed.getUrl());
        newFeed.setTitle(rssFeed.getTitle());
        newFeed.setDescription(rssFeed.getDescription());
        newFeed.setUser(user);
        newFeed.setActive(true);
        RssFeed saved = rssFeedRepository.save(newFeed);
        return RssFeedResponse.builder()
                .id(saved.getId())
                .url(saved.getUrl())
                .title(saved.getTitle())
                .description(saved.getDescription())
                .active(saved.isActive())
                .build();
    }

    public RssFeed findById(Long id) {
        return rssFeedRepository.findById(id).orElse(null);
    }

    public RssFeedResponse getFeedById(Long userId, Long feedId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null || !feed.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Feed not found for this user");
        }
        return RssFeedResponse.builder()
                .id(feed.getId())
                .url(feed.getUrl())
                .title(feed.getTitle())
                .description(feed.getDescription())
                .active(feed.isActive())
                .build();
    }

    public List<RssFeedResponse> findByUserId(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }
        return rssFeedRepository.findByUser(user).stream()
                .map(feed -> RssFeedResponse.builder()
                        .id(feed.getId())
                        .url(feed.getUrl())
                        .title(feed.getTitle())
                        .description(feed.getDescription())
                        .active(feed.isActive())
                        .build())
                .collect(Collectors.toList());
    }

    public List<RssFeedResponse> getActiveUserFeeds(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        List<RssFeedResponse> activeFeeds = new ArrayList<>();
        List<RssFeed> activeFeedList = rssFeedRepository.findByUserAndActiveTrue(user);
        for (RssFeed activeFeed : activeFeedList) {
            activeFeeds.add(RssFeedResponse.builder()
                    .id(activeFeed.getId())
                    .active(activeFeed.isActive())
                    .title(activeFeed.getTitle())
                    .description(activeFeed.getDescription())
                    .url(activeFeed.getUrl())
                    .build());
        }
        return activeFeeds;
    }

    public List<RssFeedResponse> getUserFeeds(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        List<RssFeedResponse> userFeeds = rssFeedRepository.findByUser(user).stream()
                .map(feed -> RssFeedResponse.builder()
                        .id(feed.getId())
                        .title(feed.getTitle())
                        .description(feed.getDescription())
                        .active(feed.isActive())
                        .url(feed.getUrl())
                        .build())
                .collect(Collectors.toList());

        return userFeeds;
    }

    public RssFeedResponse updateFeed(long userId, long feedId, UpdateFeedRequest rssFeed) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null || !feed.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        User user = userRepository.findById(userId).orElse(null);

        if (rssFeed.getUrl() != null) {
            if (!feed.getUrl().equals(rssFeed.getUrl())) {
                if (rssFeedRepository.existsByUrlAndUser(rssFeed.getUrl(), user)) {
                    throw new IllegalArgumentException("Você já possui este feed");
                }
                if (!rssFeedFetcherService.validateFeedUrl(rssFeed.getUrl())) {
                    throw new IllegalArgumentException("URL de feed inválida");
                }
                feed.setUrl(rssFeed.getUrl());
            }
        }

        if (rssFeed.getTitle() != null)
            feed.setTitle(rssFeed.getTitle());
        if (rssFeed.getDescription() != null)
            feed.setDescription(rssFeed.getDescription());
        if (rssFeed.getActive() != null)
            feed.setActive(rssFeed.getActive());

        rssFeedRepository.save(feed);

        return RssFeedResponse.builder()
                .id(feed.getId())
                .url(feed.getUrl())
                .title(feed.getTitle())
                .description(feed.getDescription())
                .active(feed.isActive())
                .build();
    }

    public RssFeedResponse toggleFeedActive(long userId, long feedId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null || !feed.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Feed not found for this user");
        }

        feed.setActive(!feed.isActive());
        rssFeedRepository.save(feed);

        return RssFeedResponse.builder()
                .id(feed.getId())
                .url(feed.getUrl())
                .build();
    }

    public void refreshFeed(Long userId, Long feedId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null || !feed.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Feed not found for this user");
        }

        rssFeedFetcherService.fetchAndSaveFeedItems(feed);
        feed.setLastFetchedAt(java.time.LocalDateTime.now());
        rssFeedRepository.save(feed);
    }

    public void deleteFeed(Long userId, Long feedId) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null || !feed.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        userRepository.findById(userId);
        rssFeedRepository.delete(feed);
    }
}
