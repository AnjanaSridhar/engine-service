package engine.roundup.service;

import engine.roundup.client.SavingsGoalClient;
import engine.roundup.client.SavingsGoalTransferResponseV2;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SavingsGoalServiceTest {

    private SavingsGoalClient savingsGoalClient;
    private SavingsGoalService savingsGoalService;

    @BeforeEach
    void setUp() {
        savingsGoalClient = mock(SavingsGoalClient.class);
        savingsGoalService = new SavingsGoalService(savingsGoalClient);
    }

    @Test
    void createSavingsGoal_buildsRequestAndDelegatesToClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        CreateOrUpdateSavingsGoalResponseV2 response =
                new CreateOrUpdateSavingsGoalResponseV2("goal-1", true);

        when(savingsGoalClient.create(any(SavingsGoalRequestV2.class), any(String.class)))
                .thenReturn(new CreateOrUpdateSavingsGoalResponseV2(response.savingsGoalUid(), true));

        Optional<String> result = savingsGoalService.createSavingsGoal(new SavingsGoalRequestV2("Holiday", "GBP"), "acc-1");

        ArgumentCaptor<SavingsGoalRequestV2> requestCaptor =
                ArgumentCaptor.forClass(SavingsGoalRequestV2.class);

        verify(savingsGoalClient).create(requestCaptor.capture(), any(String.class));

        assertTrue(result.isPresent());
        assertEquals("goal-1", result.get());
        assertEquals("Holiday", requestCaptor.getValue().name());
        assertEquals("GBP", requestCaptor.getValue().currency());
    }

    @Test
    void createSavingsGoal_propagatesExceptionsFromClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        when(savingsGoalClient.create(any(SavingsGoalRequestV2.class), any(String.class)))
                .thenThrow(new RuntimeException("client-error"));

        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> savingsGoalService.createSavingsGoal(new SavingsGoalRequestV2("Holiday", "GBP"), "acc-1")
        );

        assertEquals("client-error", ex.getMessage());
    }

    @Test
    void getSavingsGoal_delegatesToClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        SavingsGoalV2 goal = new SavingsGoalV2(
                "goal-1",
                "Holiday",
                new CurrencyAndAmount("GBP", 10000),
                new CurrencyAndAmount("GBP", 2000),
                20,
                "ACTIVE"
        );

        when(savingsGoalClient.get("acc-1", "goal-1")).thenReturn(goal);

        SavingsGoalV2 result = savingsGoalService.getSavingsGoal("acc-1", "goal-1");

        assertEquals("goal-1", result.savingsGoalUid());
        assertEquals("Holiday", result.name());
        verify(savingsGoalClient).get("acc-1", "goal-1");
    }

    @Test
    void addMoney_buildsTopUpRequestAndDelegatesToClient() throws Exception, AuthenticationFailedException, BankServiceDownException {
        CurrencyAndAmount amount = new CurrencyAndAmount("GBP", 158);
        when(savingsGoalClient.addMoney(any(String.class), any(String.class), any(TopUpRequestV2.class), any(String.class)))
                .thenReturn(new SavingsGoalTransferResponseV2("transfer-uid", true));

        Optional<String> result = savingsGoalService.addMoney("acc-1", "goal-1", amount, UUID.randomUUID().toString());

        ArgumentCaptor<String> accountCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> goalCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> transferUidCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<TopUpRequestV2> requestCaptor = ArgumentCaptor.forClass(TopUpRequestV2.class);

        verify(savingsGoalClient).addMoney(
                accountCaptor.capture(),
                goalCaptor.capture(),
                requestCaptor.capture(),
                transferUidCaptor.capture()
        );

        assertTrue(result.isPresent());
        assertEquals("transfer-uid", result.get());
        assertEquals("acc-1", accountCaptor.getValue());
        assertEquals("goal-1", goalCaptor.getValue());
        assertNotNull(transferUidCaptor.getValue());
        assertEquals(amount, requestCaptor.getValue().amount());
    }
}