package engine.roundup.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.CreateOrUpdateSavingsGoalResponseV2;
import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalV2;
import engine.roundup.model.TopUpRequestV2;
import engine.roundup.utils.ApiCaller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.util.UriComponentsBuilder;

public class SavingsGoalClient {

    public static final String ACCOUNT = "account";
    public static final String SAVINGS_GOALS = "savings-goals";
    public static final String ADD_MONEY = "/add-money/";
    private final String baseUrl;
    private final String version;
    private final ObjectMapper objectMapper;
    private final ApiCaller apiCaller;

    public SavingsGoalClient(ObjectMapper objectMapper, ApiCaller apiCaller, @Value("${service.engine.api.url}") String apiUrl,
                         @Value("${service.engine.api.version}") String version) {
        this.objectMapper = objectMapper;
        this.apiCaller = apiCaller;
        this.baseUrl = apiUrl;
        this.version = version;
    }

    public CreateOrUpdateSavingsGoalResponseV2 create(SavingsGoalRequestV2 request, String accountUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version, ACCOUNT, accountUid,
                        SAVINGS_GOALS)
                .build());
        String responseBody = this.apiCaller.putResource(url, objectMapper.writeValueAsString(request));
        return objectMapper.readValue(responseBody, CreateOrUpdateSavingsGoalResponseV2.class);
    }

    public SavingsGoalV2 get(String accountUid, String savingsGoalUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version, ACCOUNT, accountUid,
                        SAVINGS_GOALS, savingsGoalUid)
                .build());
        String responseBody = this.apiCaller.getResource(url);
        return objectMapper.readValue(responseBody, SavingsGoalV2.class);
    }

    public SavingsGoalTransferResponseV2 addMoney(String accountUid, String savingsGoalUid, TopUpRequestV2 topUpRequest, String transferUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        String url = String.valueOf(UriComponentsBuilder.fromUriString(baseUrl)
                .pathSegment(version, ACCOUNT, accountUid,
                        SAVINGS_GOALS, savingsGoalUid,
                        ADD_MONEY, transferUid)
                .build());
        String responseBody = this.apiCaller.putResource(url, objectMapper.writeValueAsString(topUpRequest));
        return objectMapper.readValue(responseBody, SavingsGoalTransferResponseV2.class);
    }

}
