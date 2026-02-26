package engine.roundup.service;

import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.Direction;
import engine.roundup.model.FeedItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoundUpServiceTest {
    private RoundUpService roundUpService;

    @BeforeEach
    public void setUp() {
        roundUpService = new RoundUpService();
    }

    @Test
    void calculateWeeklyRoundUp_sumsPerTransactionRoundUps() {
        List<FeedItem> feedItems = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT),
                new FeedItem("tx2", new CurrencyAndAmount("GBP", 520), Direction.OUT),
                new FeedItem("tx3", new CurrencyAndAmount("GBP", 87), Direction.OUT)
        );

        int total = roundUpService.calculateWeeklyRoundUp(feedItems);

        assertEquals(158, total); // 65 + 80 + 13 = 158
    }

    @Test
    void calculateWeeklyRoundUp_doesNotCountIncomingTransaction() {
        List<FeedItem> feedItems = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT),
                new FeedItem("tx2", new CurrencyAndAmount("GBP", 520), Direction.IN),
                new FeedItem("tx3", new CurrencyAndAmount("GBP", 87), Direction.OUT)
        );

        int total = roundUpService.calculateWeeklyRoundUp(feedItems);

        assertEquals(78, total); // 65 + 13 = 78
    }
}