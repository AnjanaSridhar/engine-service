package engine.roundup.service;

import engine.roundup.client.SavingsGoalClient;
import engine.roundup.exception.AuthenticationFailedException;
import engine.roundup.exception.BankServiceDownException;
import engine.roundup.model.CreateOrUpdateSavingsGoalResponseV2;
import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalV2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
                .thenReturn(response.savingsGoalUid());

        String result = savingsGoalService.createSavingsGoal(new SavingsGoalRequestV2("Holiday", "GBP"), "acc-1");

        ArgumentCaptor<SavingsGoalRequestV2> requestCaptor =
                ArgumentCaptor.forClass(SavingsGoalRequestV2.class);

        verify(savingsGoalClient).create(requestCaptor.capture(), any(String.class));

        assertEquals("goal-1", result);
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

        when(savingsGoalClient.getSavingsGoal("acc-1", "goal-1")).thenReturn(goal);

        SavingsGoalV2 result = savingsGoalService.getSavingsGoal("acc-1", "goal-1");

        assertEquals("goal-1", result.savingsGoalUid());
        assertEquals("Holiday", result.name());
        verify(savingsGoalClient).getSavingsGoal("acc-1", "goal-1");
    }
}