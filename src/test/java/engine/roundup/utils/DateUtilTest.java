package engine.roundup.utils;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DateUtilTest {

    @Test
    void getDefaultDateRange_whenBothNull_returnsDefaultRangeWithStartBeforeEnd() {
        DateUtil.DateRange range = DateUtil.getDefaultDateRange(null, null);

        assertThat(range.start()).isNotNull();
        assertThat(range.end()).isNotNull();
        assertThat(range.start().compareTo(range.end())).isLessThanOrEqualTo(0);
    }

    @Test
    void getDefaultDateRange_whenFromNullToSet_returnsDefaultRange() {
        DateUtil.DateRange range = DateUtil.getDefaultDateRange(null, "2025-02-07T23:59:59Z");

        assertThat(range.start()).isNotNull();
        assertThat(range.end()).isNotNull();
    }

    @Test
    void getDefaultDateRange_whenFromSetToNull_returnsDefaultRange() {
        DateUtil.DateRange range = DateUtil.getDefaultDateRange("2025-02-01T00:00:00Z", null);

        assertThat(range.start()).isNotNull();
        assertThat(range.end()).isNotNull();
    }

    @Test
    void getDefaultDateRange_whenBothBlank_returnsDefaultRange() {
        DateUtil.DateRange range = DateUtil.getDefaultDateRange("", "  ");

        assertThat(range.start()).isNotNull();
        assertThat(range.end()).isNotNull();
    }

    @Test
    void getDefaultDateRange_whenBothProvided_returnsThatRange() {
        String from = "2025-02-01T00:00:00Z";
        String to = "2025-02-07T23:59:59Z";

        DateUtil.DateRange range = DateUtil.getDefaultDateRange(from, to);

        assertThat(range.start()).isEqualTo(from);
        assertThat(range.end()).isEqualTo(to);
    }

    @Test
    void getDefaultDateRange_whenBothProvidedWithWhitespace_trimsAndReturnsRange() {
        DateUtil.DateRange range = DateUtil.getDefaultDateRange("  2025-02-01T00:00:00Z  ", "  2025-02-07T23:59:59Z  ");

        assertThat(range.start()).isEqualTo("2025-02-01T00:00:00Z");
        assertThat(range.end()).isEqualTo("2025-02-07T23:59:59Z");
    }

    @Test
    void getDefaultDateRange_whenFromAfterTo_throwsIllegalArgumentException() {
        String from = "2025-02-07T23:59:59Z";
        String to = "2025-02-01T00:00:00Z";

        assertThatThrownBy(() -> DateUtil.getDefaultDateRange(from, to))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("'from' must be before or equal to 'to'");
    }

    @Test
    void getDefaultDateRange_whenFromEqualsTo_returnsRange() {
        String same = "2025-02-04T12:00:00Z";
        DateUtil.DateRange range = DateUtil.getDefaultDateRange(same, same);

        assertThat(range.start()).isEqualTo(same);
        assertThat(range.end()).isEqualTo(same);
    }
}
