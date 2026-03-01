package com.sanjay.multibank.service;

import com.sanjay.multibank.enums.Interval;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class IntervalTest {

    @ParameterizedTest(name = "label ''{0}'' should resolve to {1}")
    @CsvSource({
            "1s,  S1",
            "5s,  S5",
            "1m,  M1",
            "5m,  M5",
            "15m, M15",
            "1h,  H1",
    })
    void fromLabelResolvesCorrectly(String label, String name) {
        Optional<Interval> result = Interval.fromLabel(label);
        assertThat(result).isPresent();
        assertThat(result.get().name()).isEqualTo(name);
    }

    @Test
    @DisplayName("Unknown label returns empty Optional")
    void unknownLabel() {
        assertThat(Interval.fromLabel("99x")).isEmpty();
    }

    @Test
    @DisplayName("1m bucket aligns to 60s boundaries")
    void m1BucketAlignment() {
        // ts = 1_620_000_045 sec  → bucket = 1_620_000_000
        long tsMs = 1_620_000_045_000L;
        long bucket = Interval.M1.bucketSeconds(tsMs);
        assertThat(bucket).isEqualTo(1_620_000_000L);
        assertThat(bucket % 60).isZero();
    }

    @Test
    @DisplayName("1s bucket == second of event")
    void s1BucketAlignment() {
        long tsMs = 1_620_000_045_750L; // 750ms into second 45
        long bucket = Interval.S1.bucketSeconds(tsMs);
        assertThat(bucket).isEqualTo(1_620_000_045L);
    }

    @Test
    @DisplayName("1h bucket aligns to hour boundaries")
    void h1BucketAlignment() {
        // 2021-05-03T00:30:00 UTC → bucket = 2021-05-03T00:00:00 UTC = 1_620_000_000L
        long tsMs = 1_620_001_800_000L; // 30 minutes into the hour
        long bucket = Interval.H1.bucketSeconds(tsMs);
        assertThat(bucket % 3600).isZero();
    }
}
