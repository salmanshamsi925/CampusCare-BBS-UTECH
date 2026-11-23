package com.campuscare.service;

import com.campuscare.model.Complaint;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Service to export complaints data to CSV for reporting and administrative viva review.
 */
public class CsvExportService {

    public static boolean exportToCsv(List<Complaint> complaints, File targetFile) throws IOException {
        if (targetFile == null || complaints == null) return false;

        // Ensure parent directory exists
        if (targetFile.getParentFile() != null && !targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, StandardCharsets.UTF_8))) {
            // Write UTF-8 BOM so Excel opens it with proper encoding
            writer.write('\ufeff');

            // Header row
            writer.write("Complaint ID,Title,Category,Location,Status,Anonymous Protection,Submitter Name,Role,Date Submitted,Affected Students (+1),Admin Remarks\n");

            // Data rows
            for (Complaint c : complaints) {
                StringBuilder row = new StringBuilder();
                row.append(escapeCsv(c.getId())).append(",");
                row.append(escapeCsv(c.getTitle())).append(",");
                row.append(escapeCsv(c.getCategory().getLabel())).append(",");
                row.append(escapeCsv(c.getLocation())).append(",");
                row.append(escapeCsv(c.getStatus().getLabel())).append(",");
                row.append(escapeCsv(c.isAnonymous() ? "YES (Protected)" : "NO")).append(",");

                // Submitter Name: If anonymous, export as protected!
                if (c.isAnonymous()) {
                    row.append(escapeCsv("🔒 Anonymous Student")).append(",");
                    row.append(escapeCsv("Student")).append(",");
                } else {
                    row.append(escapeCsv(c.getSubmitterName())).append(",");
                    row.append(escapeCsv(c.getSubmitterRole() != null ? c.getSubmitterRole().getDisplayName() : "Campus Member")).append(",");
                }

                row.append(escapeCsv(c.getCreatedAt())).append(",");
                row.append(c.getUpvotes()).append(",");
                row.append(escapeCsv(c.getAdminRemarks() != null ? c.getAdminRemarks() : "None"));
                row.append("\n");

                writer.write(row.toString());
            }

            writer.flush();
            return true;
        }
    }

    private static String escapeCsv(String value) {
        if (value == null) return "\"\"";
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
