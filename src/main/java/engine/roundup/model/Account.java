package engine.roundup.model;

public record Account(
        String accountUid,
        String defaultCategory,
        String accountType,
        String currency
) {}