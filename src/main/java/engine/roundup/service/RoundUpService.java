package engine.roundup.service;

import engine.roundup.model.Direction;
import engine.roundup.model.FeedItem;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoundUpService {

    public int calculateWeeklyRoundUp(List<FeedItem> feedItems) {
        return feedItems.stream()
                .filter(item -> item.direction() == Direction.OUT)
                .mapToInt(item -> getTransferAmount(item.amount().minorUnits()))
                .sum();
    }

    int getTransferAmount(int amountMinorUnits) {
        return getNextRoundedValue(amountMinorUnits) - amountMinorUnits;
    }

    private int getNextRoundedValue(int amountMinorUnits) {
        return ((amountMinorUnits + 99) / 100) * 100;
    }
}
