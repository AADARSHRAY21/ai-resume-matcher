package resume_matcher.service;

import org.springframework.stereotype.Service;
import resume_matcher.model.JobDescriptionRequest;

@Service
public class JobDescriptionService {
    public JobDescriptionRequest process(JobDescriptionRequest request) {
        // validation/cleanup goes here — Step 3
        return request;
    }
}