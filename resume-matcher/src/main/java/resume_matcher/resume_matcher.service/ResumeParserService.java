package resume_matcher.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import resume_matcher.model.ResumeData;

@Service
public class ResumeParserService {
    public ResumeData parse(MultipartFile file) {
        // PDF text extraction goes here — Step 2
        return new ResumeData(file.getOriginalFilename(), "");
    }
}