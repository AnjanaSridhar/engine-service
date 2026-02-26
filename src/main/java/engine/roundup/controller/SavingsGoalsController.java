package engine.roundup.controller;


import engine.roundup.model.SavingsGoalRequestV2;
import engine.roundup.model.SavingsGoalResponse;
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
     * Get Savings goal for a given id
     */
    @GetMapping("/{accountUid}/savings-goals/{savingsGoalsUid}")
    public SavingsGoalResponse getSavingsGoals(@PathVariable("accountUid") String accountUid,
                                            @PathVariable("savingsGoalsUid") String savingsGoalsUid) throws Exception {
        var response = savingsGoalService.getSavingsGoal(accountUid, savingsGoalsUid);
        return new SavingsGoalResponse(response.savingsGoalUid(), true, response.name());
    }

    /**
    * Create a Savings goal
    * */
    @PostMapping(value = "/{accountUid}/savings-goals/")
    public SavingsGoalResponse createSavingsGoal(@PathVariable("accountUid") String accountUid,
                                               @RequestBody SavingsGoalRequestV2 request) throws Exception {
        var response = savingsGoalService.createSavingsGoal(request, accountUid);
        return new SavingsGoalResponse(response.savingsGoalUid(), response.success(), request.name());
    }
}
