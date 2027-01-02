package resume_matcher.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import resume_matcher.dto.MatchRequest;
import resume_matcher.service.AiRateLimiter;
import resume_matcher.service.MatchReportService;
import resume_matcher.service.MatchService;
import resume_matcher.service.XrayService;

import java.security.Principal;

@RestController
@RequestMapping("/match")
public class MatchController {

    private static final Logger log = LoggerFactory.getLogger(MatchController.class);
    private static final int MAX_CHARS = 20_000;

    private final MatchService matchService;
    private final MatchReportService reportService;
    private final AiRateLimiter rateLimiter;
    private final XrayService xrayService;

    public MatchController(MatchService matchService, MatchReportService reportService,
                           AiRateLimiter rateLimiter, XrayService xrayService) {
        this.matchService = matchService;
        this.reportService = reportService;
        this.rateLimiter = rateLimiter;
        this.xrayService = xrayService;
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

        try {
            return ResponseEntity.ok(
                    reportService.analyze(request.getResumeText(), request.getJobDescription()));
        } catch (Exception e) {
            log.error("AI report failed", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body("AI analysis is unavailable right now. Please try again.");
        }
    }

    @PostMapping("/xray")
    public ResponseEntity<?> xray(@RequestBody MatchRequest request, Principal principal) {
        String problem = validate(request);
        if (problem != null) {
            return ResponseEntity.badRequest().body(problem);
        }
        if (!rateLimiter.tryAcquire(principal.getName())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("You've reached the hourly AI limit. Please try again later.");
        }

        try {
            return ResponseEntity.ok(
                    xrayService.analyze(request.getResumeText(), request.getJobDescription()));
        } catch (Exception e) {
            log.error("Resume X-ray failed", e);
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