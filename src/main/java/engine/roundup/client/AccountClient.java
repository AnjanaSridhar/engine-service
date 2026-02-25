package engine.roundup.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.Account;
import engine.roundup.model.AccountsResponse;
import engine.roundup.utils.ApiCaller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;

@Component
public class AccountClient {

    public static final String ACCOUNTS = "accounts";
    private final String baseUrl;
    private final String version;
    private final ObjectMapper objectMapper;
    private final ApiCaller apiCaller;

    public AccountClient(ObjectMapper objectMapper, ApiCaller apiCaller, @Value("${service.engine.api.url}") String apiUrl,
                         @Value("${service.engine.api.version}") String version) {
        this.objectMapper = objectMapper;
        this.apiCaller = apiCaller;
        this.baseUrl = apiUrl;
        this.version = version;
    }

    public List<Account> getAccounts() throws IOException, AuthenticationFailedException, BankServiceDownException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version, ACCOUNTS)
                .build());
        String responseBody = this.apiCaller.getResource(url);
        AccountsResponse accountsResponse = objectMapper.readValue(responseBody, AccountsResponse.class);
        return accountsResponse.accounts();
    }
}
