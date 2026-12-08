package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.lang.model.element.ModuleElement;
import java.time.Duration;

public class DashboardPage {

    AndroidDriver driver;
   //static//
   static WebDriverWait wait;


    public DashboardPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);

    }

    // ── Navigation ──────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Open navigation drawer']")
    public WebElement menu;

    @FindBy(xpath = "//android.widget.CheckedTextView[@text='Dashboard']")
    public WebElement dashboardMenu;

    // ── Header / Title ───────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.TextView[@text='Dashboard']")
    public WebElement dashboardTitle;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refresh;

    // ── MY PROFILE card ──────────────────────────────────────────────────────
    // The clickable container is the LinearLayout with resource-id btnHome_Profile
    @FindBy(id = "com.orange.payroll:id/btnHome_Profile")
    public  WebElement myProfile;

    @FindBy (xpath = "//android.widget.TextView[@text=\"Personal Information\"]")
    public  WebElement profilepage;

    @FindBy (xpath = "//android.widget.ImageButton[@content-desc=\"Navigate up\"]")
    public  WebElement NavigateBack;

    @FindBy(id = "com.orange.payroll:id/emp_profile_pic")
    public WebElement profilePic;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Employee ID card\"]")
    public WebElement Idcardpage;

    @FindBy(id = "com.orange.payroll:id/txtvwEmpName")
    public WebElement empNameOnDashboard;

    @FindBy(id = "com.orange.payroll:id/txtvwDesignation")
    public WebElement designationOnDashboard;

    // ── Attendance Summary Tiles ─────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/presentLayout")
    public WebElement presentLayout;

    @FindBy(id = "com.orange.payroll:id/leaveLayout")
    public WebElement leaveLayout;

    @FindBy(id = "com.orange.payroll:id/absentLayout")
    public WebElement absentLayout;

    @FindBy(id = "com.orange.payroll:id/onDutyLayout")
    public WebElement onDutyLayout;

    @FindBy(id = "com.orange.payroll:id/holidayLayout")
    public WebElement holidayLayout;

    @FindBy(id = "com.orange.payroll:id/weekOffLayout")
    public WebElement weekOffLayout;

    @FindBy(id = "com.orange.payroll:id/LateDeduLayout")
    public WebElement lateDeduLayout;

    @FindBy(id = "com.orange.payroll:id/EarlyDeduLayout")
    public WebElement earlyDeduLayout;

    @FindBy(id = "com.orange.payroll:id/myAttendanceLayout")
    public  WebElement Myattendancenavigation;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Attendance\"]")
    public  WebElement attendancepage;

    @FindBy(id="com.orange.payroll:id/ApplyLeave_Layout")
    public  WebElement Applyleavenavigation;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Leave Request\"]")
    public  WebElement Leaverequestpage;







    // ── Tile count TextViews ─────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id='com.orange.payroll:id/presentLayout']//android.widget.TextView[1]")
    public WebElement presentCount;

    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id='com.orange.payroll:id/leaveLayout']//android.widget.TextView[1]")
    public WebElement leaveCount;

    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id='com.orange.payroll:id/absentLayout']//android.widget.TextView[1]")
    public WebElement absentCount;

    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id='com.orange.payroll:id/holidayLayout']//android.widget.TextView[1]")
    public WebElement holidayCount;

    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id='com.orange.payroll:id/weekOffLayout']//android.widget.TextView[1]")
    public WebElement weekOffCount;




    // ── Approval Badge Tiles ─────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/leaveApprovalBadgeLayout")
    public WebElement leaveApprovalBadge;

    @FindBy (xpath = "//android.widget.TextView[@text=\"Leave Approvals\"]")
    public  WebElement leaveapprovalpage;

    @FindBy(id = "com.orange.payroll:id/regularizationApprovalBadgeLayout")
    public  WebElement regularizationApprovalBadge;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Regularization Approvals\"]")
    public  WebElement attendanceregulerizationpage;

    @FindBy(id = "com.orange.payroll:id/leaveCancelApprovalBadgeLayout")
    public  WebElement leaveCancelApprovalBadge;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Leave Cancellation Approvals\"]")
    public  WebElement leavecancelationapprovalpage;




    // ── Version info ─────────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/version_all")
    public WebElement versionInfo;

    // ── Clocking status on dashboard ─────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwCheckStatus")
    public WebElement clockStatusOnDashboard;


    // ── Navigation Links ─────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.TextView[@text=\"Show All\"]")
    public WebElement Showalllink;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Approvals\"]")
    public WebElement approvalspage;

    // ════════════════════════════════════════════════════════════════════════
    //  METHODS
    // ════════════════════════════════════════════════════════════════════════

    public void openDashboard() {
        wait.until(ExpectedConditions.elementToBeClickable(menu)).click();
        wait.until(ExpectedConditions.elementToBeClickable(dashboardMenu)).click();
    }

    public boolean isDashboardVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(dashboardTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isRefreshVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(refresh)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isMyProfileVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(myProfile)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTileVisible(String resourceId) {
        return !driver.findElements(By.id(resourceId)).isEmpty();
    }

    public String getTileCount(WebElement tileCountElement) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(tileCountElement)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public void clickRefresh() {
        wait.until(ExpectedConditions.elementToBeClickable(refresh)).click();
    }

    public void clickMyProfile() {
        wait.until(ExpectedConditions.elementToBeClickable(myProfile)).click();
    }

    public String getVersionInfo() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(versionInfo)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public String getClockStatusOnDashboard() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(clockStatusOnDashboard)).getText();
        } catch (Exception e) {
            return "";
        }
    }

    /** @deprecated kept for backward compatibility */
    // Actions for the dashboard Menu visibility
    public void openDashboard(AndroidDriver driver) {
        WebDriverWait w = new WebDriverWait(driver, Duration.ofSeconds(20));
        w.until(ExpectedConditions.visibilityOf(menu)).click();
        w.until(ExpectedConditions.visibilityOf(dashboardMenu)).click();
    }
    // Actions for the My Profile button clickable from the dashboard
    public void Myprofilepage() {
        wait.until(ExpectedConditions.elementToBeClickable(myProfile)).click();
        wait.until(ExpectedConditions.visibilityOf(profilepage)).click();
        wait.until(ExpectedConditions.elementToBeClickable(NavigateBack)).click();
    }
    // Actions for the My attendance button clickable from the dashboard
    public void Myattendancepage(){
        wait.until(ExpectedConditions.elementToBeClickable(Myattendancenavigation)).click();
        wait.until(ExpectedConditions.visibilityOf(attendancepage)).isDisplayed();
        wait.until(ExpectedConditions.visibilityOf(menu)).click();
        wait.until(ExpectedConditions.visibilityOf(dashboardMenu)).click();
    }
     // Actions for the Apply Leave
    public void Applyleavepage (){
        wait.until(ExpectedConditions.elementToBeClickable(Applyleavenavigation)).click();
        wait.until(ExpectedConditions.visibilityOf(Leaverequestpage)).isDisplayed();
        wait.until(ExpectedConditions.elementToBeClickable(NavigateBack)).click();
    }

    // Actions for the Leave Approval tile is working or not
    public void Leaveapprovaltile () {
        wait.until(ExpectedConditions.elementToBeClickable(leaveApprovalBadge)).click();
        wait.until(ExpectedConditions.visibilityOf(leaveapprovalpage)).isDisplayed();
        wait.until(ExpectedConditions.elementToBeClickable(NavigateBack)).click();

    }
    // Actions for the Regulerization approval tile is working or not
    public  void RegulerizationApprovaltile () {
        wait.until(ExpectedConditions.elementToBeClickable(regularizationApprovalBadge)).click();
        wait.until(ExpectedConditions.visibilityOf(attendanceregulerizationpage)).isDisplayed();
        wait.until(ExpectedConditions.elementToBeClickable(NavigateBack)).click();
    }
    // Actions for the Cancellation approval tile working or not
    public void CancellationApprovaltile () {
        wait.until(ExpectedConditions.elementToBeClickable(leaveCancelApprovalBadge)).click();
        wait.until(ExpectedConditions.visibilityOf(leavecancelationapprovalpage)).isDisplayed();
        wait.until(ExpectedConditions.elementToBeClickable(NavigateBack)).click();
    }
    // Actions for the show all approval link is clickable or not
    public void showallapprvalpage(){
        wait.until(ExpectedConditions.elementToBeClickable(Showalllink)).click();
        wait.until(ExpectedConditions.visibilityOf(approvalspage)).isDisplayed();
        wait.until(ExpectedConditions.visibilityOf(menu)).click();
        wait.until(ExpectedConditions.visibilityOf(dashboardMenu)).click();
    }

    public void profilephoto(){
        wait.until(ExpectedConditions.elementToBeClickable(profilePic)).click();
        wait.until(ExpectedConditions.visibilityOf(Idcardpage)).isDisplayed();
        driver.navigate().back();

    }



}