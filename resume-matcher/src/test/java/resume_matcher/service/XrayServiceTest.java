package resume_matcher.service;

import org.junit.jupiter.api.Test;
import resume_matcher.dto.XrayReport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class XrayServiceTest {

    private static final String RESUME = "Built REST APIs with Spring\nBoot. Skills: JavaScript, Docker";

    private static String item(String status, String evidence) {
        return "{\"requirement\":\"r\",\"status\":\"" + status + "\",\"evidence\":\""
                + evidence + "\",\"tip\":\"t\"}";
    }

    private static XrayReport parse(String... items) {
        return XrayService.parse("{\"requirements\":[" + String.join(",", items) + "]}", RESUME);
    }

    @Test
    void keepsQuotesFoundAcrossLineBreaks() {
        XrayReport report = parse(item("PROVEN", "rest apis with Spring Boot"));
        assertEquals("PROVEN", report.requirements().get(0).status());
        assertEquals(100, report.coverage());
    }

    @Test
    void rejectsInventedQuotes() {
        XrayReport report = parse(item("PROVEN", "Deployed on Kubernetes"));
        assertEquals("MISSING", report.requirements().get(0).status());
        assertEquals("", report.requirements().get(0).evidence());
        assertEquals(0, report.coverage());
    }

    @Test
    void javaIsNotProvenByJavaScript() {
        assertEquals("MISSING", parse(item("PROVEN", "Java")).requirements().get(0).status());
    }

    @Test
    void calculatesCoverageOnTheServer() {
        XrayReport report = parse(
                item("PROVEN", "REST APIs"), item("PARTIAL", "Docker"), item("MISSING", ""));
        assertEquals(50, report.coverage());
    }

    @Test
    void rejectsEmptyReport() {
        assertThrows(IllegalStateException.class, () -> parse());
    }
}
