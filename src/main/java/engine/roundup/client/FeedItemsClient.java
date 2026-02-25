package engine.roundup.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.FeedItem;
import engine.roundup.model.FeedItemsResponse;
import engine.roundup.utils.ApiCaller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@Component
public class FeedItemsClient {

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

    public List<FeedItem> getFeedItems(String accountUid, String startDate, String endDate) throws IOException, AuthenticationFailedException, BankServiceDownException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version,
                        "/feed/account/", accountUid,
                        "/settled-transactions-between?minTransactionTimestamp=", startDate,
                        "&maxTransactionTimestamp=" + endDate)
                .build());
        String responseBody = this.apiCaller.getResource(url);
        FeedItemsResponse feedItemsResponse = objectMapper.readValue(responseBody, FeedItemsResponse.class);
        return feedItemsResponse.feedItems();
    }
}
