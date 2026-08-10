package resume_matcher.model;

public class MatchResult {
    private double matchScore;
    private String[] matchedSkills;
    private String[] missingSkills;

    public MatchResult() {}

    public MatchResult(double matchScore, String[] matchedSkills, String[] missingSkills) {
        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
    }

    public double getMatchScore() { return matchScore; }
    public void setMatchScore(double matchScore) { this.matchScore = matchScore; }

    public String[] getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(String[] matchedSkills) { this.matchedSkills = matchedSkills; }

    public String[] getMissingSkills() { return missingSkills; }
    public void setMissingSkills(String[] missingSkills) { this.missingSkills = missingSkills; }
}