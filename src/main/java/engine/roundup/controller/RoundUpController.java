package engine.roundup.controller;

import java.util.List;

import engine.roundup.model.*;
import engine.roundup.service.FeedItemsService;
import engine.roundup.service.RoundUpService;
import engine.roundup.service.SavingsGoalService;
import org.springframework.web.bind.annotation.*;

import static engine.roundup.utils.DateUtil.getToday;
import static engine.roundup.utils.DateUtil.getTodayMinusDays;

@RestController
@RequestMapping("/round-up/accounts")
public class RoundUpController {

    private final FeedItemsService feedItemsService;
    private final RoundUpService roundUpService;
    private final SavingsGoalService savingsGoalService;

    public RoundUpController(FeedItemsService feedItemsService,
                             RoundUpService roundUpService,
                             SavingsGoalService savingsGoalService) {
        this.feedItemsService = feedItemsService;
        this.roundUpService = roundUpService;
        this.savingsGoalService = savingsGoalService;
    }

    /**
     * Get the total roundup amount (in minor units) for the last 7 days of transactions.
     */
    @GetMapping("/{accountUid}/amount")
    public RoundUpAmountResponse getRoundUpAmount(@PathVariable("accountUid") String accountUid) throws Exception {
        String today = getToday();
        String aWeekBack = getTodayMinusDays(7);
        List<FeedItem> transactions = feedItemsService.getFeedItems(accountUid, aWeekBack, today);

        int totalMinorUnits = roundUpService.calculateWeeklyRoundUp(transactions);
        String currency = transactions.isEmpty()
                ? "GBP"
                : transactions.getFirst().amount().currency();

        return new RoundUpAmountResponse(currency, totalMinorUnits);
    }

    /**
     * Calculate the weekly roundup and transfer it into the provided savings goal.
     */
    @PostMapping("/{accountUid}/savings-goal/{savingsGoalUid}/execute")
    public RoundUpExecutionResponse executeRoundUp(@PathVariable("accountUid") String accountUid,
                                                   @PathVariable("savingsGoalUid") String savingsGoalUid,
                                                   @RequestParam(required = false) String transferUid) throws Exception {
        String today = getToday();
        String aWeekBack = getTodayMinusDays(7);
        List<FeedItem> transactions = feedItemsService.getFeedItems(accountUid, aWeekBack, today);

        int totalMinorUnits = roundUpService.calculateWeeklyRoundUp(transactions);
        String currency = transactions.isEmpty()
                ? "GBP"
                : transactions.getFirst().amount().currency();

        if (totalMinorUnits > 0) {
            CurrencyAndAmount amount = new CurrencyAndAmount(currency, totalMinorUnits);
            savingsGoalService.addMoney(accountUid, savingsGoalUid, amount, transferUid);
        }

        return new RoundUpExecutionResponse(savingsGoalUid, currency, totalMinorUnits);
    }

    /**
     * View the current state of a savings goal.
     */
    @GetMapping("/{accountUid}/savings-goals/")
    public SavingsGoalV2 getSavingsGoal(@PathVariable("accountUid") String accountUid,
                                        @RequestParam(required = false) String savingsGoalUid) throws Exception {
        return savingsGoalService.getSavingsGoal(accountUid, savingsGoalUid);
    }
}
