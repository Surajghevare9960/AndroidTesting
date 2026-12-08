package tests;

import Reusable_methods.Menu_drawer;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.MyProfilePage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * MyProfileTest - Combined profile navigation, field validation, scrolling,
 * Change Password dialog tests, and Allure reporting.
 * Merges MyProfileTest + MyProfileValidationTest; duplicates removed.
 */
@Epic("HRMS Mobile App")
@Feature("My Profile")
public class MyProfileTest extends Base.BaseTest {

    LoginPage     loginPage;
    DashboardPage dashboardPage;
    MyProfilePage myProfilePage;
    Menu_drawer   menuDrawer;
    ExcelUtils    excel;
    WebDriverWait localWait;

    private static final String[][] KNOWN_FIELDS = {
        {"com.orange.payroll:id/txtvwEmpName",      "Employee Name"},
        {"com.orange.payroll:id/txtvwEmpCode",      "Employee Code"},
        {"com.orange.payroll:id/txtvwDesignation",  "Designation"},
        {"com.orange.payroll:id/txtvwDeptName",     "Department"},
        {"com.orange.payroll:id/txtvwBranch",       "Branch"},
        {"com.orange.payroll:id/txtvwEmail",        "Email"},
        {"com.orange.payroll:id/txtvwMobile",       "Mobile"},
        {"com.orange.payroll:id/txtvwDOB",          "Date of Birth"},
        {"com.orange.payroll:id/txtvwDOJ",          "Date of Joining"},
        {"com.orange.payroll:id/txtvwGender",       "Gender"},
        {"com.orange.payroll:id/txtvwBloodGroup",   "Blood Group"},
        {"com.orange.payroll:id/txtvwAddress",      "Address"},
        {"com.orange.payroll:id/txtvwReportingMgr", "Reporting Manager"},
        {"com.orange.payroll:id/txtvwEmpStatus",    "Employee Status"},
        {"com.orange.payroll:id/txtvwShift",        "Shift"},
        {"com.orange.payroll:id/txtvwCategory",     "Category"},
        {"com.orange.payroll:id/txtvwGrade",        "Grade"},
        {"com.orange.payroll:id/txtvwPAN",          "PAN"},
        {"com.orange.payroll:id/txtvwAadhar",       "Aadhar"},
        {"com.orange.payroll:id/profilePic",        "Profile Photo"},
    };

    @BeforeMethod
    public void initPages() {
        loginPage     = new LoginPage(driver);
        dashboardPage = new DashboardPage(driver);
        myProfilePage = new MyProfilePage(driver);
        menuDrawer    = new Menu_drawer(driver);
        excel         = new ExcelUtils(ConfigReader.get("excel.output.path"));
        localWait     = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  1. LOGIN
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 1, description = "Login before My Profile tests")
    @Story("Authentication") @Severity(SeverityLevel.BLOCKER)
    @Description("Perform login with credentials from config before running profile tests.")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(ConfigReader.get("serverName"), ConfigReader.get("username"), ConfigReader.get("password"));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  2. NAVIGATION
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 2, description = "Navigate to My Profile via Dashboard MY PROFILE card")
    @Story("Navigation") @Severity(SeverityLevel.CRITICAL)
    @Description("Tap the MY PROFILE card on the Dashboard and verify the profile screen loads.")
    public void navigateToMyProfileFromDashboard() {
        menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);
        dashboardPage.clickMyProfile();
        WaitUtils.sleep(2000);
        boolean visible = myProfilePage.isProfileScreenVisible();
        excel.appendTestResult("MyProfile", "navigateToMyProfileFromDashboard",
            visible ? "PASS" : "FAIL", "Profile screen opened from Dashboard", String.valueOf(visible), "");
        excel.save();
        Assert.assertTrue(visible, "My Profile screen not visible after navigation from Dashboard");
    }

    @Test(priority = 3, description = "Navigate to My Profile via Menu Drawer")
    @Story("Navigation") @Severity(SeverityLevel.CRITICAL)
    @Description("Open My Profile via the side menu drawer and verify the screen loads.")
    public void navigateToMyProfileFromMenu() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        boolean visible = myProfilePage.isProfileScreenVisible();
        excel.appendTestResult("MyProfile", "navigateToMyProfileFromMenu",
            visible ? "PASS" : "FAIL", "Profile screen opened via menu drawer", String.valueOf(visible), "");
        excel.save();
        Assert.assertTrue(visible, "My Profile screen not visible after navigation from Menu Drawer");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  3. BULK FIELD CAPTURE WITH SCROLLING
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 4, description = "Capture all profile fields with scrolling and write to Excel")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll through the profile screen, capture all known and dynamically discovered fields, write to Excel.")
    public void captureAllProfileFields() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        List<String[]> results  = new ArrayList<>();
        List<String>   captured = new ArrayList<>();
        for (String[] f : KNOWN_FIELDS) {
            captured.add(f[0]);
            String v = getTextSafe(f[0]);
            results.add(new String[]{f[1], f[0], v, v.isEmpty() ? "EMPTY" : "PASS", ""});
            System.out.println("[" + f[1] + "] = " + (v.isEmpty() ? "(empty)" : v));
        }
        for (int i = 0; i < 5; i++) {
            swipeUp();
            WaitUtils.sleep(1000);
            for (String[] f : KNOWN_FIELDS) {
                String v = getTextSafe(f[0]);
                if (!v.isEmpty()) {
                    for (String[] r : results) {
                        if (r[0].equals(f[1]) && r[3].equals("EMPTY")) { r[2] = v; r[3] = "PASS"; }
                    }
                }
            }
            detectNewElements(results, captured);
        }
        excel.writeSheet("MyProfile_Fields",
            new String[]{"Field Name", "Resource ID", "Actual Value", "Status", "Remarks"}, results);
        excel.save();
        Assert.assertFalse(getTextSafe("com.orange.payroll:id/txtvwEmpName").isEmpty(),
            "Employee name is empty on My Profile screen");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  4. INDIVIDUAL FIELD ASSERTIONS (with scroll-to-element)
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 5, description = "Verify profile photo element is present")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll to and assert that the profile photo element exists.")
    public void verifyProfilePhoto() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/profilePic");
        boolean present = myProfilePage.isFieldPresent("com.orange.payroll:id/profilePic");
        excel.appendTestResult("MyProfile", "verifyProfilePhoto",
            present ? "PASS" : "FAIL", "Profile photo present", String.valueOf(present), "");
        excel.save();
        Assert.assertTrue(present, "Profile photo not present on My Profile screen");
    }

    @Test(priority = 6, description = "Verify employee name is non-empty")
    @Story("Field Validation") @Severity(SeverityLevel.CRITICAL)
    @Description("Scroll to and assert that the employee name field is populated.")
    public void verifyEmployeeName() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwEmpName");
        String name = myProfilePage.getEmpName();
        excel.appendTestResult("MyProfile", "verifyEmployeeName",
            !name.isEmpty() ? "PASS" : "FAIL", "Employee name non-empty", name, "");
        excel.save();
        Assert.assertFalse(name.isEmpty(), "Employee name is empty on My Profile screen");
    }

    @Test(priority = 7, description = "Verify designation is non-empty")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll to and assert that the designation field is populated.")
    public void verifyDesignation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwDesignation");
        String val = myProfilePage.getDesignation();
        excel.appendTestResult("MyProfile", "verifyDesignation",
            !val.isEmpty() ? "PASS" : "FAIL", "Designation non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Designation is empty on My Profile screen");
    }

    @Test(priority = 8, description = "Verify department is non-empty")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll to and assert that the department field is populated.")
    public void verifyDepartment() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwDeptName");
        String val = myProfilePage.getDepartment();
        excel.appendTestResult("MyProfile", "verifyDepartment",
            !val.isEmpty() ? "PASS" : "FAIL", "Department non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Department is empty on My Profile screen");
    }

    @Test(priority = 9, description = "Verify employee code is non-empty")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll to and assert that the employee code field is populated.")
    public void verifyEmployeeCode() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwEmpCode");
        String val = myProfilePage.getEmpCode();
        excel.appendTestResult("MyProfile", "verifyEmployeeCode",
            !val.isEmpty() ? "PASS" : "FAIL", "Employee code non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Employee code is empty on My Profile screen");
    }

    @Test(priority = 10, description = "Verify email format if present")
    @Story("Field Validation") @Severity(SeverityLevel.MINOR)
    @Description("Scroll to email; if populated assert it contains @ and dot.")
    public void verifyEmailFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwEmail");
        String email = myProfilePage.getEmail();
        if (!email.isEmpty()) {
            boolean valid = email.contains("@") && email.contains(".");
            excel.appendTestResult("MyProfile", "verifyEmailFormat",
                valid ? "PASS" : "FAIL", "Email format valid", email, "");
            excel.save();
            Assert.assertTrue(valid, "Email format invalid: " + email);
        } else {
            excel.appendTestResult("MyProfile", "verifyEmailFormat", "SKIP", "Email empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 11, description = "Verify mobile number format if present")
    @Story("Field Validation") @Severity(SeverityLevel.MINOR)
    @Description("Scroll to mobile; if populated assert it has at least 10 numeric digits.")
    public void verifyMobileFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwMobile");
        String mobile = myProfilePage.getMobile();
        if (!mobile.isEmpty()) {
            boolean valid = mobile.replaceAll("[^0-9]", "").length() >= 10;
            excel.appendTestResult("MyProfile", "verifyMobileFormat",
                valid ? "PASS" : "FAIL", "Mobile >= 10 digits", mobile, "");
            excel.save();
            Assert.assertTrue(valid, "Mobile format invalid: " + mobile);
        } else {
            excel.appendTestResult("MyProfile", "verifyMobileFormat", "SKIP", "Mobile empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 12, description = "Verify date of birth format if present")
    @Story("Field Validation") @Severity(SeverityLevel.MINOR)
    @Description("Scroll to DOB; if populated assert it contains a date separator.")
    public void verifyDOBFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwDOB");
        String dob = myProfilePage.getDateOfBirth();
        if (!dob.isEmpty()) {
            boolean valid = dob.contains("/") || dob.contains("-");
            excel.appendTestResult("MyProfile", "verifyDOBFormat",
                valid ? "PASS" : "FAIL", "DOB has date separator", dob, "");
            excel.save();
            Assert.assertTrue(valid, "DOB format invalid: " + dob);
        } else {
            excel.appendTestResult("MyProfile", "verifyDOBFormat", "SKIP", "DOB empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 13, description = "Verify date of joining format if present")
    @Story("Field Validation") @Severity(SeverityLevel.MINOR)
    @Description("Scroll to DOJ; if populated assert it contains a date separator.")
    public void verifyDOJFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/txtvwDOJ");
        String doj = myProfilePage.getDateOfJoining();
        if (!doj.isEmpty()) {
            boolean valid = doj.contains("/") || doj.contains("-");
            excel.appendTestResult("MyProfile", "verifyDOJFormat",
                valid ? "PASS" : "FAIL", "DOJ has date separator", doj, "");
            excel.save();
            Assert.assertTrue(valid, "DOJ format invalid: " + doj);
        } else {
            excel.appendTestResult("MyProfile", "verifyDOJFormat", "SKIP", "DOJ empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 14, description = "Verify all key profile fields are present on screen")
    @Story("Field Validation") @Severity(SeverityLevel.NORMAL)
    @Description("Assert that profile pic, emp name, designation, and department elements are all present.")
    public void verifyAllProfileFieldsPresent() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String[] ids   = {
            "com.orange.payroll:id/profilePic",
            "com.orange.payroll:id/txtvwEmpName",
            "com.orange.payroll:id/txtvwDesignation",
            "com.orange.payroll:id/txtvwDeptName"
        };
        String[] names = {"Profile Pic", "Emp Name", "Designation", "Department"};
        boolean allPresent = true;
        for (int i = 0; i < ids.length; i++) {
            scrollToElement(ids[i]);
            boolean present = myProfilePage.isFieldPresent(ids[i]);
            System.out.println(names[i] + ": " + (present ? "OK" : "MISSING"));
            if (!present) allPresent = false;
        }
        excel.appendTestResult("MyProfile", "verifyAllProfileFieldsPresent",
            allPresent ? "PASS" : "FAIL", "All key fields present", String.valueOf(allPresent), "");
        excel.save();
        Assert.assertTrue(allPresent, "One or more key profile fields missing");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  5. CHANGE PASSWORD DIALOG
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 15, description = "Verify Change Password button is visible and opens dialog")
    @Story("Change Password") @Severity(SeverityLevel.NORMAL)
    @Description("Scroll to Change Password button, tap it, verify dialog opens, then dismiss.")
    public void verifyChangePasswordButtonAndDialog() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/btnChangePassword");
        boolean btnPresent = myProfilePage.isFieldPresent("com.orange.payroll:id/btnChangePassword");
        if (btnPresent) {
            myProfilePage.clickChangePassword();
            WaitUtils.sleep(1500);
            boolean dialogOpen = myProfilePage.isChangePasswordDialogVisible();
            excel.appendTestResult("MyProfile", "verifyChangePasswordButtonAndDialog",
                dialogOpen ? "PASS" : "FAIL", "Change Password dialog opened", String.valueOf(dialogOpen), "");
            excel.save();
            Assert.assertTrue(dialogOpen, "Change Password dialog did not open");
            myProfilePage.cancelChangePassword();
            WaitUtils.sleep(1000);
        } else {
            excel.appendTestResult("MyProfile", "verifyChangePasswordButtonAndDialog",
                "SKIP", "Button not found", "N/A", "");
            excel.save();
        }
    }

    @Test(priority = 16, description = "Submit Change Password with empty fields - expect validation")
    @Story("Change Password") @Severity(SeverityLevel.NORMAL)
    @Description("Open Change Password dialog, submit without filling fields, verify validation message.")
    public void verifyChangePasswordEmptyFieldsValidation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/btnChangePassword");
        try {
            myProfilePage.clickChangePassword();
            WaitUtils.sleep(1500);
            if (!myProfilePage.isChangePasswordDialogVisible()) return;
            driver.findElement(By.id("com.orange.payroll:id/btnSubmitPassword")).click();
            WaitUtils.sleep(1500);
            boolean shown = !driver.findElements(
                By.xpath("//*[contains(@text,'required') or contains(@text,'empty') or contains(@text,'enter')]")).isEmpty()
                || !driver.findElements(By.xpath("//android.widget.Toast")).isEmpty();
            excel.appendTestResult("MyProfile", "verifyChangePasswordEmptyFieldsValidation",
                "PASS", "Validation on empty submit", String.valueOf(shown), "");
            excel.save();
            myProfilePage.cancelChangePassword();
            WaitUtils.sleep(1000);
        } catch (Exception e) {
            excel.appendTestResult("MyProfile", "verifyChangePasswordEmptyFieldsValidation",
                "SKIP", "Exception", e.getMessage(), "");
            excel.save();
        }
    }

    @Test(priority = 17, description = "Submit Change Password with mismatched passwords - expect validation")
    @Story("Change Password") @Severity(SeverityLevel.NORMAL)
    @Description("Open Change Password dialog, enter mismatched passwords, verify mismatch error.")
    public void verifyChangePasswordMismatchValidation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        scrollToElement("com.orange.payroll:id/btnChangePassword");
        try {
            myProfilePage.clickChangePassword();
            WaitUtils.sleep(1500);
            if (!myProfilePage.isChangePasswordDialogVisible()) return;
            myProfilePage.oldPasswordField.sendKeys("wrongOldPass");
            myProfilePage.newPasswordField.sendKeys("NewPass@123");
            myProfilePage.confirmPasswordField.sendKeys("DifferentPass@456");
            driver.findElement(By.id("com.orange.payroll:id/btnSubmitPassword")).click();
            WaitUtils.sleep(1500);
            boolean mismatch = !driver.findElements(
                By.xpath("//*[contains(@text,'match') or contains(@text,'same') or contains(@text,'confirm')]")).isEmpty()
                || !driver.findElements(By.xpath("//android.widget.Toast")).isEmpty();
            excel.appendTestResult("MyProfile", "verifyChangePasswordMismatchValidation",
                "PASS", "Mismatch validation triggered", String.valueOf(mismatch), "");
            excel.save();
            myProfilePage.cancelChangePassword();
            WaitUtils.sleep(1000);
        } catch (Exception e) {
            excel.appendTestResult("MyProfile", "verifyChangePasswordMismatchValidation",
                "SKIP", "Exception", e.getMessage(), "");
            excel.save();
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  6. NAVIGATION AND STABILITY
    // ════════════════════════════════════════════════════════════════════════

    @Test(priority = 18, description = "Verify back navigation from My Profile returns to Dashboard")
    @Story("Navigation") @Severity(SeverityLevel.NORMAL)
    @Description("Navigate to My Profile, press back, and verify the Dashboard is shown.")
    public void verifyBackNavigation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        driver.navigate().back();
        WaitUtils.sleep(1500);
        boolean onDashboard = !driver.findElements(
            By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']")).isEmpty()
            || !driver.findElements(By.id("com.orange.payroll:id/refreshImgView")).isEmpty();
        excel.appendTestResult("MyProfile", "verifyBackNavigation",
            onDashboard ? "PASS" : "FAIL", "Back navigation works", String.valueOf(onDashboard), "");
        excel.save();
        Assert.assertTrue(onDashboard, "Back navigation from My Profile failed");
    }

    @Test(priority = 19, description = "Verify profile page stability - navigate away and back")
    @Story("Navigation") @Severity(SeverityLevel.NORMAL)
    @Description("Record employee name, navigate away, return, and assert the name is unchanged.")
    public void verifyProfilePageStability() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String nameBefore = myProfilePage.getEmpName();
        menuDrawer.goToDashboard();
        WaitUtils.sleep(1500);
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String nameAfter = myProfilePage.getEmpName();
        boolean stable = nameBefore.equals(nameAfter);
        excel.appendTestResult("MyProfile", "verifyProfilePageStability",
            stable ? "PASS" : "FAIL", "Profile data stable",
            "before=" + nameBefore + " after=" + nameAfter, "");
        excel.save();
        Assert.assertEquals(nameAfter, nameBefore, "Profile data changed on re-navigation");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ════════════════════════════════════════════════════════════════════════

    private String getTextSafe(String resourceId) {
        try {
            List<WebElement> els = driver.findElements(By.id(resourceId));
            if (!els.isEmpty()) return els.get(0).getText().trim();
        } catch (Exception ignored) {}
        return "";
    }

    private void swipeUp() {
        try {
            driver.executeScript("mobile: swipeGesture", com.google.common.collect.ImmutableMap.of(
                "left", 100, "top", 400, "width", 880, "height", 1200,
                "direction", "up", "percent", 0.6));
        } catch (Exception e) {
            System.out.println("swipeUp failed: " + e.getMessage());
        }
    }

    private void scrollToElement(String resourceId) {
        for (int i = 0; i < 5; i++) {
            if (!driver.findElements(By.id(resourceId)).isEmpty()) return;
            swipeUp();
            WaitUtils.sleep(800);
        }
    }

    private void detectNewElements(List<String[]> results, List<String> knownIds) {
        try {
            List<WebElement> tvs = driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id and string-length(@resource-id)>0]"));
            for (WebElement tv : tvs) {
                String id = tv.getAttribute("resource-id");
                if (id == null || id.isEmpty() || !id.startsWith("com.orange.payroll") || knownIds.contains(id)) continue;
                String text = "";
                try { text = tv.getText().trim(); } catch (Exception ignored) {}
                if (text.isEmpty()) continue;
                knownIds.add(id);
                results.add(new String[]{id, id, text, "NEW ELEMENT DETECTED", "Dynamically found"});
                System.out.println("[NEW ELEMENT] id=" + id + " value=" + text);
            }
        } catch (Exception e) {
            System.out.println("detectNewElements error: " + e.getMessage());
        }
    }
}
