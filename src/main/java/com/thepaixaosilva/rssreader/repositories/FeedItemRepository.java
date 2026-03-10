package com.thepaixaosilva.rssreader.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.thepaixaosilva.rssreader.models.FeedItem;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;

public interface FeedItemRepository extends JpaRepository<FeedItem, Long> {
    List<FeedItem> findByFeed(RssFeed feed);

    Page<FeedItem> findByFeed(RssFeed feed, Pageable pageable);

    List<FeedItem> findByFeedId(Long feedId);

    List<FeedItem> findByFeedAndPublishedAtAfter(RssFeed feed, LocalDateTime publishedAtAfter);

    List<FeedItem> findByFeedUserAndFavoriteTrue(User user);

    List<FeedItem> findByFeedUserAndReadFalse(User user);

    List<FeedItem> findByFeedAndFavoriteTrue(RssFeed feed);

    List<FeedItem> findByFeedAndReadFalse(RssFeed feed);

    Optional<FeedItem> findByGuidAndFeed(String guid, RssFeed feed);

    long countByFeedAndReadFalse(RssFeed feed);

    @Modifying
    @Query("UPDATE FeedItem f SET f.read = true WHERE f.feed.id = :feedId")
    int markAllAsReadByFeed(@Param("feedId") long feedId);

    boolean existsByGuidAndFeed(String guid, RssFeed feed);

    void deleteByFeed(RssFeed feed);
}
