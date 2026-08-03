package resume_matcher.model;

public class JobDescriptionRequest {
    private String jobTitle;
    private String description;

    public JobDescriptionRequest() {}

    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}