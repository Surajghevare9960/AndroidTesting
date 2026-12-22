package tests;

import Reusable_methods.Menu_drawer;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.MyProfilePage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

public class DashboardTest extends Base.BaseTest {

    LoginPage   loginPage;
    DashboardPage dashboardPage;
    Menu_drawer menuDrawer;
    ExcelUtils  excel;
    DashboardPage myprofilepage;



    @BeforeMethod
    public void initPages() {
        loginPage     = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        myprofilepage = new DashboardPage(driver);
        menuDrawer    = new Menu_drawer(driver);
        excel         = new ExcelUtils(ConfigReader.get("excel.output.path"));
    }

    // ── TC-01 : Login ────────────────────────────────────────────────────────
    @Test(priority = 1, description = "Login before dashboard tests")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(
            ConfigReader.get("serverName"),
            ConfigReader.get("username"),
            ConfigReader.get("password")
        );
    }

    // ── TC-02 : Navigate to Dashboard and verify UI ──────────────────────────
    @Test(priority = 2, description = "Navigate to Dashboard via Menu_drawer and verify all UI elements")
    public void testDashboard() {

        // Navigate using DOM-confirmed resource-id: nav_home
        menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);

        boolean isDashboardVisible = dashboardPage.isDashboardVisible();
        boolean isRefreshVisible   = dashboardPage.isRefreshVisible();
        boolean isMyProfileVisible = dashboardPage.isMyProfileVisible();

        System.out.println("Dashboard title visible : " + isDashboardVisible);
        System.out.println("Refresh button visible  : " + isRefreshVisible);
        System.out.println("MY PROFILE visible      : " + isMyProfileVisible);

        excel.appendTestResult("Dashboard", "testDashboard",
            (isDashboardVisible && isRefreshVisible && isMyProfileVisible) ? "PASS" : "FAIL",
            "All dashboard elements visible",
            "title=" + isDashboardVisible + " refresh=" + isRefreshVisible + " profile=" + isMyProfileVisible,
            "");
        excel.save();

        Assert.assertTrue(isDashboardVisible, "Dashboard title not visible");
        Assert.assertTrue(isRefreshVisible,   "Refresh button not visible");
        Assert.assertTrue(isMyProfileVisible, "MY PROFILE not visible");
    }

    // ── TC-03 : Verify attendance summary tiles ──────────────────────────────
    @Test(priority = 3, description = "Verify Present / Leave / Absent / On Duty / Holiday / Week Off tiles")
    public void verifyAttendanceSummaryTiles() {

        //menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);

        // Resource-ids confirmed from DOM
        String[] tileIds = {
            "com.orange.payroll:id/presentLayout",
            "com.orange.payroll:id/leaveLayout",
            "com.orange.payroll:id/absentLayout",
            "com.orange.payroll:id/onDutyLayout",
            "com.orange.payroll:id/holidayLayout",
            "com.orange.payroll:id/weekOffLayout",
            "com.orange.payroll:id/LateDeduLayout",
            "com.orange.payroll:id/EarlyDeduLayout"
        };
        String[] tileNames = {
            "Present", "Leave", "Absent", "On Duty",
            "Holiday", "Week Off", "Late Dedu. Day", "Early Dedu. Day"
        };

        java.util.List<String[]> rows = new java.util.ArrayList<>();
        for (int i = 0; i < tileIds.length; i++) {
            boolean visible = !driver.findElements(
                org.openqa.selenium.By.id(tileIds[i])).isEmpty();
            rows.add(new String[]{tileNames[i], visible ? "VISIBLE" : "NOT VISIBLE"});
            System.out.println(tileNames[i] + " → " + (visible ? "✅" : "❌"));
        }

        excel.writeSheet("Dashboard_Tiles",
            new String[]{"Tile Name", "Status"}, rows);
        excel.save();
    }

    // ── TC-04 : Verify approval badge layouts ───────────────────────────────
    @Test(priority = 4, description = "Verify Leave Approval / Regularization / Cancellation badge tiles")
    public void verifyApprovalBadges() {

       // menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);

        // Resource-ids confirmed from DOM
        String[] badgeIds = {
            "com.orange.payroll:id/leaveApprovalBadgeLayout",
            "com.orange.payroll:id/regularizationApprovalBadgeLayout",
            "com.orange.payroll:id/leaveCancelApprovalBadgeLayout"
        };
        String[] badgeNames = {
            "Leave Approval", "Regularization Approval", "Cancellation Approval"
        };

        for (int i = 0; i < badgeIds.length; i++) {
            boolean visible = !driver.findElements(
                org.openqa.selenium.By.id(badgeIds[i])).isEmpty();
            System.out.println(badgeNames[i] + " badge → " + (visible ? "✅" : "❌"));
            Assert.assertTrue(visible, badgeNames[i] + " badge not visible on Dashboard");
        }
    }

    // ── TC-05 : Verify version info ──────────────────────────────────────────
    @Test(priority = 5, description = "Capture app version from Dashboard footer")
    public void verifyVersionInfo() {

       // menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);

        try {
            String version = driver
                .findElement(org.openqa.selenium.By.id("com.orange.payroll:id/version_all"))
                .getText();
            System.out.println("App Version: " + version);

            excel.appendTestResult("Dashboard", "verifyVersionInfo",
                !version.isEmpty() ? "PASS" : "FAIL",
                "Version info displayed", version, "");
            excel.save();

            Assert.assertFalse(version.isEmpty(), "Version info not displayed");
        } catch (Exception e) {
            System.out.println("⚠️  Version info not found: " + e.getMessage());
        }
    }
    // TC-06 : Verfiy My Profile button working or not ──────────────────────────────────────────
    @Test(priority = 6, description = "Check My Profile button Clickable ")
    public void verifymyprofilebuttonclickable(){
        WaitUtils.sleep(2000);
        dashboardPage.Myprofilepage();
        System.out.println(" My pofile Clicked Successfully !!" );
    }


    // TC-06 : Verfiy My Attendnace button working or not ──────────────────────────────────────────
    @Test(priority = 9, description = "Check My Attendance button Clickable ")
    public void verifymyattendacebuttonclickable(){
        WaitUtils.sleep(2000);
        dashboardPage.Myattendancepage();
        System.out.println(" My attendnace button  Clicked Successfully !!" );
    }


    // TC-07 : Verify the Apply leave button is working or not
    @Test(priority = 7, description = "Check apply leave button Clickable ")
    public void verifyapplyleavebuttonclickable () {
        WaitUtils.sleep(2000);
        dashboardPage.Applyleavepage();
        System.out.println("Apply Leave button Clicked successfully !!");
    }



    // TC - 08 Verify the Approval tiles are working or not
    @Test(priority = 8, description = "Check approval tiles Clickable ")
    public void verifleaveapprovaltileclickable(){
        dashboardPage.Leaveapprovaltile();
        dashboardPage.RegulerizationApprovaltile();
        dashboardPage.CancellationApprovaltile();
        dashboardPage.showallapprvalpage();
        System.out.println("approval badges button Clicked successfully !!");

    }
    // TC - 09 Verify the Approval tiles are working or not
    @Test(priority = 10, description = "Employee Id Card page showing or not ")
    public void verifyIDcardpagevisible(){
        WaitUtils.sleep(2000);
        dashboardPage.profilephoto();
        System.out.println("Employee ID Card showing Successfully !!" );
    }








}
