package com.thepaixaosilva.rssreader.services;

import java.net.URI;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import com.thepaixaosilva.rssreader.models.FeedItem;
import com.thepaixaosilva.rssreader.models.RssFeed;
import com.thepaixaosilva.rssreader.repositories.FeedItemRepository;

@Service
public class RssFeedFetcherService {

    private final FeedItemRepository feedItemRepository;

    public RssFeedFetcherService(FeedItemRepository feedItemRepository) {
        this.feedItemRepository = feedItemRepository;
    }

    public void fetchAndSaveFeedItems(RssFeed feed) {
        try {
            SyndFeedInput input = new SyndFeedInput();
            URL feedUrl = URI.create(feed.getUrl()).toURL();
            SyndFeed syndFeed = input.build(new XmlReader(feedUrl.openStream()));

            List<SyndEntry> entries = syndFeed.getEntries();
            for (SyndEntry entry : entries) {
                String guid = entry.getUri() != null ? entry.getUri() : entry.getLink();

                if (guid != null && feedItemRepository.existsByGuidAndFeed(guid, feed)) {
                    continue;
                }

                String title = entry.getTitle();
                String link = entry.getLink();
                String description = entry.getDescription() != null
                        ? entry.getDescription().getValue()
                        : null;
                String author = entry.getAuthor();
                LocalDateTime publishedAt = toLocalDateTime(entry.getPublishedDate());

                FeedItem item = FeedItem.builder()
                        .title(title != null ? title : "(sem título)")
                        .link(link != null ? link : feed.getUrl())
                        .description(description)
                        .author(author)
                        .publishedAt(publishedAt)
                        .guid(guid)
                        .read(false)
                        .favorite(false)
                        .feed(feed)
                        .build();

                feedItemRepository.save(item);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar feed: " + feed.getUrl(), e);
        }
    }

    public boolean validateFeedUrl(String url) {
        String regex = "((http|https)://)(www.)?"
                + "[a-zA-Z0-9@:%._\\+~#?&//=]"
                + "{2,256}\\.[a-z]"
                + "{2,6}\\b([-a-zA-Z0-9@:%"
                + "._\\+~#?&//=]*)";

        Pattern p = Pattern.compile(regex);

        if (url == null) {
            return false;
        }

        Matcher m = p.matcher(url);

        return m.matches();
    }

    private LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
}
