
package test.basicTests;

import utils.ProjectStatusListener;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import page.basicPages.DemoCheckingPage;
import page.getLocators;
import test.BaseTest;

import java.util.List;

@Listeners({ProjectStatusListener.class})
public class DemoCheckingTest extends BaseTest {

    @DataProvider(name = "projectRoles", parallel = false)
    public Object[][] projectRoles() throws Exception {

        // Refresh Google Sheet before starting execution.
        getLocators.refreshGoogleSheet();

        // Get all project roles.
        List<String> roles = getLocators.getAllProjectRoles();

        Object[][] data = new Object[roles.size()][1];

        for (int i = 0; i < roles.size(); i++) {
            data[i][0] = roles.get(i);
        }

        return data;
    }

    @Test(dataProvider = "projectRoles", singleThreaded = true)
    public void signUpTest(String projectRole) {

        ITestResult result = Reporter.getCurrentTestResult();

        if (result != null) {
            result.setAttribute("projectRole", projectRole);
        }

        new DemoCheckingPage(page)
                .selectProjectRole(projectRole)
                .login();
    }
}
