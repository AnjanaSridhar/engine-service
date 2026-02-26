package engine.roundup.model;

public record RoundUpExecutionResponse(String savingsGoalUid,
                                           String currency,
                                           int transferredMinorUnits) {
}
