package com.cardemo.model;

import java.math.BigDecimal;

/**
 * Java translation of CVTRA07Y.cpy - Reporting data structure for transaction report
 * Translates REPORT-NAME-HEADER, TRANSACTION-DETAIL-REPORT, headers, and totals
 */
public class TransactionReportRecord {

    // REPORT-NAME-HEADER fields
    private String reportShortName = "DALYREPT";
    private String reportLongName = "Daily Transaction Report";
    private String reportDateHeader = "Date Range: ";
    private String reportStartDate = "";
    private String reportEndDate = "";

    // TRANSACTION-DETAIL-REPORT fields
    private String tranReportTransId;
    private String tranReportAccountId;
    private String tranReportTypeCd;
    private String tranReportTypeDesc;
    private String tranReportCatCd;
    private String tranReportCatDesc;
    private String tranReportSource;
    private BigDecimal tranReportAmt;

    // Totals
    private BigDecimal pageTotal = BigDecimal.ZERO;
    private BigDecimal accountTotal = BigDecimal.ZERO;
    private BigDecimal grandTotal = BigDecimal.ZERO;

    // Header constants (matching COBOL PIC X layout widths)
    public static final String HEADER_1 = String.format("%-17s%-12s%-19s%-35s%-14s %16s",
            "Transaction ID", "Account ID", "Transaction Type",
            "Tran Category", "Tran Source", "Amount");
    public static final String HEADER_2 = "-".repeat(133);

    public String getReportShortName() { return reportShortName; }
    public void setReportShortName(String v) { this.reportShortName = v; }
    public String getReportLongName() { return reportLongName; }
    public void setReportLongName(String v) { this.reportLongName = v; }
    public String getReportDateHeader() { return reportDateHeader; }
    public String getReportStartDate() { return reportStartDate; }
    public void setReportStartDate(String v) { this.reportStartDate = v; }
    public String getReportEndDate() { return reportEndDate; }
    public void setReportEndDate(String v) { this.reportEndDate = v; }

    public String getTranReportTransId() { return tranReportTransId; }
    public void setTranReportTransId(String v) { this.tranReportTransId = v; }
    public String getTranReportAccountId() { return tranReportAccountId; }
    public void setTranReportAccountId(String v) { this.tranReportAccountId = v; }
    public String getTranReportTypeCd() { return tranReportTypeCd; }
    public void setTranReportTypeCd(String v) { this.tranReportTypeCd = v; }
    public String getTranReportTypeDesc() { return tranReportTypeDesc; }
    public void setTranReportTypeDesc(String v) { this.tranReportTypeDesc = v; }
    public String getTranReportCatCd() { return tranReportCatCd; }
    public void setTranReportCatCd(String v) { this.tranReportCatCd = v; }
    public String getTranReportCatDesc() { return tranReportCatDesc; }
    public void setTranReportCatDesc(String v) { this.tranReportCatDesc = v; }
    public String getTranReportSource() { return tranReportSource; }
    public void setTranReportSource(String v) { this.tranReportSource = v; }
    public BigDecimal getTranReportAmt() { return tranReportAmt; }
    public void setTranReportAmt(BigDecimal v) { this.tranReportAmt = v; }

    public BigDecimal getPageTotal() { return pageTotal; }
    public void setPageTotal(BigDecimal v) { this.pageTotal = v; }
    public BigDecimal getAccountTotal() { return accountTotal; }
    public void setAccountTotal(BigDecimal v) { this.accountTotal = v; }
    public BigDecimal getGrandTotal() { return grandTotal; }
    public void setGrandTotal(BigDecimal v) { this.grandTotal = v; }

    /** Format detail line matching COBOL TRANSACTION-DETAIL-REPORT layout */
    public String formatDetailLine() {
        return String.format("%-16s %-11s %-2s-%-15s %4s-%-29s %-10s    %,15.2f",
                tranReportTransId != null ? tranReportTransId : "",
                tranReportAccountId != null ? tranReportAccountId : "",
                tranReportTypeCd != null ? tranReportTypeCd : "",
                tranReportTypeDesc != null ? tranReportTypeDesc : "",
                tranReportCatCd != null ? tranReportCatCd : "0000",
                tranReportCatDesc != null ? tranReportCatDesc : "",
                tranReportSource != null ? tranReportSource : "",
                tranReportAmt != null ? tranReportAmt.doubleValue() : 0.0);
    }

    public String formatPageTotal() {
        return String.format("%-11s%s%+,15.2f", "Page Total", ".".repeat(86), pageTotal.doubleValue());
    }

    public String formatAccountTotal() {
        return String.format("%-13s%s%+,15.2f", "Account Total", ".".repeat(84), accountTotal.doubleValue());
    }

    public String formatGrandTotal() {
        return String.format("%-11s%s%+,15.2f", "Grand Total", ".".repeat(86), grandTotal.doubleValue());
    }

    /** Format the report name header line */
    public String formatNameHeader() {
        return reportLongName + "  " + reportDateHeader
                + reportStartDate + " to " + reportEndDate;
    }
}
