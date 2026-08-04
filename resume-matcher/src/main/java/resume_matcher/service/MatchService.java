package resume_matcher.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MatchService {

    private static final List<String> SKILL_KEYWORDS = List.of(
            "java", "spring boot", "spring", "python", "javascript", "typescript",
            "react", "react.js", "next.js", "node.js", "express.js", "angular",
            "html", "css", "tailwind", "sql", "mysql", "postgresql", "mongodb",
            "firebase", "aws", "azure", "docker", "kubernetes", "git", "github",
            "rest api", "restful", "microservices", "data structures", "algorithms",
            "oop", "object-oriented", "hibernate", "jpa", "maven", "gradle",
            "junit", "testing", "ci/cd", "agile", "scrum"
    );

    public Map<String, Object> analyzeMatch(String resumeText, String jobDescription) {
        String resumeLower = resumeText.toLowerCase();
        String jdLower = jobDescription.toLowerCase();

        Set<String> jdSkills = new LinkedHashSet<>();
        Set<String> matchedSkills = new LinkedHashSet<>();
        Set<String> missingSkills = new LinkedHashSet<>();

        for (String skill : SKILL_KEYWORDS) {
            boolean inJD = jdLower.contains(skill);
            boolean inResume = resumeLower.contains(skill);

            if (inJD) {
                jdSkills.add(skill);
                if (inResume) {
                    matchedSkills.add(skill);
                } else {
                    missingSkills.add(skill);
                }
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
}