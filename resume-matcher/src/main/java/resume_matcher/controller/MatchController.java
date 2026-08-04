package resume_matcher.controller;

import resume_matcher.dto.MatchRequest;
import resume_matcher.service.MatchService;
import resume_matcher.service.GeminiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/match")
public class MatchController {

    private final MatchService matchService;
    private final GeminiService geminiService;

    public MatchController(MatchService matchService, GeminiService geminiService) {
        this.matchService = matchService;
        this.geminiService = geminiService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeMatch(@RequestBody MatchRequest request) {
        if (request.getResumeText() == null || request.getResumeText().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Resume text cannot be empty");
        }
        if (request.getJobDescription() == null || request.getJobDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Job description cannot be empty");
        }

        return ResponseEntity.ok(
                matchService.analyzeMatch(request.getResumeText(), request.getJobDescription())
        );
    }

    @PostMapping("/ai-analyze")
    public ResponseEntity<?> aiAnalyzeMatch(@RequestBody MatchRequest request) {
        if (request.getResumeText() == null || request.getResumeText().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Resume text cannot be empty");
        }
        if (request.getJobDescription() == null || request.getJobDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Job description cannot be empty");
        }

        String prompt = "You are a recruiter assistant. Compare this resume and job description. "
                + "Give a match score out of 100, list 3 key strengths, and list 3 key gaps.\n\n"
                + "RESUME:\n" + request.getResumeText() + "\n\n"
                + "JOB DESCRIPTION:\n" + request.getJobDescription();

        try {
            String aiResponse = geminiService.generateContent(prompt);
            return ResponseEntity.ok(java.util.Map.of("analysis", aiResponse));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("AI analysis failed: " + e.getMessage());
        }
    }
}