package com.campuslab.export;

import com.campuslab.model.SessionReport;
import com.campuslab.service.AnalyticsService.AnalyticsSummary;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Strategy interface for exporting individual and consolidated reports.
 */
public interface ReportExporter {
    void exportSessionReport(SessionReport report, Path destination) throws IOException;

    void exportConsolidatedAnalytics(AnalyticsSummary summary, Path destination) throws IOException;
}
