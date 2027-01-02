package resume_matcher.dto;

import java.util.List;

public record XrayReport(int coverage, List<Requirement> requirements) {

    /** status is PROVEN, PARTIAL or MISSING. evidence is copied from the resume. */
    public record Requirement(String requirement, String status, String evidence, String tip) {}
}
