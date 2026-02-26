package engine.roundup.model;

public final class SavingsGoalResponse {
    public String getSavingsGoalUid() {
        return savingsGoalUid;
    }

    public boolean isStatus() {
        return status;
    }

    public String getName() {
        return name;
    }

    private final String savingsGoalUid;
    private final boolean status;
    private final String name;

    public SavingsGoalResponse(String savingsGoalUid, boolean status, String name) {
        this.savingsGoalUid = savingsGoalUid;
        this.status = status;
        this.name = name;
    }
}
