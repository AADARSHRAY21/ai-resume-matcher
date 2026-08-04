package resume_matcher.controller;

import resume_matcher.dto.JDRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/jd")
public class JDController {

    @PostMapping("/upload")
    public ResponseEntity<?> uploadJD(@RequestBody JDRequest request) {
        String jd = request.getJobDescription();

        if (jd == null || jd.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Job description cannot be empty");
        }

        int wordCount = jd.trim().split("\\s+").length;

        return ResponseEntity.ok().body(
                java.util.Map.of(
                        "message", "JD received",
                        "characterCount", jd.length(),
                        "wordCount", wordCount
                )
        );
    }
}