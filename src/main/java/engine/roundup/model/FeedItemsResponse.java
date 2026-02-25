package engine.roundup.model;

import java.util.List;

public record FeedItemsResponse(String description, List<FeedItem> feedItems) {
}
