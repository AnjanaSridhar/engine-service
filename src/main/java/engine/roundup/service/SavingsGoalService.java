package engine.roundup.service;

import engine.roundup.client.SavingsGoalClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalV2;
import org.springframework.stereotype.Service;

@Service
public class SavingsGoalService {
    private final SavingsGoalClient savingsGoalClient;

    public SavingsGoalService(SavingsGoalClient savingsGoalClient) {
        this.savingsGoalClient = savingsGoalClient;
    }

    public String createSavingsGoal(SavingsGoalRequestV2 request, String accountUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        return savingsGoalClient.create(request, accountUid);
    }

    public SavingsGoalV2 getSavingsGoal(String accountId, String savingsGoalId) throws Exception, AuthenticationFailedException, BankServiceDownException {
        return savingsGoalClient.getSavingsGoal(accountId, savingsGoalId);
    }
}
