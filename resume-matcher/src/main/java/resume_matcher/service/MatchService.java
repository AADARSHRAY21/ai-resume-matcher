package resume_matcher.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
public class MatchService {

    // terms: words that mean the skill. evidence: words in a resume that also prove it.
    private record Skill(String name, List<String> terms, List<String> evidence) {
        static Skill of(String... terms) {
            return new Skill(terms[0], List.of(terms), List.of());
        }

        Skill provenBy(String... words) {
            return new Skill(name, terms, List.of(words));
        }
    }

    private static final List<Skill> SKILLS = List.of(
            Skill.of("java"),
            Skill.of("spring boot", "springboot", "spring-boot"),
            Skill.of("spring").provenBy("springboot"),
            Skill.of("python"),
            Skill.of("javascript"),
            Skill.of("typescript"),
            Skill.of("react", "react.js", "reactjs"),
            Skill.of("next.js", "nextjs"),
            Skill.of("node.js", "nodejs"),
            Skill.of("express.js", "expressjs").provenBy("express"),
            Skill.of("angular", "angularjs"),
            Skill.of("html", "html5"),
            Skill.of("css", "css3"),
            Skill.of("tailwind", "tailwindcss"),
            Skill.of("sql").provenBy("mysql", "postgresql", "postgres"),
            Skill.of("mysql"),
            Skill.of("postgresql", "postgres"),
            Skill.of("mongodb", "mongo db"),
            Skill.of("firebase"),
            Skill.of("aws", "amazon web services"),
            Skill.of("azure"),
            Skill.of("docker"),
            Skill.of("kubernetes", "k8s"),
            Skill.of("git").provenBy("github", "gitlab"),
            Skill.of("github"),
            Skill.of("rest api", "restful", "rest-api"),
            Skill.of("microservices", "microservice"),
            Skill.of("data structures", "data structure"),
            Skill.of("algorithms", "algorithm"),
            Skill.of("oop", "object-oriented", "object oriented"),
            Skill.of("hibernate"),
            Skill.of("jpa"),
            Skill.of("maven"),
            Skill.of("gradle"),
            Skill.of("junit"),
            Skill.of("testing").provenBy("junit"),
            Skill.of("ci/cd", "ci-cd"),
            Skill.of("agile"),
            Skill.of("scrum")
    );

    public Map<String, Object> analyzeMatch(String resumeText, String jobDescription) {
        String resume = normalize(resumeText);
        String jd = normalize(jobDescription);
        // "Spring Boot" in a job post should not also count as a separate "spring" skill
        String jdWithoutBoot = jd.replaceAll("spring[ -]?boot", " ");

        Set<String> jdSkills = new LinkedHashSet<>();
        Set<String> matchedSkills = new LinkedHashSet<>();
        Set<String> missingSkills = new LinkedHashSet<>();

        for (Skill skill : SKILLS) {
            String jdText = skill.name().equals("spring") ? jdWithoutBoot : jd;
            if (!containsAny(jdText, skill.terms())) {
                continue;
            }
            jdSkills.add(skill.name());
            if (containsAny(resume, skill.terms()) || containsAny(resume, skill.evidence())) {
                matchedSkills.add(skill.name());
            } else {
                missingSkills.add(skill.name());
            }
        }

        double matchPercentage = jdSkills.isEmpty()
                ? 0.0
                : (matchedSkills.size() * 100.0) / jdSkills.size();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jdSkillsFound", jdSkills);
        result.put("matchedSkills", matchedSkills);
        result.put("missingSkills", missingSkills);
        result.put("matchPercentage", Math.round(matchPercentage * 100.0) / 100.0);

        return result;
    }

    private static String normalize(String text) {
        // PDF text often breaks a phrase across lines
        return text.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }

    // Whole words only (optional plural "s"), so "java" does not match "javascript"
    private static boolean containsAny(String text, List<String> terms) {
        return terms.stream().anyMatch(term -> Pattern
                .compile("(?<![a-z0-9])" + Pattern.quote(term) + "s?(?![a-z0-9])")
                .matcher(text)
                .find());
    }
}