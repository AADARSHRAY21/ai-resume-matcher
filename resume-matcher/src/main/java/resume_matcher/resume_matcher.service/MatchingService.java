package resume_matcher.service;

import org.springframework.stereotype.Service;
import resume_matcher.model.MatchResult;
import resume_matcher.model.ResumeData;
import resume_matcher.model.JobDescriptionRequest;

@Service
public class MatchingService {
    public MatchResult match(ResumeData resume, JobDescriptionRequest jd) {
        // matching logic goes here — Step 4
        return new MatchResult(0.0, new String[]{}, new String[]{});
    }
}