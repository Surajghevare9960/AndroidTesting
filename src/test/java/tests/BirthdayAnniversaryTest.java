package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.BirthdayAnniversaryPage;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BirthdayAnniversaryTest – validates Birthday & Anniversary module.
 */
public class BirthdayAnniversaryTest extends BaseTest {

    private Menu_drawer             menuDrawer;
    private BirthdayAnniversaryPage baPage;
    private ExcelUtils              excel;

    @BeforeMethod
    public void initPages() {
        menuDrawer = new Menu_drawer(driver);
        baPage     = new BirthdayAnniversaryPage(driver);
        excel      = new ExcelUtils(utils.ConfigReader.get("excel.output.path"));
    }

    @AfterMethod(alwaysRun = true)
    public void resetBirthdayTestState() {
        if (menuDrawer != null) {
            menuDrawer.resetToKnownState();
        }
    }

    @Test(priority = 1, description = "Verify Birthday & Anniversary page loads")
    public void verifyPageVisible() {

        menuDrawer.goToBirthdayAnniversary();
        WaitUtils.sleep(2000);

        boolean visible = baPage.isPageVisible();
        excel.appendTestResult("Birthday & Anniversary", "verifyPageVisible",
                visible ? "PASS" : "FAIL",
                "Page title visible", String.valueOf(visible), "");
        excel.save();

        Assert.assertTrue(visible, "Birthday & Anniversary page did not load");
    }

    @Test(priority = 2, description = "Capture birthday list")
    public void captureBirthdayList() {

        menuDrawer.goToBirthdayAnniversary();
        WaitUtils.sleep(2000);

        baPage.switchToBirthday();
        WaitUtils.sleep(1500);

        int count = baPage.getBirthdayCount();
        List<String[]> rows = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            String name = safeText(baPage.employeeNames, i);
            String dob  = safeText(baPage.employeeDOBs, i);
            String dept = safeText(baPage.employeeDepartments, i);
            rows.add(new String[]{name, dob, dept});
            System.out.println("Birthday: " + name + " | " + dob);
        }

        excel.writeSheet("Birthday_List",
                new String[]{"Employee Name", "Date of Birth", "Department"}, rows);
        excel.appendTestResult("Birthday & Anniversary", "captureBirthdayList",
                "PASS", "List loaded", count + " records", "");
        excel.save();

        driver.navigate().back();
    }

    @Test(priority = 3, description = "Capture anniversary list")
    public void captureAnniversaryList() {

        menuDrawer.goToBirthdayAnniversary();
        WaitUtils.sleep(2000);

        baPage.switchToAnniversary();
        WaitUtils.sleep(1500);

        List<String[]> rows = new ArrayList<>();
        int count = baPage.employeeNames.size();

        for (int i = 0; i < count; i++) {
            String name  = safeText(baPage.employeeNames, i);
            String date  = safeText(baPage.anniversaryDates, i);
            String years = safeText(baPage.yearsCompleted, i);
            rows.add(new String[]{name, date, years});
        }

        excel.writeSheet("Anniversary_List",
                new String[]{"Employee Name", "Anniversary Date", "Years Completed"}, rows);
        excel.save();

        driver.navigate().back();
    }

    private <T extends org.openqa.selenium.WebElement> String safeText(List<T> list, int idx) {
        try { return list.get(idx).getText(); } catch (Exception e) { return ""; }
    }

    @Test(priority = 4, description = "Capture anniversary list")  // 21/12/2026--added by suraj
    public void verifyBirthdaycardvisibility () {
        menuDrawer.goToBirthdayAnniversary();
        WaitUtils.sleep(2000);
        boolean visible = baPage.isBirthdaycardVisible();
        excel.appendTestResult("Birthday & Anniversary", "verifyBirthdaycardvisibility",
                visible ? "PASS" : "FAIL",
                "Birthday Card visible", String.valueOf(visible), "");
        excel.save();
        Assert.assertTrue(visible, "Birtday Card is not visible to the user ");
    }

    private void logFailureAndAssert(boolean condition, String failureMessage, String passMessage) {
        if (condition) {
            ExtentReportListener.logPass(passMessage);
        } else {
            ExtentReportListener.logFail(failureMessage);
        }
        Assert.assertTrue(condition, failureMessage);
    }

    @Test(priority = 5, description = "Verify Birthday card is displayed") // 21/12/2026- added by suraj
    public void verifyBirthdayCardForAutomation() {
        menuDrawer.goToBirthdayAnniversary();
        WaitUtils.sleep(2000);
        logFailureAndAssert(baPage.isBirthdaycardVisible(),
                "Birthday card is not visible",
                "Birthday card is visible");
    }

    @Test(priority = 6, description = "Capture Birthday details and save in TestData.xlsx") // 21/12/2026-- added by suraj
    public void captureBirthdayDetails() {
        menuDrawer.goToBirthdayAnniversary();
        //WaitUtils.sleep(2000);
        String name = baPage.getBirthdayEmployeeName();
        String designation = baPage.getBirthdayDesignation();
        String date = baPage.getBirthdayDate();
        String branch = baPage.getBirthdayBranch();

        String testDataPath = Paths.get(System.getProperty("user.dir"),
                "src", "test", "resources", "config", "TestData.xlsx").toString();
        ExcelUtils testDataExcel = new ExcelUtils(testDataPath);
        testDataExcel.writeSheet("Birthday_Automation",
                new String[]{"Employee Name", "Designation", "Birthday Date", "Branch"},
                Collections.singletonList(new String[]{name, designation, date, branch}));
        testDataExcel.save();

        logFailureAndAssert(!name.isEmpty() && !date.isEmpty(),
                "Birthday details were not captured",
                "Birthday details captured and saved in TestData.xlsx");
    }

    @Test(priority = 7, description = "Click Like and verify liked status")// 21/12/2026--added by suraj
    public void likeBirthdayCard() {
        menuDrawer.goToBirthdayAnniversary();

        int previousCount = Integer.parseInt(baPage.likeCount.getText().trim());

        baPage.clickLike();

        Assert.assertTrue(baPage.isLiked(previousCount), "Like functionality failed. Count did not increase by 1.");

    }

    @Test(priority = 8, description = "Verify Comment control is displayed") //21/12/2026--added by suraj
    public void verifyCommentIsDisplayed() {
        menuDrawer.goToBirthdayAnniversary();
        logFailureAndAssert(baPage.isCommentVisible(), "Comment control is not visible", "Comment control is visible");
    }

    @Test(priority = 9, description = "Click Comment and verify Event Details") //21/12/2026--added by suraj
    public void openBirthdayEventDetails() {
        menuDrawer.goToBirthdayAnniversary();
        baPage.clickComment();
        WaitUtils.sleep(1500);
        logFailureAndAssert(baPage.isEventDetailsVisible(), "Event Details page did not open", "Event Details page opened");
        menuDrawer.navigateup();
    }

    @Test(priority = 10, description = "Enter Birthday comment") //21/12/2026--added by suraj
    public void enterBirthdayComment() {
        menuDrawer.goToBirthdayAnniversary();
        baPage.clickComment();
        baPage.enterComment("Happy Birthday! Wishing you a wonderful year ahead.");
        baPage.clickSend();
        ExtentReportListener.logPass("Birthday comment entered");
        menuDrawer.navigateup();
    }

    @Test(priority = 11, description = "Send Birthday comment and verify submission") //21/12/2026--added by suraj
    public void sendBirthdayComment() {
        menuDrawer.goToBirthdayAnniversary();
        baPage.clickComment();
        String comment = "Birthday Wishes";

        baPage.enterComment(comment);
        baPage.clickSend();
        System.out.println("Comment submitted successfully.");

        Assert.assertTrue(baPage.isCommentSubmitted(comment), "Comment submission failed or comment text does not match.");

        System.out.println("Comment matched successfully.");
        baPage.deleteenteredComment();
        System.out.println("Comment deleted successfully.");
        menuDrawer.navigateup();
    }

    @Test(priority = 12, description = "Navigate up and verify navigation") //21/12/2026--added by suraj
    public void navigateUpFromEventDetails() {
        menuDrawer.goToBirthdayAnniversary();
        baPage.clickComment();
        baPage.navigateUp();
        WaitUtils.sleep(1500);
        logFailureAndAssert(baPage.isNavigationSuccessful(),
                "Navigate up did not return to a verified Birthday page",
                "Navigate up navigation verified");
    }
}
