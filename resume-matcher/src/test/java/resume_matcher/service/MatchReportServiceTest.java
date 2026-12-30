package resume_matcher.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MatchReportServiceTest {

    @Test
    void keepsScoreBetweenZeroAndHundred() {
        String json = """
                {"score":140,"summary":"ok","strengths":[],"gaps":[],"fixes":[]}
                """;
        assertEquals(100, MatchReportService.parse(json).score());
    }

    @Test
    void rejectsIncompleteReport() {
        assertThrows(RuntimeException.class,
                () -> MatchReportService.parse("{\"score\":50}"));
    }
}