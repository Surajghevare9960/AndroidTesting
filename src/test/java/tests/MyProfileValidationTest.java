package tests;

import Reusable_methods.Menu_drawer;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * MyProfileValidationTest – comprehensive profile page validation.
 * Dynamically captures all visible profile fields, scrolls the full page,
 * detects new elements, and writes results to Excel.
 */
public class MyProfileValidationTest extends Base.BaseTest {

    LoginPage   loginPage;
    Menu_drawer menuDrawer;
    ExcelUtils  excel;
    WebDriverWait localWait;

    // Known profile field resource-ids (from live DOM inspection)
    private static final String[][] KNOWN_FIELDS = {
        {"com.orange.payroll:id/txtvwEmpName",        "Employee Name"},
        {"com.orange.payroll:id/txtvwEmpCode",        "Employee Code"},
        {"com.orange.payroll:id/txtvwDesignation",    "Designation"},
        {"com.orange.payroll:id/txtvwDeptName",       "Department"},
        {"com.orange.payroll:id/txtvwBranch",         "Branch"},
        {"com.orange.payroll:id/txtvwEmail",          "Email"},
        {"com.orange.payroll:id/txtvwMobile",         "Mobile"},
        {"com.orange.payroll:id/txtvwDOB",            "Date of Birth"},
        {"com.orange.payroll:id/txtvwDOJ",            "Date of Joining"},
        {"com.orange.payroll:id/txtvwGender",         "Gender"},
        {"com.orange.payroll:id/txtvwBloodGroup",     "Blood Group"},
        {"com.orange.payroll:id/txtvwAddress",        "Address"},
        {"com.orange.payroll:id/txtvwReportingMgr",   "Reporting Manager"},
        {"com.orange.payroll:id/txtvwEmpStatus",      "Employee Status"},
        {"com.orange.payroll:id/txtvwShift",          "Shift"},
        {"com.orange.payroll:id/txtvwCategory",       "Category"},
        {"com.orange.payroll:id/txtvwGrade",          "Grade"},
        {"com.orange.payroll:id/txtvwPAN",            "PAN"},
        {"com.orange.payroll:id/txtvwAadhar",         "Aadhar"},
        {"com.orange.payroll:id/profilePic",          "Profile Photo"},
    };

    @BeforeMethod
    public void initPages() {
        loginPage  = new LoginPage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel      = new ExcelUtils(ConfigReader.get("excel.output.path"));
        localWait  = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test(priority = 1, description = "Login before profile validation tests")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(
            ConfigReader.get("serverName"),
            ConfigReader.get("username"),
            ConfigReader.get("password")
        );
    }

    @Test(priority = 2, description = "Navigate to My Profile from Dashboard and verify screen loads")
    public void navigateToMyProfile() {
        menuDrawer.goToDashboard();
        WaitUtils.sleep(2000);

        // Click MY PROFILE button (btnHome_Profile LinearLayout)
        localWait.until(ExpectedConditions.elementToBeClickable(
            By.id("com.orange.payroll:id/btnHome_Profile"))).click();
        WaitUtils.sleep(2000);

        // Verify profile screen loaded – look for any profile element
        boolean profileLoaded = !driver.findElements(
            By.id("com.orange.payroll:id/txtvwEmpName")).isEmpty()
            || !driver.findElements(
            By.xpath("//android.widget.TextView[@text='My Profile']")).isEmpty()
            || !driver.findElements(
            By.id("com.orange.payroll:id/profilePic")).isEmpty();

        System.out.println("Profile screen loaded: " + profileLoaded);
        excel.appendTestResult("MyProfile", "navigateToMyProfile",
            profileLoaded ? "PASS" : "FAIL", "Profile screen loaded", String.valueOf(profileLoaded), "");
        excel.save();
        Assert.assertTrue(profileLoaded, "My Profile screen did not load after clicking MY PROFILE on Dashboard");
    }

    @Test(priority = 3, description = "Capture all profile fields with scrolling and write to Excel")
    public void captureAllProfileFields() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);

        List<String[]> results = new ArrayList<>();
        List<String> capturedIds = new ArrayList<>();

        // ── Pass 1: capture visible known fields ────────────────────────────
        for (String[] field : KNOWN_FIELDS) {
            String id    = field[0];
            String label = field[1];
            capturedIds.add(id);
            String value = getTextSafe(id);
            String status = value.isEmpty() ? "EMPTY" : "PASS";
            results.add(new String[]{label, id, value, status, ""});
            System.out.println("[" + label + "] = " + (value.isEmpty() ? "(empty)" : value));
        }

        // ── Scroll down and capture more ────────────────────────────────────
        for (int scroll = 0; scroll < 4; scroll++) {
            swipeUp();
            WaitUtils.sleep(1000);
            // Re-check known fields that were empty
            for (String[] field : KNOWN_FIELDS) {
                String id    = field[0];
                String label = field[1];
                String value = getTextSafe(id);
                if (!value.isEmpty()) {
                    // Update existing row if it was EMPTY
                    for (String[] row : results) {
                        if (row[0].equals(label) && row[3].equals("EMPTY")) {
                            row[2] = value;
                            row[3] = "PASS";
                            System.out.println("[UPDATED after scroll] [" + label + "] = " + value);
                        }
                    }
                }
            }
            // Detect new/unknown TextViews on screen
            detectNewElements(results, capturedIds);
        }

        // ── Write to Excel ───────────────────────────────────────────────────
        excel.writeSheet("MyProfile_Fields",
            new String[]{"Field Name", "Resource ID", "Actual Value", "Status", "Remarks"},
            results);
        excel.save();

        // ── Assert at least employee name is non-empty ───────────────────────
        String empName = getTextSafe("com.orange.payroll:id/txtvwEmpName");
        System.out.println("Employee Name: " + empName);
        Assert.assertFalse(empName.isEmpty(), "Employee name is empty on My Profile screen");
    }

    @Test(priority = 4, description = "Verify profile photo element is present")
    public void verifyProfilePhoto() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        boolean picPresent = !driver.findElements(
            By.id("com.orange.payroll:id/profilePic")).isEmpty();
        System.out.println("Profile photo present: " + picPresent);
        excel.appendTestResult("MyProfile", "verifyProfilePhoto",
            picPresent ? "PASS" : "FAIL", "Profile photo present", String.valueOf(picPresent), "");
        excel.save();
        Assert.assertTrue(picPresent, "Profile photo not present on My Profile screen");
    }

    @Test(priority = 5, description = "Verify employee name is non-empty")
    public void verifyEmployeeName() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String name = getTextSafe("com.orange.payroll:id/txtvwEmpName");
        System.out.println("Employee Name: " + name);
        excel.appendTestResult("MyProfile", "verifyEmployeeName",
            !name.isEmpty() ? "PASS" : "FAIL", "Employee name non-empty", name, "");
        excel.save();
        Assert.assertFalse(name.isEmpty(), "Employee name is empty");
    }

    @Test(priority = 6, description = "Verify designation is non-empty")
    public void verifyDesignation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String val = getTextSafe("com.orange.payroll:id/txtvwDesignation");
        System.out.println("Designation: " + val);
        excel.appendTestResult("MyProfile", "verifyDesignation",
            !val.isEmpty() ? "PASS" : "FAIL", "Designation non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Designation is empty");
    }

    @Test(priority = 7, description = "Verify department is non-empty")
    public void verifyDepartment() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String val = getTextSafe("com.orange.payroll:id/txtvwDeptName");
        System.out.println("Department: " + val);
        excel.appendTestResult("MyProfile", "verifyDepartment",
            !val.isEmpty() ? "PASS" : "FAIL", "Department non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Department is empty");
    }

    @Test(priority = 8, description = "Verify employee code is non-empty")
    public void verifyEmployeeCode() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String val = getTextSafe("com.orange.payroll:id/txtvwEmpCode");
        System.out.println("Employee Code: " + val);
        excel.appendTestResult("MyProfile", "verifyEmployeeCode",
            !val.isEmpty() ? "PASS" : "FAIL", "Employee code non-empty", val, "");
        excel.save();
        Assert.assertFalse(val.isEmpty(), "Employee code is empty");
    }

    @Test(priority = 9, description = "Verify email format if present")
    public void verifyEmailFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String email = getTextSafe("com.orange.payroll:id/txtvwEmail");
        System.out.println("Email: " + email);
        if (!email.isEmpty()) {
            boolean validFormat = email.contains("@") && email.contains(".");
            excel.appendTestResult("MyProfile", "verifyEmailFormat",
                validFormat ? "PASS" : "FAIL", "Email contains @ and .", email, "");
            excel.save();
            Assert.assertTrue(validFormat, "Email format invalid: " + email);
        } else {
            System.out.println("Email field empty – skipping format check");
            excel.appendTestResult("MyProfile", "verifyEmailFormat",
                "SKIP", "Email field empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 10, description = "Verify mobile number format if present")
    public void verifyMobileFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String mobile = getTextSafe("com.orange.payroll:id/txtvwMobile");
        System.out.println("Mobile: " + mobile);
        if (!mobile.isEmpty()) {
            // Mobile should be numeric and at least 10 digits
            String digits = mobile.replaceAll("[^0-9]", "");
            boolean validFormat = digits.length() >= 10;
            excel.appendTestResult("MyProfile", "verifyMobileFormat",
                validFormat ? "PASS" : "FAIL", "Mobile >= 10 digits", mobile, "");
            excel.save();
            Assert.assertTrue(validFormat, "Mobile number format invalid: " + mobile);
        } else {
            System.out.println("Mobile field empty – skipping format check");
            excel.appendTestResult("MyProfile", "verifyMobileFormat",
                "SKIP", "Mobile field empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 11, description = "Verify date of birth format if present (DD/MM/YYYY or similar)")
    public void verifyDOBFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String dob = getTextSafe("com.orange.payroll:id/txtvwDOB");
        System.out.println("DOB: " + dob);
        if (!dob.isEmpty()) {
            boolean hasDateSeparator = dob.contains("/") || dob.contains("-");
            excel.appendTestResult("MyProfile", "verifyDOBFormat",
                hasDateSeparator ? "PASS" : "FAIL", "DOB contains date separator", dob, "");
            excel.save();
        } else {
            excel.appendTestResult("MyProfile", "verifyDOBFormat", "SKIP", "DOB empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 12, description = "Verify date of joining format if present")
    public void verifyDOJFormat() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String doj = getTextSafe("com.orange.payroll:id/txtvwDOJ");
        System.out.println("DOJ: " + doj);
        if (!doj.isEmpty()) {
            boolean hasDateSeparator = doj.contains("/") || doj.contains("-");
            excel.appendTestResult("MyProfile", "verifyDOJFormat",
                hasDateSeparator ? "PASS" : "FAIL", "DOJ contains date separator", doj, "");
            excel.save();
        } else {
            excel.appendTestResult("MyProfile", "verifyDOJFormat", "SKIP", "DOJ empty", "", "");
            excel.save();
        }
    }

    @Test(priority = 13, description = "Verify Change Password button is present and opens dialog")
    public void verifyChangePasswordButton() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        boolean btnPresent = !driver.findElements(
            By.id("com.orange.payroll:id/btnChangePassword")).isEmpty();
        System.out.println("Change Password button present: " + btnPresent);
        if (btnPresent) {
            driver.findElement(By.id("com.orange.payroll:id/btnChangePassword")).click();
            WaitUtils.sleep(1500);
            boolean dialogOpen = !driver.findElements(
                By.id("com.orange.payroll:id/etOldPassword")).isEmpty()
                || !driver.findElements(
                By.xpath("//*[contains(@text,'Password') or contains(@text,'password')]")).isEmpty();
            System.out.println("Change Password dialog opened: " + dialogOpen);
            excel.appendTestResult("MyProfile", "verifyChangePasswordButton",
                dialogOpen ? "PASS" : "FAIL", "Change Password dialog opened", String.valueOf(dialogOpen), "");
            excel.save();
            // Dismiss
            driver.navigate().back();
            WaitUtils.sleep(500);
        } else {
            excel.appendTestResult("MyProfile", "verifyChangePasswordButton",
                "SKIP", "Button not found", "N/A", "");
            excel.save();
        }
    }

    @Test(priority = 14, description = "Verify back navigation from My Profile returns to Dashboard")
    public void verifyBackNavigation() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        driver.navigate().back();
        WaitUtils.sleep(1500);
        boolean onDashboard = !driver.findElements(
            By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']")).isEmpty()
            || !driver.findElements(By.id("com.orange.payroll:id/refreshImgView")).isEmpty();
        System.out.println("Back navigation to Dashboard: " + onDashboard);
        excel.appendTestResult("MyProfile", "verifyBackNavigation",
            onDashboard ? "PASS" : "FAIL", "Back navigation works", String.valueOf(onDashboard), "");
        excel.save();
        Assert.assertTrue(onDashboard, "Back navigation from My Profile failed");
    }

    @Test(priority = 15, description = "Verify profile page stability – navigate away and back")
    public void verifyProfilePageStability() {
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String nameBefore = getTextSafe("com.orange.payroll:id/txtvwEmpName");
        // Navigate away
        menuDrawer.goToDashboard();
        WaitUtils.sleep(1500);
        // Come back
        menuDrawer.goToMyProfile();
        WaitUtils.sleep(2000);
        String nameAfter = getTextSafe("com.orange.payroll:id/txtvwEmpName");
        System.out.println("Name before: " + nameBefore + " | after: " + nameAfter);
        boolean stable = nameBefore.equals(nameAfter);
        excel.appendTestResult("MyProfile", "verifyProfilePageStability",
            stable ? "PASS" : "FAIL", "Profile data stable on re-navigation",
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
            if (!els.isEmpty()) {
                return els.get(0).getText().trim();
            }
        } catch (Exception e) {
            // ignore
        }
        return "";
    }

    private void swipeUp() {
        try {
            driver.executeScript("mobile: swipeGesture", com.google.common.collect.ImmutableMap.of(
                "left", 100, "top", 400, "width", 880, "height", 1200,
                "direction", "up", "percent", 0.6
            ));
        } catch (Exception e) {
            System.out.println("Swipe failed: " + e.getMessage());
        }
    }

    private void detectNewElements(List<String[]> results, List<String> knownIds) {
        try {
            List<WebElement> allTextViews = driver.findElements(
                By.xpath("//android.widget.TextView[@resource-id and string-length(@resource-id)>0]"));
            for (WebElement tv : allTextViews) {
                String id = tv.getAttribute("resource-id");
                if (id == null || id.isEmpty() || !id.startsWith("com.orange.payroll")) continue;
                if (knownIds.contains(id)) continue;
                // New element detected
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