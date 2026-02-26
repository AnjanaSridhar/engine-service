package engine.roundup.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.FeedItem;
import engine.roundup.model.FeedItemsResponse;
import engine.roundup.utils.ApiCaller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class FeedItemsClient {

    public static final String FEED = "feed";
    public static final String ACCOUNT = "account";
    public static final String SETTLED_TRANSACTIONS_BETWEEN = "settled-transactions-between";
    public static final String MIN_TRANSACTION_TIMESTAMP = "minTransactionTimestamp";
    public static final String MAX_TRANSACTION_TIMESTAMP = "maxTransactionTimestamp";
    private final String baseUrl;
    private final String version;
    private final ObjectMapper objectMapper;
    private final ApiCaller apiCaller;

    public FeedItemsClient(ObjectMapper objectMapper, ApiCaller apiCaller, @Value("${service.engine.api.url}") String apiUrl,
                           @Value("${service.engine.api.version}") String version) {
        this.objectMapper = objectMapper;
        this.apiCaller = apiCaller;
        this.baseUrl = apiUrl;
        this.version = version;
    }

    public List<FeedItem> getFeedItems(String accountUid, String startDate, String endDate) throws IOException, AuthenticationFailedException, BankServiceDownException, BankException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version,
                        FEED, ACCOUNT, accountUid,
                        SETTLED_TRANSACTIONS_BETWEEN)
                .queryParamIfPresent(MIN_TRANSACTION_TIMESTAMP, Optional.ofNullable(startDate))
                .queryParamIfPresent(MAX_TRANSACTION_TIMESTAMP, Optional.ofNullable(endDate))
                .build());
        String responseBody = this.apiCaller.getResource(url);
        FeedItemsResponse feedItemsResponse = objectMapper.readValue(responseBody, FeedItemsResponse.class);
        return feedItemsResponse.feedItems();
    }
}
