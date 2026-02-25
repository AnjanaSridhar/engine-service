package engine.roundup.service;

import engine.roundup.client.AccountClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.Account;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {
    private final AccountClient accountClient;

    public AccountService(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    public List<Account> getAccounts() throws Exception, AuthenticationFailedException, BankServiceDownException {
        return accountClient.getAccounts();
    }
}
