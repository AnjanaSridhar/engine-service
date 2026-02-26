package engine.roundup.service;

import engine.roundup.client.FeedItemsClient;
import engine.roundup.model.FeedItem;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedItemsService {
    private final FeedItemsClient feedItemsClient;

    public FeedItemsService(FeedItemsClient feedItemsClient) {
        this.feedItemsClient = feedItemsClient;
    }

    public List<FeedItem> getFeedItems(String accountUid, String startDate, String endDate) throws Exception {
        return feedItemsClient.getFeedItems(accountUid, startDate, endDate);
    }
}
