package engine.roundup.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SavingsGoalV2(String savingsGoalUid,
                            String name,
                            CurrencyAndAmount target,
                            CurrencyAndAmount totalSaved,
                            int savedPercentage,
                            String state) {
}
