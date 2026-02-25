package engine.roundup.service;

import engine.roundup.client.FeedItemsClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.Direction;
import engine.roundup.model.FeedItem;
import engine.roundup.model.FeedItemsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FeedItemsServiceTest {
    private FeedItemsClient feedItemsClient;
    private FeedItemsService feedItemsService;

    @BeforeEach
    void setUp() {
        feedItemsClient = mock(FeedItemsClient.class);
        feedItemsService = new FeedItemsService(feedItemsClient);
    }

    @Test
    void getFeedItems_returnsFeedItemsFromClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        List<FeedItem> feedItems = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 400), Direction.OUT),
                new FeedItem("tx2", new CurrencyAndAmount("GBP", 500), Direction.IN)
        );

        when(feedItemsClient.getFeedItems("acc-1", "start", "end"))
                .thenReturn(new FeedItemsResponse("desc", feedItems).feedItems());

        List<FeedItem> result = feedItemsService.getFeedItems("acc-1", "start", "end");

        assertEquals(2, result.size());
        assertEquals("tx1", result.getFirst().feedItemUid());
        verify(feedItemsClient).getFeedItems("acc-1", "start", "end");
    }

    @Test
    void getFeedItems_propagatesExceptionsFromClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        when(feedItemsClient.getFeedItems("acc-1", "start", "end"))
                .thenThrow(new RuntimeException("client failure"));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> feedItemsService.getFeedItems("acc-1", "start", "end")
        );

        assertEquals("client failure", ex.getMessage());
    }

}