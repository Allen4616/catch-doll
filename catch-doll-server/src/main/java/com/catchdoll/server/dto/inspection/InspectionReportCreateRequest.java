package com.catchdoll.server.dto.inspection;

public class InspectionReportCreateRequest {
    private Long taskId;
    private String reportContent;
    private String reportImages;
    private String reportVideoUrl;
    private Integer inspectionResult;
    private String suggestion;

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public String getReportContent() {
        return reportContent;
    }

    public void setReportContent(String reportContent) {
        this.reportContent = reportContent;
    }

    public String getReportImages() {
        return reportImages;
    }

    public void setReportImages(String reportImages) {
        this.reportImages = reportImages;
    }

    public String getReportVideoUrl() {
        return reportVideoUrl;
    }

    public void setReportVideoUrl(String reportVideoUrl) {
        this.reportVideoUrl = reportVideoUrl;
    }

    public Integer getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(Integer inspectionResult) {
        this.inspectionResult = inspectionResult;
    }

    public String getSuggestion() {
        return suggestion;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }
}
