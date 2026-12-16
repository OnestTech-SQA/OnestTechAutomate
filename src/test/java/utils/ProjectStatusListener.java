package utils;

import helpers.scrapingHelper.ExcelReportHelper;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import static utils.constant.locatorsPageName;

public class ProjectStatusListener
        implements ITestListener, ISuiteListener {

    private static final String SHEET_NAME =
            locatorsPageName;

    // Create fresh CSV at the beginning of execution
    @Override
    public void onStart(ISuite suite) {
        ExcelReportHelper.createFreshCsvReport();
    }

    // PASS
    @Override
    public void onTestSuccess(ITestResult result) {
        updateReport(result, "PASS");
    }

    // FAIL
    @Override
    public void onTestFailure(ITestResult result) {
        updateReport(result, "FAIL");

        String projectRole = getProjectRole(result);

        if (projectRole != null) {
            ExcelReportHelper.highlightFailedRow(
                    SHEET_NAME, projectRole
            );
        }
    }

    // SKIPPED
    @Override
    public void onTestSkipped(ITestResult result) {
        updateReport(result, "SKIPPED");
    }

    private void updateReport(ITestResult result, String status) {

        String projectRole = getProjectRole(result);

        if (projectRole == null) {
            System.out.println(
                    "CSV WARNING: Project role not found for "
                            + result.getName()
            );
            return;
        }

        ExcelReportHelper.appendCsvReport(projectRole, status);

        System.out.println(
                "CSV STATUS UPDATED: " + projectRole + " = " + status
        );
    }

    private String getProjectRole(ITestResult result) {

        Object role = result.getAttribute("projectRole");

        return role == null ? null : role.toString();
    }
}