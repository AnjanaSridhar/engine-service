package engine.roundup.service;

import engine.roundup.client.SavingsGoalClient;
import engine.roundup.model.*;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class SavingsGoalService {
    private final SavingsGoalClient savingsGoalClient;

    public SavingsGoalService(SavingsGoalClient savingsGoalClient) {
        this.savingsGoalClient = savingsGoalClient;
    }

    public CreateOrUpdateSavingsGoalResponseV2 createSavingsGoal(SavingsGoalRequestV2 request, String accountUid) throws Exception {
        return savingsGoalClient.create(request, accountUid);
    }

    public SavingsGoalV2 getSavingsGoal(String accountId, String savingsGoalId) throws Exception {
        return savingsGoalClient.get(accountId, savingsGoalId);
    }

    public SavingsGoalsV2 getSavingsGoals(String accountId) throws Exception {
        return savingsGoalClient.getAll(accountId);
    }

    public Optional<String> addMoney(String accountId, String savingsGoalId, CurrencyAndAmount amount, String transferUid) throws Exception {
        var result = savingsGoalClient.addMoney(accountId, savingsGoalId, new TopUpRequestV2(amount), transferUid == null ? UUID.randomUUID().toString() : transferUid);
        return result.success() ? Optional.ofNullable(result.transferUid()) : Optional.of("");
    }

}
