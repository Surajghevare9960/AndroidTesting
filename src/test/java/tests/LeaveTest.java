package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import listeners.ExtentReportListener;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.Clocking;
import pages.LeavePage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LeaveTest extends BaseTest {

    LoginPage   loginPage;
    LeavePage   leavePage;
    Menu_drawer menuDrawer;
    ExcelUtils  excel;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String SHEET = "Leave";

    private String today()           { return LocalDate.now().format(DATE_FMT); }
    private String futureDate(int d) { return LocalDate.now().plusDays(d).format(DATE_FMT); }
    private String currentMonth()    { return LocalDate.now().format(DateTimeFormatter.ofPattern("MMM")); }
    private String currentYear()     { return String.valueOf(LocalDate.now().getYear()); }
    private String previousYear()    { return String.valueOf(LocalDate.now().getYear() - 1); }

    // Shared state for record-verification tests
    private String submittedLeaveType = "";
    private String submittedFromDate  = "";
    private String submittedToDate    = "";
    private String submittedDays      = "";
    private String submittedReason    = "";

    // navigate to the Menu--> Leave page

    // Navigate to the Menu--> Leavepage --> Click on add button


    private void logResult(String test, boolean pass, String desc, String actual) {
        String s = pass ? "PASS" : "FAIL";
        if (pass) ExtentReportListener.logPass(desc); else ExtentReportListener.logFail(desc);
        excel.appendTestResult(SHEET, test, s, desc, actual, "");
        excel.save();
    }

    @BeforeMethod
    public void initPages() {
        loginPage  = new LoginPage(driver);
        leavePage  = new LeavePage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel      = new ExcelUtils(ConfigReader.get("excel.output.path"));
        // Initialize Page Class
        //leavePage = new LeavePage(BaseTest.driver);
        //menuDrawer = new Menu_drawer(driver);
    }

    // TC-01
    @Test(priority = 1, description = "Login before Leave module tests")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(ConfigReader.get("serverName"), ConfigReader.get("username"), ConfigReader.get("password"));
        ExtentReportListener.logPass("Login completed");
    }

    // TC-02
    @Test(priority = 2, description = "Navigate to Leave module and verify page loads")
    public void testLeavePageNavigation() {
        leavePage.goToLeave();
        boolean displayed = leavePage.isLeavePageDisplayed();
        System.out.println("Leave page displayed: " + displayed);
        logResult("testLeavePageNavigation", displayed, "Leave page title visible", String.valueOf(displayed));
        Assert.assertTrue(displayed, "Leave page did not load");
    }

    // TC-03
    @Test(priority = 3, description = "Validate Leave Balance – Code, Opening, Used, Balance calculation")
    public void testLeaveBalance() {
        leavePage.goToLeave();
        leavePage.clickBalanceTab();
        WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isBalanceHeaderVisible(), "Balance header not visible");

        List<WebElement> codes    = leavePage.getAllLeaveCodeElements();
        List<WebElement> openings = leavePage.getAllOpeningElements();
        List<WebElement> useds    = leavePage.getAllUsedElements();
        List<WebElement> balances = leavePage.getAllBalanceElements();

        List<String[]> rows = new ArrayList<>();
        SoftAssert sa = new SoftAssert();

        for (int i = 0; i < codes.size(); i++) {
            String code    = codes.get(i).getText().trim();
            String opening = i < openings.size() ? openings.get(i).getText().trim() : "0";
            String used    = i < useds.size()    ? useds.get(i).getText().trim()    : "0";
            String balance = i < balances.size() ? balances.get(i).getText().trim() : "0";
            rows.add(new String[]{code, opening, used, balance});
            System.out.printf("Code:%-6s Opening:%-4s Used:%-4s Balance:%s%n", code, opening, used, balance);
            try {
                double dO = Double.parseDouble(opening);
                double dU = Double.parseDouble(used);
                double dB = Double.parseDouble(balance);
                sa.assertTrue(dO >= 0, "Opening negative for: " + code);
                sa.assertTrue(dU >= 0, "Used negative for: " + code);
                if (!code.equalsIgnoreCase("LWP")) {
                    sa.assertTrue(dB >= 0, "Balance negative for: " + code);
                    sa.assertTrue(dU <= dO, "Used > Opening for: " + code);
                }
                double expected = dO - dU;
                Assert.assertEquals(dB, expected, 0.01,
                    "Balance calculation incorrect for code: " + code + " Expected:" + expected + " Actual:" + dB);
                ExtentReportListener.logPass("Balance OK – " + code + " O=" + opening + " U=" + used + " B=" + balance);
            } catch (NumberFormatException nfe) {
                System.out.println("Non-numeric balance for [" + code + "] – skipping math");
            }
        }
        excel.writeSheet("Leave_Balance", new String[]{"Code", "Opening", "Used", "Balance"}, rows);
        excel.save();
        sa.assertAll();
    }

    // TC-04
    @Test(priority = 4, description = "Validate Month filter")
    public void testMonthFilter() {
        leavePage.goToLeave();
        Assert.assertTrue(leavePage.isMonthSelectorDisplayed(), "Month selector not displayed");
        Assert.assertFalse(leavePage.getSelectedMonth().isEmpty(), "Month selector empty");
        leavePage.clickMonth(); WaitUtils.sleep(1500);
        leavePage.selectMonthByText(currentMonth()); WaitUtils.sleep(500);
        leavePage.clickApply(); WaitUtils.sleep(2000);
        String selected = leavePage.getSelectedMonth();
        Assert.assertFalse(selected.isEmpty(), "Month empty after selection");
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Leave page crashed after month change");
        logResult("testMonthFilter", true, "Month filter applied", "month=" + selected);
    }

    // TC-05
    @Test(priority = 5, description = "Validate Year filter")
    public void testYearFilter() {
        leavePage.goToLeave();
        Assert.assertTrue(leavePage.isYearSelectorDisplayed(), "Year selector not displayed");
        Assert.assertFalse(leavePage.getSelectedYear().isEmpty(), "Year selector empty");
        leavePage.clickYear(); WaitUtils.sleep(1500);
        leavePage.selectYearByText(currentYear()); WaitUtils.sleep(500);
        leavePage.clickApply(); WaitUtils.sleep(2000);
        String selected = leavePage.getSelectedYear();
        Assert.assertFalse(selected.isEmpty(), "Year empty after selection");
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Leave page crashed after year change");
        logResult("testYearFilter", true, "Year filter applied", "year=" + selected);
    }

    // TC-06
    @Test(priority = 6, description = "Validate Month + Year combinations")
    public void testMonthYearCombination() {
        leavePage.goToLeave();
        // Combo 1: Current Month + Current Year
        leavePage.clickMonth(); WaitUtils.sleep(1000); leavePage.selectMonthByText(currentMonth()); WaitUtils.sleep(500);
        leavePage.clickYear();  WaitUtils.sleep(1000); leavePage.selectYearByText(currentYear());   WaitUtils.sleep(500);
        leavePage.clickApply(); WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Crash: Current Month + Current Year");
        // Combo 2: Current Month + Previous Year
        leavePage.clickMonth(); WaitUtils.sleep(1000); leavePage.selectMonthByText(currentMonth()); WaitUtils.sleep(500);
        leavePage.clickYear();  WaitUtils.sleep(1000); leavePage.selectYearByText(previousYear());  WaitUtils.sleep(500);
        leavePage.clickApply(); WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Crash: Current Month + Previous Year");
        // Combo 3: January + Current Year
        leavePage.clickMonth(); WaitUtils.sleep(1000); leavePage.selectMonthByText("Jan");          WaitUtils.sleep(500);
        leavePage.clickYear();  WaitUtils.sleep(1000); leavePage.selectYearByText(currentYear());   WaitUtils.sleep(500);
        leavePage.clickApply(); WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Crash: January + Current Year");
        logResult("testMonthYearCombination", true, "3 Month+Year combinations OK", "3 combos");
    }

    // TC-07
    @Test(priority = 7, description = "Validate Comp-Off option")
    public void testCompOff() {
        leavePage.goToLeave();
        boolean present = leavePage.isCompOffDisplayed();
        if (present) {
            leavePage.clickCompOff(); WaitUtils.sleep(2000);
            leavePage.clickBack();   WaitUtils.sleep(1500);
            Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Did not return to Leave page after Comp-Off");
            logResult("testCompOff", true, "Comp-Off clickable and back works", "present=true");
        } else {
            logResult("testCompOff", true, "Comp-Off not available (SKIP)", "present=false");
        }
    }

    // TC-08
    @Test(priority = 8, description = "Validate Add button – visibility, enabled, opens form")
    public void testAddLeave() {
        leavePage.goToLeave();
        Assert.assertTrue(leavePage.isAddButtonDisplayed(), "Add Leave button not visible");
        Assert.assertTrue(leavePage.isAddButtonEnabled(),   "Add Leave button not enabled");
        leavePage.clickAdd(); WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isLeaveFormDisplayed(), "Leave Application form did not open");
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(leavePage.isElementPresent("android:id/text1"),                    "Leave Type spinner missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_dateTime"), "From Date missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_ToDate"),   "To Date missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_reason"),   "Reason missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/buttonSave"),     "Submit button missing");
        sa.assertAll();
        leavePage.clickBack(); WaitUtils.sleep(1500);
        logResult("testAddLeave", true, "Add button opens form with all fields", "form=visible");
    }

    // TC-09
    @Test(priority = 9, description = "Inspect and validate all fields on the Leave Application form")
    public void testLeaveFormFields() {
        leavePage.openAddLeaveForm();
        SoftAssert sa = new SoftAssert();
        sa.assertTrue(leavePage.isElementPresent("android:id/text1"),                    "Leave Type spinner missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_dateTime"), "From Date missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_ToDate"),   "To Date missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_days"),     "Days field missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/input_reason"),   "Reason missing");
        sa.assertTrue(leavePage.isElementPresent("com.orange.payroll:id/buttonSave"),     "Submit button missing");
        sa.assertAll();
        leavePage.clickBack(); WaitUtils.sleep(1500);
        logResult("testLeaveFormFields", true, "All form fields verified", "6 fields");
    }

    // TC-10
    @Test(priority = 10, description = "Apply leave using available balance – positive test")
    public void testApplyLeaveWithAvailableBalance() {
        leavePage.goToLeave();
        leavePage.clickBalanceTab(); WaitUtils.sleep(2000);
        List<WebElement> codes    = leavePage.getAllLeaveCodeElements();
        List<WebElement> balances = leavePage.getAllBalanceElements();
        String codeToApply = "";
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i).getText().trim();
            if (code.equalsIgnoreCase("LWP")) continue;
            try {
                double bal = Double.parseDouble(i < balances.size() ? balances.get(i).getText().trim() : "0");
                if (bal > 0) { codeToApply = code; break; }
            } catch (NumberFormatException ignored) {}
        }
        if (codeToApply.isEmpty()) {
            logResult("testApplyLeaveWithAvailableBalance", true, "No leave type with available balance (SKIP)", "balance=0");
            return;
        }
        leavePage.clickBack(); WaitUtils.sleep(1000);
        leavePage.openAddLeaveForm();
        submittedLeaveType = codeToApply;
        submittedFromDate  = futureDate(5);
        submittedToDate    = futureDate(5);
        submittedReason    = "Automation test – " + System.currentTimeMillis();
        leavePage.selectLeaveType(codeToApply); WaitUtils.sleep(1000);
        leavePage.enterFromDate(submittedFromDate); WaitUtils.sleep(500);
        leavePage.enterToDate(submittedToDate);     WaitUtils.sleep(1000);
        submittedDays = leavePage.getNumberOfDays();
        leavePage.enterReason(submittedReason);     WaitUtils.sleep(500);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit(); WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(2000);
        boolean done = leavePage.isLeavePageDisplayed() || leavePage.isValidationMessageDisplayed();
        logResult("testApplyLeaveWithAvailableBalance", done, "Leave applied with available balance", "code=" + codeToApply);
        Assert.assertTrue(done, "Leave application did not complete");
    }

    // TC-11
    @Test(priority = 11, description = "Verify leave balance after submitting an application",
          dependsOnMethods = "testApplyLeaveWithAvailableBalance")
    public void testLeaveBalanceAfterApplication() {
        if (submittedLeaveType.isEmpty()) { return; }
        leavePage.goToLeave();
        leavePage.clickBalanceTab(); WaitUtils.sleep(2000);
        List<WebElement> codes    = leavePage.getAllLeaveCodeElements();
        List<WebElement> balances = leavePage.getAllBalanceElements();
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i).getText().trim();
            if (code.equalsIgnoreCase(submittedLeaveType)) {
                String balAfter = i < balances.size() ? balances.get(i).getText().trim() : "";
                System.out.println("Balance after application [" + code + "]: " + balAfter);
                ExtentReportListener.logPass("Balance after application [" + code + "]: " + balAfter);
                logResult("testLeaveBalanceAfterApplication", true, "Balance captured", "code=" + code + " balance=" + balAfter);
                return;
            }
        }
        logResult("testLeaveBalanceAfterApplication", true, "Leave code not found in balance table (SKIP)", submittedLeaveType);
    }

    // TC-12
    @Test(priority = 12, description = "Apply Leave Without Pay (LWP)")
    public void testApplyLWP() {
        leavePage.openAddLeaveForm();
        if (!leavePage.isLeaveFormDisplayed()) {
            leavePage.clickBack();
            logResult("testApplyLWP", true, "Form not displayed (SKIP)", "");
            return;
        }
        leavePage.selectLeaveType("LWP"); WaitUtils.sleep(1000);
        leavePage.enterFromDate(futureDate(10)); WaitUtils.sleep(500);
        leavePage.enterToDate(futureDate(10));   WaitUtils.sleep(1000);
        leavePage.enterReason("LWP automation test – " + System.currentTimeMillis()); WaitUtils.sleep(500);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit(); WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(2000);
        boolean done = leavePage.isLeavePageDisplayed() || leavePage.isValidationMessageDisplayed();
        logResult("testApplyLWP", done, "LWP application submitted", "LWP");
        Assert.assertTrue(done, "LWP application did not complete");
    }

    // TC-13
    @Test(priority = 13, description = "Negative: Apply more days than available balance")
    public void testInsufficientBalance() {
        leavePage.goToLeave();
        leavePage.clickBalanceTab(); WaitUtils.sleep(2000);
        List<WebElement> codes    = leavePage.getAllLeaveCodeElements();
        List<WebElement> balances = leavePage.getAllBalanceElements();
        String codeToTest = "";
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i).getText().trim();
            if (code.equalsIgnoreCase("LWP")) continue;
            try {
                double bal = Double.parseDouble(i < balances.size() ? balances.get(i).getText().trim() : "0");
                if (bal < 30) { codeToTest = code; break; }
            } catch (NumberFormatException ignored) {}
        }
        if (codeToTest.isEmpty()) {
            logResult("testInsufficientBalance", true, "No suitable leave type (SKIP)", "");
            return;
        }
        leavePage.clickBack(); WaitUtils.sleep(1000);
        leavePage.openAddLeaveForm();
        leavePage.selectLeaveType(codeToTest); WaitUtils.sleep(1000);
        leavePage.enterFromDate(today());       WaitUtils.sleep(500);
        leavePage.enterToDate(futureDate(29));  WaitUtils.sleep(1000);
        leavePage.enterReason("Insufficient balance test"); WaitUtils.sleep(500);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit(); WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(2000);
        boolean blocked = leavePage.isValidationMessageDisplayed() || leavePage.isLeaveFormDisplayed();
        if (leavePage.isValidationMessageDisplayed()) {
            System.out.println("Validation message: " + leavePage.getValidationMessage());
        }
        logResult("testInsufficientBalance", blocked, "Insufficient balance blocked", "blocked=" + blocked);
        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);
    }

    // TC-14
    @Test(priority = 14, description = "Date validation – same day, reversed dates, future date")
    public void testInvalidDateValidation() {
        // Case 1: Same day
        leavePage.openAddLeaveForm();
        leavePage.enterFromDate(futureDate(7)); WaitUtils.sleep(500);
        leavePage.enterToDate(futureDate(7));   WaitUtils.sleep(1000);
        System.out.println("Same-day days: " + leavePage.getNumberOfDays());
        leavePage.clickBack(); WaitUtils.sleep(1500); leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);

        // Case 2: Reversed dates (From > To)
        leavePage.openAddLeaveForm();
        leavePage.enterFromDate(futureDate(10)); WaitUtils.sleep(500);
        leavePage.enterToDate(futureDate(5));    WaitUtils.sleep(1000);
        leavePage.enterReason("Reversed date test"); WaitUtils.sleep(500);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit(); WaitUtils.sleep(3000); leavePage.dismissAlertIfPresent(); WaitUtils.sleep(2000);
        boolean reversedBlocked = leavePage.isValidationMessageDisplayed() || leavePage.isLeaveFormDisplayed();
        System.out.println("Reversed date blocked: " + reversedBlocked);
        leavePage.clickBack(); WaitUtils.sleep(1500); leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);

        // Case 3: Future date (allowed)
        leavePage.openAddLeaveForm();
        leavePage.enterFromDate(futureDate(15)); WaitUtils.sleep(500);
        leavePage.enterToDate(futureDate(15));   WaitUtils.sleep(1000);
        System.out.println("Future date days: " + leavePage.getNumberOfDays());
        leavePage.clickBack(); WaitUtils.sleep(1500); leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);

        logResult("testInvalidDateValidation", true, "Date validation cases executed", "3 cases");
    }

    // TC-15
    @Test(priority = 15, description = "Mandatory field validation – submit without required fields")
    public void testMandatoryFieldValidation() {
        // Submit with no fields filled
        leavePage.openAddLeaveForm();
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit();
        WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent();
        WaitUtils.sleep(2000);

        boolean validationShown = leavePage.isValidationMessageDisplayed()
            || leavePage.isLeaveFormDisplayed();
        System.out.println("Empty form blocked: " + validationShown);
        if (leavePage.isValidationMessageDisplayed()) {
            System.out.println("Validation msg: " + leavePage.getValidationMessage());
        }
        logResult("testMandatoryFieldValidation", validationShown,
            "Empty form submission blocked", "blocked=" + validationShown);

        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);

        // Submit with leave type selected but no dates
        leavePage.openAddLeaveForm();
        leavePage.selectLeaveType("CL"); WaitUtils.sleep(1000);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}
        leavePage.clickSubmit();
        WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(2000);
        boolean noDateBlocked = leavePage.isValidationMessageDisplayed()
            || leavePage.isLeaveFormDisplayed();
        System.out.println("No-date blocked: " + noDateBlocked);
        logResult("testMandatoryFieldValidation_NoDates", noDateBlocked,
            "Submission without dates blocked", "blocked=" + noDateBlocked);

        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);
    }

    // TC-16
    @Test(priority = 16, description = "Half-day leave validation – if supported by the application")
    public void testHalfDayLeave() {
        leavePage.openAddLeaveForm();
        // Check if half-day option exists (checkbox or spinner item)
        boolean halfDayPresent =
            leavePage.isElementPresent("com.orange.payroll:id/checkBoxHalfDay")
            || !driver.findElements(By.xpath(
                "//android.widget.CheckBox[contains(@resource-id,'halfDay')]")).isEmpty()
            || !driver.findElements(By.xpath(
                "//android.widget.TextView[@text='Half Day']")).isEmpty();

        System.out.println("Half-day option present: " + halfDayPresent);

        if (halfDayPresent) {
            // Click half-day checkbox/option
            try {
                if (leavePage.isElementPresent("com.orange.payroll:id/checkBoxHalfDay")) {
                    driver.findElement(By.id("com.orange.payroll:id/checkBoxHalfDay")).click();
                } else {
                    driver.findElement(By.xpath(
                        "//android.widget.TextView[@text='Half Day']")).click();
                }
                WaitUtils.sleep(1000);
                String days = leavePage.getNumberOfDays();
                System.out.println("Half-day days value: " + days);
                ExtentReportListener.logPass("Half-day option clicked – days=" + days);
            } catch (Exception e) {
                System.out.println("Half-day click failed: " + e.getMessage());
            }
            logResult("testHalfDayLeave", true, "Half-day option present and clickable", "present=true");
        } else {
            ExtentReportListener.logStep("Half-day option not present for this leave type – SKIP");
            logResult("testHalfDayLeave", true, "Half-day not available (SKIP)", "present=false");
        }

        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);
    }

    // TC-17
    @Test(priority = 17, description = "Overlapping leave – attempt to apply leave over existing period")
    public void testOverlappingLeave() {
        if (submittedFromDate.isEmpty()) {
            ExtentReportListener.logStep("No previously submitted leave to overlap – SKIP");
            logResult("testOverlappingLeave", true, "No prior leave to overlap (SKIP)", "");
            return;
        }

        leavePage.openAddLeaveForm();
        if (!leavePage.isLeaveFormDisplayed()) {
            leavePage.clickBack();
            logResult("testOverlappingLeave", true, "Form not displayed (SKIP)", "");
            return;
        }

        // Attempt to apply leave on the same date as a previously submitted leave
        leavePage.selectLeaveType(submittedLeaveType.isEmpty() ? "CL" : submittedLeaveType);
        WaitUtils.sleep(1000);
        leavePage.enterFromDate(submittedFromDate);
        WaitUtils.sleep(500);
        leavePage.enterToDate(submittedToDate);
        WaitUtils.sleep(1000);
        leavePage.enterReason("Overlap test – " + System.currentTimeMillis());
        WaitUtils.sleep(500);
        try { driver.hideKeyboard(); } catch (Exception ignored) {}

        leavePage.clickSubmit();
        WaitUtils.sleep(3000);
        leavePage.dismissAlertIfPresent();
        WaitUtils.sleep(2000);

        boolean overlapHandled = leavePage.isValidationMessageDisplayed()
            || leavePage.isLeaveFormDisplayed()
            || leavePage.isLeavePageDisplayed();

        if (leavePage.isValidationMessageDisplayed()) {
            System.out.println("Overlap validation msg: " + leavePage.getValidationMessage());
        }
        System.out.println("Overlap handled: " + overlapHandled);
        logResult("testOverlappingLeave", overlapHandled,
            "Overlapping leave handled by application", "handled=" + overlapHandled);

        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);
    }

    // TC-18
    @Test(priority = 18, description = "Verify Leave Record panel after submission",
          dependsOnMethods = "testApplyLeaveWithAvailableBalance")
    public void testLeaveRecordVerification() {
        if (submittedLeaveType.isEmpty()) {
            ExtentReportListener.logStep("No leave submitted in TC-10 – SKIP");
            logResult("testLeaveRecordVerification", true, "No prior submission (SKIP)", "");
            return;
        }

        leavePage.goToLeave();
        // Click Status tab to see records
        leavePage.clickStatusTab();
        WaitUtils.sleep(2000);

        List<WebElement> leaveTypes = leavePage.getAllRecordLeaveTypeElements();
        System.out.println("Leave records visible: " + leaveTypes.size());

        if (leaveTypes.isEmpty()) {
            ExtentReportListener.logStep("No leave records visible in Status tab");
            logResult("testLeaveRecordVerification", true, "No records visible (SKIP)", "");
            return;
        }

        // Capture first record values
        String actualLeaveType  = leavePage.getFirstRecordLeaveType();
        String actualFromDate   = leavePage.getFirstRecordFromDate();
        String actualToDate     = leavePage.getFirstRecordToDate();
        String actualDays       = leavePage.getFirstRecordPeriod();
        String actualReason     = leavePage.getFirstRecordReason();
        String actualAppliedOn  = leavePage.getFirstRecordAppliedOn();

        System.out.println("Record – Type:" + actualLeaveType
            + " From:" + actualFromDate + " To:" + actualToDate
            + " Days:" + actualDays + " Reason:" + actualReason);

        // Write record data to Excel
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{actualLeaveType, actualFromDate, actualToDate,
            actualDays, actualReason, actualAppliedOn});
        excel.writeSheet("Leave_Records",
            new String[]{"LeaveType", "FromDate", "ToDate", "Days", "Reason", "AppliedOn"}, rows);
        excel.save();

        // Validate record is not empty
        SoftAssert sa = new SoftAssert();
        sa.assertFalse(actualLeaveType.isEmpty(), "Leave type empty in record");
        sa.assertFalse(actualFromDate.isEmpty(),  "From date empty in record");
        sa.assertFalse(actualToDate.isEmpty(),    "To date empty in record");

        // If submitted values are available, compare them
        if (!submittedFromDate.isEmpty()) {
            Assert.assertEquals(actualFromDate, submittedFromDate,
                "From Date mismatch in Leave Record | Expected:" + submittedFromDate
                + " Actual:" + actualFromDate);
        }
        if (!submittedToDate.isEmpty()) {
            Assert.assertEquals(actualToDate, submittedToDate,
                "To Date mismatch in Leave Record | Expected:" + submittedToDate
                + " Actual:" + actualToDate);
        }
        if (!submittedReason.isEmpty() && !actualReason.isEmpty()) {
            Assert.assertEquals(actualReason, submittedReason,
                "Reason mismatch in Leave Record | Expected:" + submittedReason
                + " Actual:" + actualReason);
        }

        sa.assertAll();
        logResult("testLeaveRecordVerification", true,
            "Leave record verified in Status tab", "type=" + actualLeaveType);
    }

    // TC-19
    @Test(priority = 19, description = "Verify leave application status after submission",
          dependsOnMethods = "testApplyLeaveWithAvailableBalance")
    public void testLeaveStatus() {
        leavePage.goToLeave();
        leavePage.clickStatusTab();
        WaitUtils.sleep(2000);

        List<WebElement> leaveTypes = leavePage.getAllRecordLeaveTypeElements();
        System.out.println("Leave records for status check: " + leaveTypes.size());

        if (leaveTypes.isEmpty()) {
            ExtentReportListener.logStep("No leave records visible – SKIP status check");
            logResult("testLeaveStatus", true, "No records visible (SKIP)", "");
            return;
        }

        // Status icon is present for each record
        List<WebElement> statusIcons = driver.findElements(
            By.id("com.orange.payroll:id/imgvwLeaveStatus"));
        System.out.println("Status icons found: " + statusIcons.size());

        boolean statusPresent = !statusIcons.isEmpty();
        Assert.assertTrue(statusPresent, "No status icons found in Leave records");

        // Capture all visible statuses
        List<String[]> rows = new ArrayList<>();
        for (int i = 0; i < leaveTypes.size(); i++) {
            String type = leaveTypes.get(i).getText().trim();
            rows.add(new String[]{String.valueOf(i + 1), type, "status-icon-present"});
            System.out.println("Record " + (i + 1) + ": type=" + type);
        }
        excel.writeSheet("Leave_Status_List", new String[]{"#", "LeaveType", "Status"}, rows);
        excel.save();

        ExtentReportListener.logPass("Leave status icons present for " + statusIcons.size() + " records");
        logResult("testLeaveStatus", true,
            "Leave status verified", "records=" + leaveTypes.size());
    }

    // TC-20
    @Test(priority = 20, description = "Navigation validation – Leave tabs, back, dashboard")
    public void testLeaveNavigation() {
        // Navigate to Leave
        leavePage.goToLeave();
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Leave page not loaded");

        // Balance tab
        leavePage.clickBalanceTab(); WaitUtils.sleep(1500);
        Assert.assertTrue(leavePage.isBalanceHeaderVisible(), "Balance tab did not load");
        ExtentReportListener.logPass("Balance tab navigation: OK");

        // Status tab
        leavePage.clickStatusTab(); WaitUtils.sleep(1500);
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Status tab navigation failed");
        ExtentReportListener.logPass("Status tab navigation: OK");

        // Add form and back
        leavePage.clickAdd(); WaitUtils.sleep(2000);
        Assert.assertTrue(leavePage.isLeaveFormDisplayed(), "Add form did not open");
        leavePage.clickBack(); WaitUtils.sleep(1500);
        leavePage.dismissAlertIfPresent(); WaitUtils.sleep(1000);
        Assert.assertTrue(leavePage.isLeavePageDisplayed(), "Back from Add form failed");
        ExtentReportListener.logPass("Add form → Back navigation: OK");

        // Android back from Leave page → should go to Dashboard or previous screen
        driver.navigate().back();
        WaitUtils.sleep(1500);
        boolean backNavigated = !driver.findElements(
            By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']")).isEmpty()
            || !driver.findElements(By.id("com.orange.payroll:id/refreshImgView")).isEmpty()
            || !driver.findElements(By.xpath("//android.widget.TextView[@text='Leaves']")).isEmpty();
        System.out.println("Back navigation from Leave page: " + backNavigated);
        Assert.assertTrue(backNavigated, "Back navigation from Leave page failed");
        ExtentReportListener.logPass("Android back from Leave page: OK");

        // Navigate to Dashboard
        menuDrawer.goToDashboard(); WaitUtils.sleep(2000);
        boolean dashboardLoaded = !driver.findElements(
            By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']")).isEmpty();
        Assert.assertTrue(dashboardLoaded, "Dashboard did not load after navigation");
        ExtentReportListener.logPass("Leave → Dashboard navigation: OK");

        logResult("testLeaveNavigation", true, "All navigation paths verified", "5 paths");
    }
}
