package com.thepaixaosilva.rssreader.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.models.User;

public interface RssFeedRepository extends JpaRepository<RssFeed, Long> {
    List<RssFeed> findByUserAndActiveTrue(User user);

    List<RssFeed> findByUser(User user);

    List<RssFeed> findByUserId(Long userId);

    Optional<RssFeed> findByUrlAndUser(String url, User user);

    boolean existsByUrlAndUser(String url, User user);

    void deleteByUser(User user);

    long countByUser(User user);
}
