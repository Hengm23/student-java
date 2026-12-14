package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StringAnalyticsTest {

    @Test
    void testProcess() {
        StringAnalytics analytics = new StringAnalytics();

        List<String> strings = new ArrayList<>(
                List.of("java", "", "git", "maven", "api")
        );

        List<String> copy = new ArrayList<>(strings);

        List<String> result = analytics.process(strings);

        assertEquals(
                List.of("API", "GIT", "JAVA", "MAVEN"),
                result
        );

        assertEquals(copy, strings);
    }
}