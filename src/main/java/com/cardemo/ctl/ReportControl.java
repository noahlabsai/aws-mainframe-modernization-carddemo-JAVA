package com.cardemo.ctl;

/**
 * Java translation of REPROCT.ctl
 * Report control file - defines report generation parameters
 * In COBOL this was a VSAM control record; in Java it's a config class.
 */
public class ReportControl {
    private String reportType = "MONTHLY";
    private String startDate = "";
    private String endDate = "";
    private String outputFormat = "PDF";
    private int maxRecords = 999999;
    private String sortOrder = "DATE-ASC";

    public ReportControl() { }

    public String getReportType() { return reportType; }
    public void setReportType(String v) { this.reportType = v; }
    public String getStartDate() { return startDate; }
    public void setStartDate(String v) { this.startDate = v; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String v) { this.endDate = v; }
    public String getOutputFormat() { return outputFormat; }
    public void setOutputFormat(String v) { this.outputFormat = v; }
    public int getMaxRecords() { return maxRecords; }
    public void setMaxRecords(int v) { this.maxRecords = v; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String v) { this.sortOrder = v; }
}
