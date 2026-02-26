package engine.roundup.service;

import engine.roundup.client.SavingsGoalClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalV2;
import engine.roundup.model.TopUpRequestV2;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SavingsGoalService {
    private final SavingsGoalClient savingsGoalClient;

    public SavingsGoalService(SavingsGoalClient savingsGoalClient) {
        this.savingsGoalClient = savingsGoalClient;
    }

    public Optional<String> createSavingsGoal(SavingsGoalRequestV2 request, String accountUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        var result = savingsGoalClient.create(request, accountUid);
        return result.success() ? Optional.ofNullable(result.savingsGoalUid()) : Optional.of("");
    }

    public SavingsGoalV2 getSavingsGoal(String accountId, String savingsGoalId) throws Exception, AuthenticationFailedException, BankServiceDownException {
        return savingsGoalClient.get(accountId, savingsGoalId);
    }

    public Optional<String> addMoney(String accountId, String savingsGoalId, CurrencyAndAmount amount, String transferUid) throws Exception, AuthenticationFailedException, BankServiceDownException {
        var result = savingsGoalClient.addMoney(accountId, savingsGoalId, new TopUpRequestV2(amount), transferUid);
        return result.success() ? Optional.ofNullable(result.transferUid()) : Optional.of("");
    }

}
