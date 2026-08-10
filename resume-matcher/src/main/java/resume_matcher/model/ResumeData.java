package resume_matcher.model;

public class ResumeData {
    private String rawText;
    private String fileName;

    public ResumeData() {}

    public ResumeData(String fileName, String rawText) {
        this.fileName = fileName;
        this.rawText = rawText;
    }

    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
}