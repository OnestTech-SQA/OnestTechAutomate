
package helpers.scrapingHelper;

import org.apache.poi.ss.usermodel.*;

import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExcelReportHelper {

    private static final String FILE_PATH =
            "src/test/resources/locators.xlsx";

    private static final String PROJECT_HEADER =
            "ProjectNameRole";

    public static synchronized void highlightFailedRow(
            String sheetName,
            String projectRole) {

        Path filePath = Paths.get(FILE_PATH).toAbsolutePath();

        Workbook workbook = null;

        try {

            System.out.println("Opening local Excel: " + filePath);
            System.out.println("Worksheet: " + sheetName);
            System.out.println("Searching project: " + projectRole);

            // Load the existing workbook.
            try (FileInputStream fis =
                         new FileInputStream(filePath.toFile())) {

                workbook = WorkbookFactory.create(fis);
            }

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                System.out.println(
                        "ERROR: Worksheet not found: " + sheetName
                );
                return;
            }

            DataFormatter formatter = new DataFormatter();

            // Find ProjectNameRole header dynamically.
            int headerRowIndex = -1;
            int projectColumn = -1;

            for (int i = 0; i <= Math.min(sheet.getLastRowNum(), 10); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                for (Cell cell : row) {

                    String header =
                            formatter.formatCellValue(cell).trim();

                    if (PROJECT_HEADER.equalsIgnoreCase(header)) {

                        headerRowIndex = i;
                        projectColumn = cell.getColumnIndex();

                        break;
                    }
                }

                if (projectColumn != -1) {
                    break;
                }
            }

            if (projectColumn == -1) {

                System.out.println(
                        "ERROR: ProjectNameRole header not found."
                );

                return;
            }

            System.out.println(
                    "Project column found: " + projectColumn
            );

            boolean rowFound = false;

            Map<Short, CellStyle> styleCache = new HashMap<>();

            // Find the matching project row.
            for (int i = headerRowIndex + 1;
                 i <= sheet.getLastRowNum();
                 i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                Cell projectCell = row.getCell(projectColumn);

                String actualProject =
                        formatter.formatCellValue(projectCell).trim();

                if (!projectRole.trim().equalsIgnoreCase(actualProject)) {
                    continue;
                }

                System.out.println(
                        "Matching row found: " + (i + 1)
                );

                int lastCell = row.getLastCellNum();

                if (lastCell < 0) {
                    continue;
                }

                // Highlight every cell in the project row.
                for (int j = 0; j < lastCell; j++) {

                    Cell cell = row.getCell(j);

                    if (cell == null) {
                        cell = row.createCell(j);
                    }

                    short originalStyleIndex =
                            cell.getCellStyle().getIndex();

                    CellStyle redStyle =
                            styleCache.get(originalStyleIndex);

                    if (redStyle == null) {

                        redStyle = workbook.createCellStyle();

                        redStyle.cloneStyleFrom(
                                cell.getCellStyle()
                        );

                        // Light-red fill.
                        redStyle.setFillForegroundColor(
                                IndexedColors.ROSE.getIndex()
                        );

                        redStyle.setFillPattern(
                                FillPatternType.SOLID_FOREGROUND
                        );

                        styleCache.put(
                                originalStyleIndex,
                                redStyle
                        );
                    }

                    cell.setCellStyle(redStyle);
                }

                rowFound = true;

                break;
            }

            if (!rowFound) {

                System.out.println(
                        "ERROR: Project not found: " + projectRole
                );

                return;
            }

            // Save changes to the same local Excel file.
            try (FileOutputStream fos =
                         new FileOutputStream(filePath.toFile())) {

                workbook.write(fos);
                fos.flush();
            }

            System.out.println("------------------------------------");
            System.out.println("SUCCESS: FAILED ROW HIGHLIGHTED");
            System.out.println("Project: " + projectRole);
            System.out.println("Excel: " + filePath);
            System.out.println("------------------------------------");

        } catch (Exception e) {

            System.err.println(
                    "Excel highlighting failed: " + e.getMessage()
            );

            e.printStackTrace();

        } finally {

            if (workbook != null) {

                try {
                    workbook.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static synchronized void appendCsvReport(
            String projectName, String status) {

        Path reportPath = Paths.get(
                "target", "reports", "ProjectStatusReport.csv"
        );

        Map<String, String> reportData = new LinkedHashMap<>();

        try {
            Files.createDirectories(reportPath.getParent());

            // Read existing CSV records
            if (Files.exists(reportPath)) {

                List<String> lines = Files.readAllLines(
                        reportPath, StandardCharsets.UTF_8
                );

                for (int i = 1; i < lines.size(); i++) {

                    String[] values = lines.get(i).split(",", -1);

                    if (values.length >= 2) {
                        String existingProject = values[0]
                                .replace("\"", "").trim();

                        String existingStatus = values[1]
                                .replace("\"", "").trim();

                        reportData.put(existingProject, existingStatus);
                    }
                }
            }

            // Update existing project or add new project
            reportData.put(projectName, status);

            // Rewrite the CSV with updated records
            try (BufferedWriter writer = Files.newBufferedWriter(
                    reportPath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            )) {

                writer.write("ProjectName,Status");
                writer.newLine();

                for (Map.Entry<String, String> entry : reportData.entrySet()) {

                    writer.write(
                            "\"" + entry.getKey().replace("\"", "\"\"") + "\","
                                    + "\"" + entry.getValue().replace("\"", "\"\"") + "\""
                    );

                    writer.newLine();
                }
            }

            System.out.println("CSV report updated: " + projectName
                    + " = " + status);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static synchronized void createFreshCsvReport() {

        Path reportPath = Paths.get(
                "target", "reports", "ProjectStatusReport.csv"
        );

        try {
            Files.createDirectories(reportPath.getParent());

            // Delete old report and create a fresh one
            try (BufferedWriter writer = Files.newBufferedWriter(
                    reportPath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING)) {

                writer.write("ProjectName,Status");
                writer.newLine();
            }

            System.out.println("Fresh CSV report created: " + reportPath);

        } catch (Exception e) {
            throw new RuntimeException("Unable to create fresh CSV report", e);
        }
    }

}
