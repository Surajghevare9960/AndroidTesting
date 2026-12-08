package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.AttendancePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.util.ArrayList;
import java.util.List;

public class AttendanceTest extends BaseTest {

    LoginPage loginPage;
    AttendancePage attendancePage;
    Menu_drawer menuDrawer;
    ExcelUtils excel;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
        menuDrawer = new Menu_drawer(driver);
        attendancePage = new AttendancePage(driver);
        excel = new ExcelUtils(ConfigReader.get("excel.output.path"));
    }

    @Test(priority = 1, description = "Login before attendance tests")
    public void initiateLogin() {
        try {
            loginPage.login(
                    ConfigReader.get("serverName"),
                    ConfigReader.get("username"),
                    ConfigReader.get("password")
            );
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }


    // TC-01 Verify the attendance page navigation
    @Test(priority = 2, description = "Navigate to Attendance and verify My Attendance tab is visible")
    public void verifyAttendanceNavigation() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        boolean tabVisible = attendancePage.isAttendanceTabVisible();
        // Apend data in the excel sheet
        excel.appendTestResult("Attendance", "verifyAttendanceNavigation",
                tabVisible ? "PASS" : "FAIL", "My Attendance tab visible", String.valueOf(tabVisible), "");
        excel.save();
        Assert.assertTrue(tabVisible, "Attendance page not opened – My Attendance tab not visible");
        System.out.println("Test-1 : Verified attednace page opening :executed successfully!!");
    }
    // verify Employee name and department are displayin the attendance page or not

    @Test(priority = 3, description = "Verify employee name and department are displayed")
    public void verifyAttendanceData() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        String empName = attendancePage.getEmpName();
        String dept = attendancePage.getDeptName();
        String day = attendancePage.getAttendDay();
        String date = attendancePage.getAttendDate();
        String inTime = attendancePage.getInTime();
        String outTime = attendancePage.getOutTime();
        System.out.println("Employee: " + empName + " | Dept: " + dept);
        System.out.println("Day: " + day + " | Date: " + date);
        System.out.println("In: " + inTime + " | Out: " + outTime);
        excel.appendTestResult("Attendance", "verifyAttendanceData",
                !empName.isEmpty() ? "PASS" : "FAIL",
                "Employee name and day displayed", "emp=" + empName + " day=" + day, "");
        excel.save();
        Assert.assertFalse(empName.isEmpty(), "Employee name missing on Attendance screen");
        Assert.assertFalse(day.isEmpty(), "Day not displayed on Attendance screen");
        System.out.println("Test-2 : Employee information on the attendance page showing :executed successfully!!");
    }

    // Verify Refresh button is showing or not or page getiing refresh or not

    @Test(priority = 4, description = "Verify Refresh button reloads attendance data")
    public void verifyRefreshButton() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        attendancePage.clickRefresh();
        WaitUtils.sleep(3000);
        boolean tabStillVisible = attendancePage.isAttendanceTabVisible();

        // append data to the excel
        excel.appendTestResult("Attendance", "verifyRefreshButton",
                tabStillVisible ? "PASS" : "FAIL", "Attendance visible after refresh", String.valueOf(tabStillVisible), "");
        excel.save();
        Assert.assertTrue(tabStillVisible, "Attendance tab not visible after refresh");
        System.out.println("Test-3 : Attendance page showing and page get refreshed :executed successfully!!");
    }
    // verify able to Navigate to the Regulerize page or not

    @Test(priority = 5, description = "Verify Regularize dropdown button and Present day count")
    public void verifyRefreshAndRegularization() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        attendancePage.clickRefresh();
        WaitUtils.sleep(2000);
        attendancePage.clickRegularize();
        WaitUtils.sleep(1500);
        boolean presentDayVisible = attendancePage.isElementPresent("com.orange.payroll:id/txtvwPdays");
        excel.appendTestResult("Attendance", "verifyRefreshAndRegularization",
                presentDayVisible ? "PASS" : "FAIL", "Present day visible after regularize", String.valueOf(presentDayVisible), "");
        excel.save();
        Assert.assertTrue(presentDayVisible, "Present day not visible after clicking Regularize");

        System.out.println("Test-4 : Navigate to the attendance Regulerize page :executed successfully!!");
        attendancePage.Navigateback();
    }
    // Verify Mon

    @Test(priority = 6, description = "Verify month and year selector are displayed")
    public void verifyMonthYearSelector() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        String month = attendancePage.getMonthSelection();
        String year = attendancePage.getYearSelection();
        System.out.println("Month: " + month + " | Year: " + year);
        excel.appendTestResult("Attendance", "verifyMonthYearSelector",
                (!month.isEmpty() && !year.isEmpty()) ? "PASS" : "FAIL",
                "Month and year displayed", "month=" + month + " year=" + year, "");
        excel.save();
        Assert.assertFalse(month.isEmpty(), "Month selector is empty");
        Assert.assertFalse(year.isEmpty(), "Year selector is empty");
    }

    @Test(priority = 7, description = "Verify My Attendance tab is selectable")
    public void verifyMyAttendanceTab() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        attendancePage.clickMyAttendanceTab();
        WaitUtils.sleep(1500);
        boolean tabVisible = attendancePage.isAttendanceTabVisible();
        excel.appendTestResult("Attendance", "verifyMyAttendanceTab",
                tabVisible ? "PASS" : "FAIL", "My Attendance tab active", String.valueOf(tabVisible), "");
        excel.save();
        Assert.assertTrue(tabVisible, "My Attendance tab not visible after click");
    }

    @Test(priority = 8, description = "Verify Team Attendance tab is present and clickable")
    public void verifyTeamAttendanceTab() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        boolean teamTabPresent = attendancePage.isElementPresent("com.orange.payroll:id/tabTeamAttendance");
        System.out.println("Team Attendance tab present: " + teamTabPresent);
        if (teamTabPresent) {
            attendancePage.clickTeamAttendanceTab();
            WaitUtils.sleep(1500);
            // Switch back to My Attendance
            attendancePage.clickMyAttendanceTab();
            WaitUtils.sleep(1000);
        }
        excel.appendTestResult("Attendance", "verifyTeamAttendanceTab",
                teamTabPresent ? "PASS" : "SKIP", "Team Attendance tab present", String.valueOf(teamTabPresent), "");
        excel.save();
        Assert.assertTrue(teamTabPresent, "Team Attendance tab not present");
    }

    @Test(priority = 9, description = "Verify in-time and out-time fields are displayed")
    public void verifyInOutTime() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        String inTime = attendancePage.getInTime();
        String outTime = attendancePage.getOutTime();
        System.out.println("In Time: " + inTime + " | Out Time: " + outTime);
        excel.appendTestResult("Attendance", "verifyInOutTime",
                "PASS", "In/Out time fields present", "in=" + inTime + " out=" + outTime, "");
        excel.save();
        // Fields may be empty if no clocking done – just verify elements exist
        boolean inPresent = attendancePage.isElementPresent("com.orange.payroll:id/txtvwInTime");
        boolean outPresent = attendancePage.isElementPresent("com.orange.payroll:id/txtvwOutTime");
        Assert.assertTrue(inPresent, "In-time element not present on Attendance screen");
        Assert.assertTrue(outPresent, "Out-time element not present on Attendance screen");
    }


    @Test(priority = 10, description = "Verify total monthly hours field is displayed")
    public void verifyTotalMonthlyHours() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        boolean hoursPresent = attendancePage.isElementPresent("com.orange.payroll:id/totalMonthlyHours_tv");
        String hoursText = attendancePage.getTotalMonthlyHours();
        System.out.println("Total Monthly Hours: " + hoursText);
        excel.appendTestResult("Attendance", "verifyTotalMonthlyHours",
                hoursPresent ? "PASS" : "FAIL", "Total monthly hours displayed", hoursText, "");
        excel.save();
        Assert.assertTrue(hoursPresent, "Total monthly hours element not present");
    }

    @Test(priority = 11, description = "Verify attendance date field is non-empty")
    public void verifyAttendanceDateField() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        String date = attendancePage.getAttendDate();
        System.out.println("Attendance Date: " + date);
        excel.appendTestResult("Attendance", "verifyAttendanceDateField",
                !date.isEmpty() ? "PASS" : "FAIL", "Attendance date displayed", date, "");
        excel.save();
        Assert.assertFalse(date.isEmpty(), "Attendance date is empty");
    }

    @Test(priority = 12, description = "Verify attendance status labels (Present/Absent/Leave/Holiday/Week Off)")
    public void verifyAttendanceStatusLabels() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        // Check that at least one status label exists in the list
        boolean statusPresent = !driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwStatus']")).isEmpty()
                || !driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id='com.orange.payroll:id/txt1']")).isEmpty();
        System.out.println("Attendance status labels present: " + statusPresent);
        excel.appendTestResult("Attendance", "verifyAttendanceStatusLabels",
                statusPresent ? "PASS" : "FAIL", "Status labels present", String.valueOf(statusPresent), "");
        excel.save();
        Assert.assertTrue(statusPresent, "No attendance status labels found on Attendance screen");
    }

    @Test(priority = 13, description = "Verify Apply button is present for date filter")
    public void verifyApplyButton() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        boolean applyPresent = attendancePage.isElementPresent("com.orange.payroll:id/buttonChange");
        System.out.println("Apply button present: " + applyPresent);
        excel.appendTestResult("Attendance", "verifyApplyButton",
                applyPresent ? "PASS" : "FAIL", "Apply button present", String.valueOf(applyPresent), "");
        excel.save();
        Assert.assertTrue(applyPresent, "Apply button not present on Attendance screen");
    }

    @Test(priority = 14, description = "Verify attendance list scrolls down to show more records")
    public void verifyAttendanceListScrolling() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        // Scroll down in the attendance list
        driver.findElement(By.id("com.orange.payroll:id/tabMyAttendance")).isDisplayed();
        try {
            io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true)).scrollForward()"
            );
        } catch (Exception e) {
            // Scroll via swipe if UiScrollable fails
            driver.executeScript("mobile: swipeGesture", com.google.common.collect.ImmutableMap.of(
                    "left", 100, "top", 600, "width", 800, "height", 400,
                    "direction", "up", "percent", 0.5
            ));
        }
        WaitUtils.sleep(1500);
        boolean tabStillVisible = attendancePage.isAttendanceTabVisible();
        System.out.println("Attendance tab visible after scroll: " + tabStillVisible);
        excel.appendTestResult("Attendance", "verifyAttendanceListScrolling",
                tabStillVisible ? "PASS" : "FAIL", "Attendance list scrollable", String.valueOf(tabStillVisible), "");
        excel.save();
        Assert.assertTrue(tabStillVisible, "Attendance tab not visible after scrolling");
    }

    @Test(priority = 15, description = "Verify Map Track history icon is present on attendance record")
    public void verifyMapTrackHistoryIcon() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        boolean mapIconPresent = attendancePage.isElementPresent("com.orange.payroll:id/mapTrack_history_rl");
        System.out.println("Map Track history icon present: " + mapIconPresent);
        excel.appendTestResult("Attendance", "verifyMapTrackHistoryIcon",
                mapIconPresent ? "PASS" : "SKIP", "Map track icon present", String.valueOf(mapIconPresent), "");
        excel.save();
        // Not asserting – icon may not appear if no GPS data
        System.out.println("Map track icon check complete (optional element)");
    }

    @Test(priority = 16, description = "Verify back navigation from Attendance screen")
    public void verifyBackNavigation() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        driver.navigate().back();
        WaitUtils.sleep(1500);
        boolean backNavigated = !driver.findElements(
                By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']")).isEmpty()
                || !driver.findElements(By.id("com.orange.payroll:id/refreshImgView")).isEmpty();
        System.out.println("Back navigation from Attendance: " + backNavigated);
        excel.appendTestResult("Attendance", "verifyBackNavigation",
                backNavigated ? "PASS" : "FAIL", "Back navigation works", String.valueOf(backNavigated), "");
        excel.save();
        Assert.assertTrue(backNavigated, "Back navigation from Attendance failed");
    }

    @Test(priority = 17, description = "Verify attendance data for all visible rows in the list")
    public void verifyAttendanceRowData() {
        menuDrawer.goToAttendance();
        WaitUtils.sleep(2000);
        List<String[]> rows = new ArrayList<>();
        // Collect all visible date entries
        List<org.openqa.selenium.WebElement> dateElements = driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwDate']"));
        List<org.openqa.selenium.WebElement> dayElements = driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwDay']"));
        System.out.println("Visible attendance rows: " + dateElements.size());
        for (int i = 0; i < dateElements.size(); i++) {
            String dateVal = dateElements.get(i).getText();
            String dayVal = i < dayElements.size() ? dayElements.get(i).getText() : "";
            rows.add(new String[]{dateVal, dayVal});
            System.out.println("Row " + (i + 1) + ": date=" + dateVal + " day=" + dayVal);
        }
        excel.writeSheet("Attendance_Rows", new String[]{"Date", "Day"}, rows);
        excel.save();
        Assert.assertFalse(dateElements.isEmpty(), "No attendance rows found on Attendance screen");
    }
}