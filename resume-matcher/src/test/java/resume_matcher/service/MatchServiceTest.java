package resume_matcher.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class MatchServiceTest {

    private final MatchService service = new MatchService();

    @Test
    void javaDoesNotMatchJavascript() {
        var result = service.analyzeMatch("JavaScript developer", "Java developer");
        assertThat(result.get("missingSkills")).isEqualTo(Set.of("java"));
    }

    @Test
    void gitDoesNotMatchDigital() {
        var result = service.analyzeMatch("Digital marketing", "Git");
        assertThat(result.get("missingSkills")).isEqualTo(Set.of("git"));
    }

    @Test
    void pluralsAndAliasesMatch() {
        var result = service.analyzeMatch("Built REST APIs in ReactJS", "REST API, React");
        assertThat(result.get("matchPercentage")).isEqualTo(100.0);
    }

    @Test
    void postgresProvesSql() {
        var result = service.analyzeMatch("PostgreSQL", "SQL");
        assertThat(result.get("matchPercentage")).isEqualTo(100.0);
    }

    @Test
    void springBootCountsOnce() {
        var result = service.analyzeMatch("Spring Boot", "Spring Boot");
        assertThat(result.get("jdSkillsFound")).isEqualTo(Set.of("spring boot"));
    }
}