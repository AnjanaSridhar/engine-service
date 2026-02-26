package engine.roundup.controller;

import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.Direction;
import engine.roundup.model.FeedItem;
import engine.roundup.service.FeedItemsService;
import engine.roundup.service.RoundUpService;
import engine.roundup.service.SavingsGoalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RoundUpController.class)
class RoundUpControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FeedItemsService feedItemsService;

    @MockBean
    private RoundUpService roundUpService;

    @MockBean
    private SavingsGoalService savingsGoalService;

    @Test
    void getRoundUpAmount_returns200AndBodyWithCurrencyAndMinorUnits() throws Exception {
        String accountUid = "acc-123";
        List<FeedItem> transactions = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT)
        );
        when(feedItemsService.getFeedItems(eq(accountUid), anyString(), anyString()))
                .thenReturn(transactions);
        when(roundUpService.calculateWeeklyRoundUp(transactions)).thenReturn(65);

        mockMvc.perform(get("/round-up/accounts/{accountUid}/amount", accountUid))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.currency").value("GBP"))
                .andExpect(jsonPath("$.minorUnits").value(65));

        verify(feedItemsService).getFeedItems(eq(accountUid), anyString(), anyString());
        verify(roundUpService).calculateWeeklyRoundUp(transactions);
    }

    @Test
    void getRoundUpAmount_withFromAndTo_passesRangeToService() throws Exception {
        String accountUid = "acc-456";
        when(feedItemsService.getFeedItems(anyString(), anyString(), anyString())).thenReturn(List.of());
        when(roundUpService.calculateWeeklyRoundUp(anyList())).thenReturn(0);

        mockMvc.perform(get("/round-up/accounts/{accountUid}/amount", accountUid)
                        .param("from", "2025-02-01T00:00:00Z")
                        .param("to", "2025-02-07T23:59:59Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("GBP"))
                .andExpect(jsonPath("$.minorUnits").value(0));

        verify(feedItemsService).getFeedItems(eq(accountUid), eq("2025-02-01T00:00:00Z"), eq("2025-02-07T23:59:59Z"));
    }

    @Test
    void getRoundUpAmount_emptyTransactions_returnsZeroMinorUnitsAndDefaultCurrency() throws Exception {
        String accountUid = "acc-empty";
        when(feedItemsService.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(List.of());
        when(roundUpService.calculateWeeklyRoundUp(List.of())).thenReturn(0);

        mockMvc.perform(get("/round-up/accounts/{accountUid}/amount", accountUid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency").value("GBP"))
                .andExpect(jsonPath("$.minorUnits").value(0));
    }

    @Test
    void executeRoundUp_whenRoundUpGreaterThanZero_callsAddMoneyAndReturns200() throws Exception {
        String accountUid = "acc-1";
        String savingsGoalUid = "goal-1";
        List<FeedItem> transactions = List.of(
                new FeedItem("tx1", new CurrencyAndAmount("GBP", 435), Direction.OUT)
        );
        when(feedItemsService.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(transactions);
        when(roundUpService.calculateWeeklyRoundUp(transactions)).thenReturn(158);

        mockMvc.perform(post("/round-up/accounts/{accountUid}/savings-goals/{savingsGoalUid}/execute", accountUid, savingsGoalUid))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.savingsGoalUid").value(savingsGoalUid))
                .andExpect(jsonPath("$.currency").value("GBP"))
                .andExpect(jsonPath("$.transferredMinorUnits").value(158));

        verify(savingsGoalService).addMoney(eq(accountUid), eq(savingsGoalUid), any(CurrencyAndAmount.class), eq(null));
    }

    @Test
    void executeRoundUp_whenRoundUpZero_doesNotCallAddMoney() throws Exception {
        String accountUid = "acc-2";
        String savingsGoalUid = "goal-2";
        when(feedItemsService.getFeedItems(eq(accountUid), anyString(), anyString())).thenReturn(List.of());
        when(roundUpService.calculateWeeklyRoundUp(List.of())).thenReturn(0);

        mockMvc.perform(post("/round-up/accounts/{accountUid}/savings-goals/{savingsGoalUid}/execute", accountUid, savingsGoalUid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transferredMinorUnits").value(0));

        verify(savingsGoalService, never()).addMoney(anyString(), anyString(), any(), any());
    }
}
