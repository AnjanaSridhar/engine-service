package engine.roundup.controller;


import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalResponse;
import engine.roundup.model.SavingsGoalV2;
import engine.roundup.model.SavingsGoalsV2;
import engine.roundup.service.SavingsGoalService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
public class SavingsGoalsController {
    private final SavingsGoalService savingsGoalService;

    public SavingsGoalsController(SavingsGoalService savingsGoalService) {
        this.savingsGoalService = savingsGoalService;
    }

    /**
    * Create a Savings goal
    * */
    @PostMapping(value = "/{accountUid}/savings-goals")
    public SavingsGoalResponse createSavingsGoal(@PathVariable("accountUid") String accountUid,
                                               @RequestBody SavingsGoalRequestV2 request) throws Exception {
        var response = savingsGoalService.createSavingsGoal(request, accountUid);
        return new SavingsGoalResponse(response.savingsGoalUid(), response.success(), request.name());
    }

    /**
     * View the current state of a savings goal.
     */
    @GetMapping("/{accountUid}/savings-goals/{savingsGoalUid}")
    public SavingsGoalV2 getSavingsGoal(@PathVariable("accountUid") String accountUid,
                                        @PathVariable("savingsGoalUid") String savingsGoalUid) throws Exception {
        return savingsGoalService.getSavingsGoal(accountUid, savingsGoalUid);
    }

    /**
     * View all savings goal.
     */
    @GetMapping("/{accountUid}/savings-goals")
    public SavingsGoalsV2 getSavingsGoals(@PathVariable("accountUid") String accountUid) throws Exception {
        return savingsGoalService.getSavingsGoals(accountUid);
    }
}
