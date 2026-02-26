package engine.roundup.roundup;

import engine.roundup.client.FeedItemsClient;
import engine.roundup.client.SavingsGoalClient;
import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.Direction;
import engine.roundup.model.FeedItem;
import engine.roundup.model.SavingsGoalTransferResponseV2;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = {
        "service.engine.api.url=http://localhost:stub",
        "service.engine.api.version=v2",
        "service.engine.token.access=test-token"
})
class RoundUpIntegrationTest {

    @LocalServerPort
    private int serverPort;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private FeedItemsClient feedItemsClient;

    @MockBean
    private SavingsGoalClient savingsGoalClient;

    @Test
    void getRoundUpAmount_returns200AndRoundUpInBody() throws Exception {
        String accountUid = "acc-1";
        List<FeedItem> feedItems = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT),
                new FeedItem("tx2", new CurrencyAndAmount("GBP", 520), Direction.OUT),
                new FeedItem("tx3", new CurrencyAndAmount("GBP", 87), Direction.OUT)
        );
        when(feedItemsClient.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(feedItems);

        var response = restTemplate.getForEntity(
                "http://localhost:" + serverPort + "/round-up/accounts/" + accountUid + "/amount",
                RoundUpAmountResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().currency()).isEqualTo("GBP");
        assertThat(response.getBody().minorUnits()).isEqualTo(158); // 65 + 80 + 13
    }

    @Test
    void getRoundUpAmount_emptyFeed_returnsZeroMinorUnits() throws Exception {
        String accountUid = "acc-empty";
        when(feedItemsClient.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(List.of());

        var response = restTemplate.getForEntity(
                "http://localhost:" + serverPort + "/round-up/accounts/" + accountUid + "/amount",
                RoundUpAmountResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().currency()).isEqualTo("GBP");
        assertThat(response.getBody().minorUnits()).isEqualTo(0);
    }

    @Test
    void executeRoundUp_withPositiveRoundUp_callsAddMoneyAndReturns200() throws Exception {
        String accountUid = "acc-exec";
        String savingsGoalUid = "goal-exec";
        List<FeedItem> feedItems = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT),
                new FeedItem("tx2", new CurrencyAndAmount("GBP", 520), Direction.OUT),
                new FeedItem("tx3", new CurrencyAndAmount("GBP", 87), Direction.OUT)
        );
        when(feedItemsClient.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(feedItems);
        when(savingsGoalClient.addMoney(anyString(), anyString(), any(), anyString()))
                .thenReturn(new SavingsGoalTransferResponseV2("transfer-123", true));

        var response = restTemplate.postForEntity(
                "http://localhost:" + serverPort + "/round-up/accounts/" + accountUid + "/savings-goals/" + savingsGoalUid + "/execute",
                null,
                RoundUpExecutionResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().savingsGoalUid()).isEqualTo(savingsGoalUid);
        assertThat(response.getBody().currency()).isEqualTo("GBP");
        assertThat(response.getBody().transferredMinorUnits()).isEqualTo(158);

        verify(savingsGoalClient).addMoney(eq(accountUid), eq(savingsGoalUid), any(), any());
    }

    @Test
    void executeRoundUp_whenRoundUpZero_doesNotCallAddMoney() throws Exception {
        String accountUid = "acc-zero";
        String savingsGoalUid = "goal-zero";
        when(feedItemsClient.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(List.of());

        var response = restTemplate.postForEntity(
                "http://localhost:" + serverPort + "/round-up/accounts/" + accountUid + "/savings-goals/" + savingsGoalUid + "/execute",
                null,
                RoundUpExecutionResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().transferredMinorUnits()).isEqualTo(0);
        verify(savingsGoalClient, never()).addMoney(anyString(), anyString(), any(), any());
    }

    record RoundUpAmountResponse(String currency, int minorUnits) {}

    record RoundUpExecutionResponse(String savingsGoalUid, String currency, int transferredMinorUnits) {}
}
