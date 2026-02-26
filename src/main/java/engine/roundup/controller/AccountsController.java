package engine.roundup.controller;

import engine.roundup.model.*;
import engine.roundup.service.AccountService;
import engine.roundup.service.FeedItemsService;
import org.springframework.web.bind.annotation.*;

import static engine.roundup.utils.DateUtil.getToday;
import static engine.roundup.utils.DateUtil.getTodayMinusDays;

@RestController
@RequestMapping("/accounts")
public class AccountsController {
    private final AccountService accountService;
    private final FeedItemsService feedItemsService;

    public AccountsController(AccountService accountService,
                              FeedItemsService feedItemsService) {
        this.feedItemsService = feedItemsService;
        this.accountService = accountService;
    }

    /**
     * Get all accounts
     */
    @GetMapping("/")
    public AccountsResponse getRoundUpAmount() throws Exception {
        return new AccountsResponse(accountService.getAccounts());
    }

    /**
     * Get all feed items from today to 1 week in the past
     */
    @GetMapping("/{accountUid}/feedItems/")
    public FeedItemsResponse getFeedItems(@PathVariable("accountUid") String accountUid) throws Exception {
        return new FeedItemsResponse("", feedItemsService.getFeedItems(accountUid, getTodayMinusDays(7), getToday()));
    }
}
