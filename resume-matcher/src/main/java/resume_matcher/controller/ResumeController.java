package resume_matcher.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import resume_matcher.model.ResumeData;
import resume_matcher.service.ResumeParserService;

@RestController
public class ResumeController {

    private final ResumeParserService resumeParserService;

    public ResumeController(ResumeParserService resumeParserService) {
        this.resumeParserService = resumeParserService;
    }

    @PostMapping("/resume/upload")
    public ResumeData uploadResume(@RequestParam("file") MultipartFile file) {
        return resumeParserService.parse(file);
    }
}