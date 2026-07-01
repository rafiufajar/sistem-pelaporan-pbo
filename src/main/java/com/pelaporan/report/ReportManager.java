package com.pelaporan.report;

import com.pelaporan.App;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import net.sf.jasperreports.swing.JRViewer;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public class ReportManager {
    private final App.DatabaseService databaseService;

    public ReportManager(App.DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    public JasperReport compileReport(String jrxmlName) throws JRException {
        String resourcePath = "/reports/" + jrxmlName;
        InputStream inputStream = getClass().getResourceAsStream(resourcePath);
        if (inputStream == null) {
            throw new JRException("Template report tidak ditemukan: " + resourcePath);
        }
        return JasperCompileManager.compileReport(inputStream);
    }

    public JasperPrint fillReport(String jrxmlName) throws Exception {
        JasperReport jasperReport = compileReport(jrxmlName);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("REPORT_TITLE", "Laporan Sistem Pelaporan Fasilitas");
        try (Connection connection = databaseService.getConnection()) {
            return JasperFillManager.fillReport(jasperReport, parameters, connection);
        }
    }

    public void showPreview(String jrxmlName) throws Exception {
        JasperPrint jasperPrint = fillReport(jrxmlName);
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Preview Laporan");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1000, 700);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new JRViewer(jasperPrint));
            frame.setVisible(true);
        });
    }

    public void exportToPdf(String jrxmlName, String outputPath) throws Exception {
        JasperPrint jasperPrint = fillReport(jrxmlName);
        JRPdfExporter exporter = new JRPdfExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputPath));
        SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
        configuration.setMetadataAuthor("Sistem Pelaporan");
        exporter.setConfiguration(configuration);
        exporter.exportReport();
    }
}
