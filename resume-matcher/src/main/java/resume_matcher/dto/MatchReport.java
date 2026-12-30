package resume_matcher.dto;

import java.util.List;

public record MatchReport(int score, String summary, List<Point> strengths,
                          List<Point> gaps, List<String> fixes) {

    public record Point(String title, String detail) {}
}