package resume_matcher.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import resume_matcher.dto.MatchRequest;
import resume_matcher.service.AiRateLimiter;
import resume_matcher.service.GeminiService;
import resume_matcher.service.MatchService;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/match")
public class MatchController {

    private static final Logger log = LoggerFactory.getLogger(MatchController.class);
    private static final int MAX_CHARS = 20_000;

    private final MatchService matchService;
    private final GeminiService geminiService;
    private final AiRateLimiter rateLimiter;

    public MatchController(MatchService matchService, GeminiService geminiService,
                           AiRateLimiter rateLimiter) {
        this.matchService = matchService;
        this.geminiService = geminiService;
        this.rateLimiter = rateLimiter;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeMatch(@RequestBody MatchRequest request) {
        String problem = validate(request);
        if (problem != null) {
            return ResponseEntity.badRequest().body(problem);
        }
        return ResponseEntity.ok(
                matchService.analyzeMatch(request.getResumeText(), request.getJobDescription()));
    }

    @PostMapping("/ai-analyze")
    public ResponseEntity<?> aiAnalyzeMatch(@RequestBody MatchRequest request, Principal principal) {
        String problem = validate(request);
        if (problem != null) {
            return ResponseEntity.badRequest().body(problem);
        }
        if (!rateLimiter.tryAcquire(principal.getName())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("You've reached the hourly AI limit. Please try again later.");
        }

        String prompt = "You are a recruiter assistant. Compare this resume and job description. "
                + "Give a match score out of 100, list 3 key strengths, and list 3 key gaps.\n\n"
                + "RESUME:\n" + request.getResumeText() + "\n\n"
                + "JOB DESCRIPTION:\n" + request.getJobDescription();

        try {
            return ResponseEntity.ok(Map.of("analysis", geminiService.generateContent(prompt)));
        } catch (Exception e) {
            log.error("Gemini call failed", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("AI analysis is unavailable right now. Please try again.");
        }
    }

    private static String validate(MatchRequest request) {
        String resume = request.getResumeText();
        String jd = request.getJobDescription();
        if (resume == null || resume.isBlank()) return "Resume text cannot be empty";
        if (jd == null || jd.isBlank()) return "Job description cannot be empty";
        if (resume.length() > MAX_CHARS || jd.length() > MAX_CHARS) {
            return "Text is too long. Keep each box under 20,000 characters.";
        }
        return null;
    }
}