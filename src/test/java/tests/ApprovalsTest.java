package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.*;
import org.testng.asserts.SoftAssert;
import pages.ApprovalsPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


public class ApprovalsTest extends BaseTest {

    LoginPage loginPage;
    ApprovalsPage approvalsPage;
    Menu_drawer menuDrawer;
    ExcelUtils excel;

    private static final String SHEET = "Approvals";
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String timestamp() {
        return LocalDateTime.now().format(TS_FMT);
    }

    /**
     * Approval category definitions: [cardResourceId, labelText, countResourceId]
     */
    private static final String[][] APPROVAL_DEFS = {{"com.orange.payroll:id/llLeaveApproval", "Leave Approvals", "com.orange.payroll:id/tv_leave_approval"}, {"com.orange.payroll:id/regularizationApproval", "Attendance Regularization Approvals", "com.orange.payroll:id/tv_attendanceregularization"}, {"com.orange.payroll:id/llLeaveCancellationApproval", "Leave Cancellation Approvals", "com.orange.payroll:id/tv_leave_cancleapproval"}, {"com.orange.payroll:id/compoffApproval", "Comp-Off Approvals", "com.orange.payroll:id/tv_compoff_approval"}, {"com.orange.payroll:id/ticketApproval", "Ticket Approvals", "com.orange.payroll:id/tv_ticket_approval"}, {"com.orange.payroll:id/claimApproval", "Claim Approvals", "com.orange.payroll:id/tv_claim_approval"}, {"com.orange.payroll:id/exitApproval", "Exit Approvals", "com.orange.payroll:id/tv_exit_approval"}, {"com.orange.payroll:id/travelApprovals", "Travel Approvals", "com.orange.payroll:id/tv_travel_approval"}, {"com.orange.payroll:id/OptionalHolidayApprovals", "Optional Holiday Approvals", "com.orange.payroll:id/tv_OH_count"}};

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
        approvalsPage = new ApprovalsPage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel = new ExcelUtils(ConfigReader.get("excel.output.path"));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-01 : LOGIN
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 1, description = "Login before Approvals module tests")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(ConfigReader.get("serverName"), ConfigReader.get("username"), ConfigReader.get("password"));
        ExtentReportListener.logPass("Login completed");
        excel.appendTestResult(SHEET, "initiateLogin", "PASS", "Login successful", "OK", "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-02 : NAVIGATE TO APPROVALS AND VERIFY PAGE
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 2, description = "Navigate to Approvals module and verify page loads")
    public void verifyApprovalsNavigation() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        boolean displayed = approvalsPage.isApprovalsPageDisplayed();
        System.out.println("Approvals page displayed: " + displayed);

        ExtentReportListener.logStep("Verifying Approvals page title");
        Assert.assertTrue(displayed, "Approvals page did not load – title not visible");
        ExtentReportListener.logPass("Approvals page navigation verified");

        excel.appendTestResult(SHEET, "verifyApprovalsNavigation", displayed ? "PASS" : "FAIL", "Approvals page title visible", String.valueOf(displayed), "");
        excel.save();

        // Log to Execution_Log sheet
        List<String[]> execLog = new ArrayList<>();
        execLog.add(new String[]{timestamp(), "verifyApprovalsNavigation", displayed ? "PASS" : "FAIL", "Approvals page loaded"});
        excel.writeSheet("Execution_Log", new String[]{"Timestamp", "TestName", "Status", "Notes"}, execLog);
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-03 : CAPTURE ALL APPROVAL COUNTS
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 3, description = "Capture all approval category counts and write to Excel")
    public void captureAllApprovalCounts() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Approvals page not loaded");

        List<String[]> categories = approvalsPage.getAllApprovalCategories();
        System.out.println("Approval categories found: " + categories.size());

        WaitUtils.sleep(4000);

        SoftAssert sa = new SoftAssert();
        for (String[] cat : categories) {
            String cardId = cat[0];
            String label = cat[1];
            String count = cat[3];
            boolean visible = Boolean.parseBoolean(cat[4]);

            System.out.printf("%-45s | Count: %-4s | Visible: %s%n", label, count, visible);
            ExtentReportListener.logStep(label + " → count=" + count + " visible=" + visible);

            sa.assertTrue(visible, "Approval card not visible: " + label);
            sa.assertFalse(count.isEmpty(), "Count is empty for: " + label);
        }

        // Write to All_Approvals_Count sheet
        List<String[]> rows = new ArrayList<>();
        for (String[] cat : categories) {
            rows.add(new String[]{timestamp(), cat[1], cat[3], cat[4]});
        }
        excel.writeSheet("All_Approvals_Count", new String[]{"Timestamp", "ApprovalType", "Count", "Visible"}, rows);
        excel.save();

        sa.assertAll();
        ExtentReportListener.logPass("All approval counts captured: " + categories.size() + " categories");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-04 : VERIFY ALL APPROVAL CARDS ARE CLICKABLE
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 4, description = "Verify all approval category cards are clickable")
    public void verifyAllApprovalCardsClickable() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        SoftAssert sa = new SoftAssert();
        for (String[] def : APPROVAL_DEFS) {
            String cardId = def[0];
            String label = def[1];
            boolean clickable = approvalsPage.isElementClickable(cardId);
            System.out.println(label + " clickable: " + clickable);
            ExtentReportListener.logStep(label + " clickable=" + clickable);
            sa.assertTrue(clickable, "Approval card not clickable: " + label);
        }
        sa.assertAll();
        ExtentReportListener.logPass("All approval cards verified as clickable");

        excel.appendTestResult(SHEET, "verifyAllApprovalCardsClickable", "PASS", "All 9 approval cards clickable", "9 cards", "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-05 : LOOP THROUGH ALL APPROVAL TYPES – OPEN EACH AND CAPTURE DATA
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 5, description = "Open each approval type sequentially and capture page data")
    public void loopThroughAllApprovalTypes() {
        List<String[]> pageCountRows = new ArrayList<>();
        List<String[]> appRows = new ArrayList<>();
        int passCount = 0;
        int failCount = 0;

        // Open menu drawer only once and wait for the 4 seconds to load the data and then start the loop
        menuDrawer.goToApprovals();
        WaitUtils.sleep(4000);

        for (String[] def : APPROVAL_DEFS) {
            String cardId = def[0];
            String label = def[1];


            try {
                // Navigate to Approvals page before each card click
                // menuDrawer.goToApprovals();
                //WaitUtils.sleep(1500);

                Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Approvals page not loaded before clicking: " + label);

                WaitUtils.sleep(4000);
                // Capture count before opening
                String countBefore = approvalsPage.getTextById(def[2]);

                // Click the card
                ExtentReportListener.logStep("Opening: " + label);
                approvalsPage.clickApprovalCard(cardId);
                WaitUtils.sleep(4000);

                // Capture detail screen state
                boolean noData = approvalsPage.isNoDataDisplayed();
                int rowCount = approvalsPage.getApplicationRowCount();
                String title = approvalsPage.getCurrentScreenTitle();

                System.out.printf("%-45s | Count: %-4s | Rows: %-3d | NoData: %s%n", label, countBefore, rowCount, noData);
                ExtentReportListener.logPass(label + " opened | rows=" + rowCount + " noData=" + noData);

                // Write to Approval_Page_Count sheet
                pageCountRows.add(new String[]{timestamp(), label, countBefore, String.valueOf(rowCount), String.valueOf(noData), title});

                // If there are application rows, capture each one
                if (rowCount > 0) {
                    for (int i = 0; i < rowCount; i++) {
                        appRows.add(new String[]{timestamp(), label, String.valueOf(i + 1), "Row " + (i + 1) + " present", "N/A"});
                    }
                }
                // new added line for the navigate back
                passCount++;
                approvalsPage.clickNavigateUp();
                WaitUtils.sleep(1000);

// Verify navigation
                Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Failed to return to Approvals page after: " + label);

            } catch (Exception e) {
                System.out.println("⚠️  Failed to open [" + label + "]: " + e.getMessage());
                ExtentReportListener.logFail("Failed to open: " + label + " | " + e.getMessage());
                pageCountRows.add(new String[]{timestamp(), label, "N/A", "0", "ERROR", e.getMessage()});
                failCount++;
            }

        }

        // Write collected data to Excel
        excel.writeSheet("Approval_Page_Count", new String[]{"Timestamp", "ApprovalType", "CountOnMain", "RowsInDetail", "NoData", "ScreenTitle"}, pageCountRows);

        if (!appRows.isEmpty()) {
            excel.writeSheet("Approval_Applications", new String[]{"Timestamp", "ApprovalType", "RowNumber", "RowData", "Status"}, appRows);
        }

        // Execution log
        List<String[]> execLog = new ArrayList<>();
        execLog.add(new String[]{timestamp(), "loopThroughAllApprovalTypes", failCount == 0 ? "PASS" : "PARTIAL", "Pass=" + passCount + " Fail=" + failCount});
        excel.writeSheet("Execution_Log", new String[]{"Timestamp", "TestName", "Status", "Notes"}, execLog);
        excel.save();

        ExtentReportListener.logPass("Loop complete: " + passCount + " passed, " + failCount + " failed");

        Assert.assertEquals(failCount, 0, failCount + " approval type(s) failed to open. Check Extent Report.");
        approvalsPage.clickNavigateUp();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-06 : VERIFY LEAVE APPROVALS DETAIL SCREEN
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 6, description = "Open Leave Approvals and verify detail screen")
    public void verifyLeaveApprovalsDetail() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        String countBefore = approvalsPage.getLeaveApprovalCount();
        System.out.println("Leave Approvals count: " + countBefore);

        approvalsPage.clickLeaveApprovals();
        WaitUtils.sleep(2000);

        boolean noData = approvalsPage.isNoDataDisplayed();
        int rowCount = approvalsPage.getApplicationRowCount();

        System.out.println("Leave Approvals detail: noData=" + noData + " rows=" + rowCount);
        ExtentReportListener.logPass("Leave Approvals detail: count=" + countBefore + " rows=" + rowCount + " noData=" + noData);

        // Validate count consistency
        if (!countBefore.isEmpty() && !countBefore.equals("0")) {
            Assert.assertFalse(noData, "Leave Approvals count=" + countBefore + " but detail shows No Data");
        }

        approvalsPage.clickNavigateUp();
        WaitUtils.sleep(1500);
        Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Did not return to Approvals page after back navigation");

        excel.appendTestResult(SHEET, "verifyLeaveApprovalsDetail", "PASS", "Leave Approvals detail verified", "count=" + countBefore + " rows=" + rowCount, "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-07 : VERIFY REGULARIZATION APPROVALS DETAIL SCREEN
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 7, description = "Open Attendance Regularization Approvals and verify detail")
    public void verifyRegularizationApprovalsDetail() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        String count = approvalsPage.getRegularizationCount();
        approvalsPage.clickRegularizationApprovals();
        WaitUtils.sleep(2000);

        boolean noData = approvalsPage.isNoDataDisplayed();
        System.out.println("Regularization detail: count=" + count + " noData=" + noData);
        ExtentReportListener.logPass("Regularization Approvals: count=" + count + " noData=" + noData);

        approvalsPage.clickNavigateUp();
        WaitUtils.sleep(1500);
        Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Did not return to Approvals page");

        excel.appendTestResult(SHEET, "verifyRegularizationApprovalsDetail", "PASS", "Regularization detail verified", "count=" + count, "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-08 : VERIFY COMP-OFF APPROVALS DETAIL SCREEN
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 8, description = "Open Comp-Off Approvals and verify detail screen")
    public void verifyCompOffApprovalsDetail() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        String count = approvalsPage.getCompOffCount();
        approvalsPage.clickCompOffApprovals();
        WaitUtils.sleep(2000);

        boolean noData = approvalsPage.isNoDataDisplayed();
        System.out.println("Comp-Off detail: count=" + count + " noData=" + noData);
        ExtentReportListener.logPass("Comp-Off Approvals: count=" + count + " noData=" + noData);

        approvalsPage.clickNavigateUp();
        WaitUtils.sleep(1500);
        Assert.assertTrue(approvalsPage.isApprovalsPageDisplayed(), "Did not return to Approvals page");

        excel.appendTestResult(SHEET, "verifyCompOffApprovalsDetail", "PASS", "Comp-Off detail verified", "count=" + count, "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-09 : VERIFY NAVIGATION BACK FROM EACH APPROVAL TYPE
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 9, description = "Verify back navigation from each approval detail screen")
    public void verifyBackNavigationFromAllApprovals() {
        int failCount = 0;

        for (String[] def : APPROVAL_DEFS) {
            String cardId = def[0];
            String label = def[1];

            try {
                menuDrawer.goToApprovals();
                WaitUtils.sleep(1500);

                approvalsPage.clickApprovalCard(cardId);
                WaitUtils.sleep(2000);

                approvalsPage.clickNavigateUp();
                WaitUtils.sleep(1500);

                boolean backOnApprovals = approvalsPage.isApprovalsPageDisplayed();
                System.out.println("Back from [" + label + "]: " + backOnApprovals);

                if (!backOnApprovals) {
                    ExtentReportListener.logFail("Back navigation failed from: " + label);
                    failCount++;
                } else {
                    ExtentReportListener.logPass("Back navigation OK from: " + label);
                }

            } catch (Exception e) {
                System.out.println("⚠️  Back navigation error [" + label + "]: " + e.getMessage());
                failCount++;
            }
        }

        excel.appendTestResult(SHEET, "verifyBackNavigationFromAllApprovals", failCount == 0 ? "PASS" : "FAIL", "Back navigation from all approval types", "failures=" + failCount, "");
        excel.save();

        Assert.assertEquals(failCount, 0, failCount + " approval type(s) failed back navigation");
        ExtentReportListener.logPass("Back navigation verified for all " + APPROVAL_DEFS.length + " types");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-10 : VERIFY NO CRASH WHEN SWITCHING BETWEEN APPROVAL TYPES
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 10, description = "Verify no crash when rapidly switching between approval types")
    public void verifyNoCrashOnApprovalSwitching() {
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        // Open first 3 types rapidly and verify no crash
        String[] rapidCards = {"com.orange.payroll:id/llLeaveApproval", "com.orange.payroll:id/regularizationApproval", "com.orange.payroll:id/compoffApproval"};

        for (String cardId : rapidCards) {
            try {
                menuDrawer.goToApprovals();
                WaitUtils.sleep(1000);
                approvalsPage.clickApprovalCard(cardId);
                WaitUtils.sleep(1500);
                approvalsPage.clickNavigateUp();
                WaitUtils.sleep(1000);
            } catch (Exception e) {
                System.out.println("⚠️  Rapid switch error [" + cardId + "]: " + e.getMessage());
            }
        }

        // Verify app is still on Approvals page (no crash)
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);
        boolean appStillRunning = approvalsPage.isApprovalsPageDisplayed();
        Assert.assertTrue(appStillRunning, "App crashed or navigated away after rapid approval switching");

        ExtentReportListener.logPass("No crash on rapid approval switching");
        excel.appendTestResult(SHEET, "verifyNoCrashOnApprovalSwitching", "PASS", "No crash on rapid switching", "3 types tested", "");
        excel.save();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  TC-11 : WRITE FINAL EXECUTION SUMMARY
    // ═════════════════════════════════════════════════════════════════════════
    @Test(priority = 11, description = "Write final execution summary to Excel Execution_Log sheet")
    public void writeFinalExecutionSummary() {
        List<String[]> summary = new ArrayList<>();
        summary.add(new String[]{timestamp(), "ApprovalsTest Suite", "COMPLETE", "All approval types verified: " + APPROVAL_DEFS.length + " categories"});

        // Capture final counts
        menuDrawer.goToApprovals();
        WaitUtils.sleep(2000);

        if (approvalsPage.isApprovalsPageDisplayed()) {
            for (String[] def : APPROVAL_DEFS) {
                String count = approvalsPage.getTextById(def[2]);
                summary.add(new String[]{timestamp(), def[1], "COUNT=" + count, "Final state"});
                System.out.println("Final count [" + def[1] + "]: " + count);
            }
        }

        excel.writeSheet("Execution_Log", new String[]{"Timestamp", "TestName", "Status", "Notes"}, summary);
        excel.save();

        ExtentReportListener.logPass("Final execution summary written to Excel");
        System.out.println("✅ ApprovalsTest execution complete. Excel report saved.");
    }
    @DataProvider(name = "approvalCards")
    public Object[][] getApprovalCards() {
        return new Object[][] {
                { "card_leave_id",   "Leave Approval",   "count_leave_id"   },
                { "card_expense_id", "Expense Approval", "count_expense_id" }
        };
    }


    // This is not working currently
    @Test(priority = 12)
    @Parameters({ "cardId", "approvalName", "countId" })
    public void verifyRecordCountAndActualCount(
            @Optional("card_leave_id") String cardId,
            @Optional("Leave Approval")String approvalName,
            @Optional("count_leave_id") String countId) {

        String countBefore = approvalsPage.getTextById(countId);

        // new loop added
        String cleanedCount = (countBefore == null) ? "" : countBefore.trim();

        if (cleanedCount.isEmpty()) {
            ExtentReportListener.logFail(
                    approvalName + " Count text was empty for locator ID: " + countId
            );
            approvalsPage.clickNavigateUp();
            return;
        }
        // loop ends here

        int cardCount = Integer.parseInt(countBefore.trim());

        approvalsPage.clickApprovalCard(cardId);

        int actualRecordCount = approvalsPage.getTotalApplicationCount();

        boolean countMatched = cardCount == actualRecordCount;

        if (countMatched) {

            ExtentReportListener.logPass(
                    approvalName + " Count Matched: " + cardCount
            );

        } else {

            ExtentReportListener.logFail(
                    approvalName + " Count Mismatch! Card Count: "
                            + cardCount + " | Actual Records: " + actualRecordCount
            );
        }

        approvalsPage.clickNavigateUp();
    }



}