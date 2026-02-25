package engine.roundup.service;

import engine.roundup.client.FeedItemsClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.FeedItem;

import java.io.IOException;
import java.util.List;

public class FeedItemsService {
    private final FeedItemsClient feedItemsClient;

    public FeedItemsService(FeedItemsClient feedItemsClient) {
        this.feedItemsClient = feedItemsClient;
    }

    public List<FeedItem> getFeedItems(String accountUid, String startDate, String endDate) throws AuthenticationFailedException, BankServiceDownException, IOException {
        return feedItemsClient.getFeedItems(accountUid, startDate, endDate);
    }
}
