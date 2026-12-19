package com.campuslab.service;

import com.campuslab.export.CsvReportExporter;
import com.campuslab.export.PdfReportExporter;
import com.campuslab.repository.DataStore;

import java.nio.file.Path;

/**
 * Application service locator wiring DataStore, domain services, and report exporters.
 */
public class AppContext {
    private final DataStore dataStore;
    private final AuthService authService;
    private final EquipmentService equipmentService;
    private final SessionService sessionService;
    private final LendingService lendingService;
    private final ReportService reportService;
    private final AnalyticsService analyticsService;
    private final PdfReportExporter pdfExporter;
    private final CsvReportExporter csvExporter;

    public AppContext(Path dataDirectory) {
        this.dataStore = new DataStore(dataDirectory);
        this.authService = new AuthService(dataStore);
        this.equipmentService = new EquipmentService(dataStore, authService);
        this.sessionService = new SessionService(dataStore, authService);
        this.lendingService = new LendingService(dataStore, authService);
        this.reportService = new ReportService(dataStore, authService);
        this.analyticsService = new AnalyticsService(dataStore);
        this.pdfExporter = new PdfReportExporter(dataStore);
        this.csvExporter = new CsvReportExporter();
    }

    public DataStore dataStore() {
        return dataStore;
    }

    public AuthService authService() {
        return authService;
    }

    public EquipmentService equipmentService() {
        return equipmentService;
    }

    public SessionService sessionService() {
        return sessionService;
    }

    public LendingService lendingService() {
        return lendingService;
    }

    public ReportService reportService() {
        return reportService;
    }

    public AnalyticsService analyticsService() {
        return analyticsService;
    }

    public PdfReportExporter pdfExporter() {
        return pdfExporter;
    }

    public CsvReportExporter csvExporter() {
        return csvExporter;
    }
}
