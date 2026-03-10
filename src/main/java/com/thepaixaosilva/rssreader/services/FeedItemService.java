package com.thepaixaosilva.rssreader.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.thepaixaosilva.rssreader.dto.FeedItemResponse;
import com.thepaixaosilva.rssreader.models.FeedItem;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.FeedItemRepository;
import com.thepaixaosilva.rssreader.repositories.RssFeedRepository;

@Service
public class FeedItemService {
    private final FeedItemRepository feedItemRepository;
    private final RssFeedRepository rssFeedRepository;

    public FeedItemService(FeedItemRepository feedItemRepository, RssFeedRepository rssFeedRepository) {
        this.feedItemRepository = feedItemRepository;
        this.rssFeedRepository = rssFeedRepository;
    }

    public FeedItem findById(long id) {
        return feedItemRepository.findById(id).orElse(null);
    }

    public List<FeedItemResponse> getFeedItems(long userId, long feedId) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null) {
            return List.of();
        }
        List<FeedItem> items = feedItemRepository.findByFeed(feed);
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public List<FeedItem> findByFeed(RssFeed feed) {
        return feedItemRepository.findByFeed(feed);
    }

    public Page<FeedItemResponse> getFeedItemsPaginated(long userId, long feedId, Pageable pageable) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);

        if (feed == null) {
            return Page.empty();
        }

        Page<FeedItem> feedItems = feedItemRepository.findByFeed(feed, pageable);
        return feedItems.map(FeedItemResponse::fromEntity);
    }

    public List<FeedItemResponse> getUnreadFeedItems(long userId, long feedId) {
        List<FeedItem> items = feedItemRepository.findByFeedAndReadFalse(
                rssFeedRepository.findById(feedId).orElse(null));
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public List<FeedItemResponse> getFavoriteFeedItems(long userId, long feedId) {
        List<FeedItem> items = feedItemRepository.findByFeedAndFavoriteTrue(
                rssFeedRepository.findById(feedId).orElse(null));
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public List<FeedItemResponse> getAllUnreadItems(User user) {
        List<FeedItem> items = feedItemRepository.findByFeedUserAndReadFalse(user);
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public List<FeedItemResponse> getAllFavoriteItems(User user) {
        List<FeedItem> items = feedItemRepository.findByFeedUserAndFavoriteTrue(user);
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public List<FeedItemResponse> getRecentItems(long userId, long feedId, LocalDateTime date) {
        List<FeedItem> items = feedItemRepository.findByFeedAndPublishedAtAfter(
                rssFeedRepository.findById(feedId).orElse(null), date);
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    public long countUnreadItems(long feedId) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null) {
            return 0;
        }
        return feedItemRepository.countByFeedAndReadFalse(feed);
    }

    public FeedItemResponse markAsRead(long userId, long itemId) {
        FeedItem item = feedItemRepository.findById(itemId).orElse(null);

        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        RssFeed feed = item.getFeed();
        if (feed == null || feed.getUser() == null || feed.getUser().getId() != userId) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        if (item.isRead()) {
            return FeedItemResponse.fromEntity(item);
        }

        item.setRead(true);
        feedItemRepository.save(item);
        return FeedItemResponse.fromEntity(item);
    }

    public FeedItemResponse markAsUnread(long userId, long itemId) {
        FeedItem item = feedItemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        RssFeed feed = item.getFeed();
        if (feed == null || feed.getUser() == null || feed.getUser().getId() != userId) {
            throw new IllegalArgumentException("Você não tem permissão");
        }

        if (!item.isRead()) {
            return FeedItemResponse.fromEntity(item);
        }

        item.setRead(false);
        feedItemRepository.save(item);
        return FeedItemResponse.fromEntity(item);
    }

    public FeedItemResponse toggleFavorite(long userId, long itemId) {
        FeedItem item = feedItemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        item.setFavorite(!item.isFavorite());
        feedItemRepository.save(item);
        return FeedItemResponse.fromEntity(item);
    }

    public List<FeedItemResponse> markAllAsReadByFeed(RssFeed feed) {
        List<FeedItem> items = feedItemRepository.findByFeed(feed);
        for (FeedItem item : items) {
            item.setRead(true);
        }
        feedItemRepository.saveAll(items);
        return items.stream().map(FeedItemResponse::fromEntity).toList();
    }

    @Transactional
    public int markAllFeedItemsAsRead(long userId, long feedId) {
        RssFeed feed = rssFeedRepository.findById(feedId).orElse(null);
        if (feed == null) {
            throw new IllegalArgumentException("Feed not found");
        }
        return feedItemRepository.markAllAsReadByFeed(feedId);
    }

    public void deleteItem(long userId, long itemId) {
        FeedItem item = feedItemRepository.findById(itemId).orElse(null);
        if (item == null) {
            throw new IllegalArgumentException("Item not found");
        }

        feedItemRepository.delete(item);
    }
}
