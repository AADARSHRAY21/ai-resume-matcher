package resume_matcher.controller;

import resume_matcher.dto.MatchRequest;
import resume_matcher.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/match")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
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
}