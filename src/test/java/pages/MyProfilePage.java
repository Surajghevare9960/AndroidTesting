package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * MyProfilePage – Page Object for the My Profile screen.
 * Locators are based on the com.orange.payroll app package.
 */
public class MyProfilePage {

    AndroidDriver driver;
    WebDriverWait wait;

    public MyProfilePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ── Profile Header ───────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/profilePic")
    public WebElement profilePic;

    @FindBy(id = "com.orange.payroll:id/txtvwEmpName")
    public WebElement empName;

    @FindBy(id = "com.orange.payroll:id/txtvwDesignation")
    public WebElement designation;

    @FindBy(id = "com.orange.payroll:id/txtvwDeptName")
    public WebElement department;

    @FindBy(id = "com.orange.payroll:id/txtvwEmpCode")
    public WebElement empCode;

    // ── Profile Detail Fields ────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwEmail")
    public WebElement email;

    @FindBy(id = "com.orange.payroll:id/txtvwMobile")
    public WebElement mobile;

    @FindBy(id = "com.orange.payroll:id/txtvwDOB")
    public WebElement dateOfBirth;

    @FindBy(id = "com.orange.payroll:id/txtvwDOJ")
    public WebElement dateOfJoining;

    @FindBy(id = "com.orange.payroll:id/txtvwGender")
    public WebElement gender;

    @FindBy(id = "com.orange.payroll:id/txtvwBloodGroup")
    public WebElement bloodGroup;

    @FindBy(id = "com.orange.payroll:id/txtvwAddress")
    public WebElement address;

    @FindBy(id = "com.orange.payroll:id/txtvwBranch")
    public WebElement branch;

    @FindBy(id = "com.orange.payroll:id/txtvwReportingMgr")
    public WebElement reportingManager;

    @FindBy(id = "com.orange.payroll:id/txtvwEmpStatus")
    public WebElement empStatus;

    @FindBy(id = "com.orange.payroll:id/txtvwShift")
    public WebElement shift;

    @FindBy(id = "com.orange.payroll:id/txtvwCategory")
    public WebElement category;

    @FindBy(id = "com.orange.payroll:id/txtvwGrade")
    public WebElement grade;

    @FindBy(id = "com.orange.payroll:id/txtvwPAN")
    public WebElement pan;

    @FindBy(id = "com.orange.payroll:id/txtvwAadhar")
    public WebElement aadhar;

    // ── Action Buttons ───────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/btnChangePassword")
    public WebElement changePasswordBtn;

    @FindBy(id = "com.orange.payroll:id/btnEditProfile")
    public WebElement editProfileBtn;

    // ── Change Password Dialog ───────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/etOldPassword")
    public WebElement oldPasswordField;

    @FindBy(id = "com.orange.payroll:id/etNewPassword")
    public WebElement newPasswordField;

    @FindBy(id = "com.orange.payroll:id/etConfirmPassword")
    public WebElement confirmPasswordField;

    @FindBy(id = "com.orange.payroll:id/btnSubmitPassword")
    public WebElement submitPasswordBtn;

    @FindBy(id = "com.orange.payroll:id/btnCancelPassword")
    public WebElement cancelPasswordBtn;

    // ── Toolbar / Back ───────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    public WebElement backBtn;

    @FindBy(xpath = "//android.widget.TextView[@text='My Profile']")
    public WebElement profileScreenTitle;

    // ════════════════════════════════════════════════════════════════════════
    //  METHODS
    // ════════════════════════════════════════════════════════════════════════

    public boolean isProfileScreenVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(profileScreenTitle)).isDisplayed();
        } catch (Exception e) {
            // Some builds show emp name instead of title
            try {
                return wait.until(ExpectedConditions.visibilityOf(empName)).isDisplayed();
            } catch (Exception ex) {
                return false;
            }
        }
    }

    public String getEmpName() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(empName)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getDesignation() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(designation)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getDepartment() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(department)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getEmpCode() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(empCode)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getEmail() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(email)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getMobile() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(mobile)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getDateOfBirth() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(dateOfBirth)).getText();
        } catch (Exception e) { return ""; }
    }

    public String getDateOfJoining() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(dateOfJoining)).getText();
        } catch (Exception e) { return ""; }
    }

    public boolean isFieldPresent(String resourceId) {
        return !driver.findElements(By.id(resourceId)).isEmpty();
    }

    public void clickChangePassword() {
        wait.until(ExpectedConditions.elementToBeClickable(changePasswordBtn)).click();
    }

    public void clickEditProfile() {
        wait.until(ExpectedConditions.elementToBeClickable(editProfileBtn)).click();
    }

    public void clickBack() {
        wait.until(ExpectedConditions.elementToBeClickable(backBtn)).click();
    }

    public boolean isChangePasswordDialogVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(oldPasswordField)).isDisplayed();
        } catch (Exception e) { return false; }
    }

    public void cancelChangePassword() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(cancelPasswordBtn)).click();
        } catch (Exception e) {
            // dismiss via back button if cancel not present
            driver.navigate().back();
        }
    }
}