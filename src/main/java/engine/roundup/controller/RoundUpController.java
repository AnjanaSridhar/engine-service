package engine.roundup.controller;

import engine.roundup.model.CurrencyAndAmount;
import engine.roundup.model.FeedItem;
import engine.roundup.model.RoundUpAmountResponse;
import engine.roundup.model.RoundUpExecutionResponse;
import engine.roundup.service.FeedItemsService;
import engine.roundup.service.RoundUpService;
import engine.roundup.service.SavingsGoalService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static engine.roundup.utils.DateUtil.getDefaultDateRange;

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
     * Get the total round-up amount (in minor units) for transactions in a date range.
     * If both from and to are provided, that range is used. otherwise
     * the last 7 days from today are used.
     *
     * @param accountUid account UID
     * @param from        optional start of range, e.g. 2025-02-19T00:00:00Z
     * @param to          optional end of range
     */
    @GetMapping("/{accountUid}/amount")
    public RoundUpAmountResponse getRoundUpAmount(@PathVariable("accountUid") String accountUid,
                                                  @RequestParam(required = false) String from,
                                                  @RequestParam(required = false) String to) throws Exception {
        var range = getDefaultDateRange(from, to);
        List<FeedItem> transactions = feedItemsService.getFeedItems(accountUid, range.start(), range.end());

        int totalMinorUnits = roundUpService.calculateWeeklyRoundUp(transactions);
        String currency = transactions.isEmpty()
                ? "GBP"
                : transactions.getFirst().amount().currency();

        return new RoundUpAmountResponse(currency, totalMinorUnits);
    }

    /**
     * Calculate the round-up for transactions in a date range and transfer it into the given savings goal.
     * If both from and to are provided, that range is used. otherwise the last 7 days are used.
     *
     * @param from optional start of range, ignored unless to is also provided
     * @param to   optional end of range, ignored unless from is also provided
     */
    @PostMapping("/{accountUid}/savings-goals/{savingsGoalUid}/execute")
    public RoundUpExecutionResponse executeRoundUp(@PathVariable("accountUid") String accountUid,
                                                   @PathVariable("savingsGoalUid") String savingsGoalUid,
                                                   @RequestParam(required = false) String transferUid,
                                                   @RequestParam(required = false) String from,
                                                   @RequestParam(required = false) String to) throws Exception {
        var range = getDefaultDateRange(from, to);
        List<FeedItem> transactions = feedItemsService.getFeedItems(accountUid, range.start(), range.end());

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
}
