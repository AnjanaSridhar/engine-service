package engine.roundup.service;

import engine.roundup.client.AccountClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.Account;
import engine.roundup.model.AccountsResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccountServiceTest {
    private AccountClient accountClient;
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountClient = mock(AccountClient.class);
        accountService = new AccountService(accountClient);
    }

    @Test
    void getAccounts_returnsAccountsFromClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        List<Account> accounts = List.of(
                new Account("id1", "category1", "PRIMARY", "GBP"),
                new Account("id2", "category2", "SECONDARY", "EUR")
        );
        when(accountClient.getAccounts()).thenReturn(new AccountsResponse(accounts).accounts());

        List<Account> result = accountService.getAccounts();

        assertEquals(2, result.size());
        assertEquals("id1", result.getFirst().accountUid());
        assertEquals("GBP", result.getFirst().currency());
        verify(accountClient).getAccounts();
    }

    @Test
    void getAccounts_propagatesExceptionsFromClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        when(accountClient.getAccounts()).thenThrow(new RuntimeException("we're down"));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> accountService.getAccounts());
        assertEquals("we're down", ex.getMessage());
    }
}