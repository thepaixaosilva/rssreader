package com.thepaixaosilva.rssreader.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateFeedRequest {
    private String url;
    private String title;
    private String description;
    private Boolean active;
}
