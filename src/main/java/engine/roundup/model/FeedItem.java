package engine.roundup.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FeedItem(String feedItemUid, CurrencyAndAmount amount, Direction direction) {
}
