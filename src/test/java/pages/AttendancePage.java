package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AttendancePage {

    AndroidDriver driver;
    WebDriverWait wait;

    // ── Navigation ───────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.CheckedTextView[@resource-id=\"com.orange.payroll:id/design_menu_item_text\" and @text=\"Attendance\"]")
    public WebElement Attendance;

    // ── Header Controls ──────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement Refreshbtn;

    // ── Tabs ─────────────────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/tabMyAttendance")
    public WebElement Myattendance;

    @FindBy(id = "com.orange.payroll:id/tabTeamAttendance")
    public WebElement Teamattendance;

    // ── Date Selector ────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.LinearLayout[@resource-id=\"com.orange.payroll:id/linearDate\"]/android.widget.LinearLayout[1]//android.widget.TextView")
    public WebElement Monthselection;

    @FindBy(xpath = "//android.widget.LinearLayout[@resource-id=\"com.orange.payroll:id/linearDate\"]/android.widget.LinearLayout[2]//android.widget.TextView")
    public WebElement Yearselection;

    @FindBy(xpath = "//android.widget.Button[@resource-id=\"com.orange.payroll:id/buttonChange\"]")
    public WebElement Applybtn;

    // ── Employee Info ────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwEmpName\"]")
    public WebElement empname;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwDeptName\"]")
    public WebElement deptname;

    // ── Summary ──────────────────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/totalMonthlyHours_tv\"]")
    public WebElement totalmonthlyhour;

    // ── Attendance Record Row ────────────────────────────────────────────────
    @FindBy(xpath = "//android.widget.ImageView[@resource-id=\"com.orange.payroll:id/imgvwDownArrow\"]")
    public WebElement Regularizebtn;

    @FindBy(xpath = "(//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwInTime\"])[1]")
    public WebElement intime;

    @FindBy(xpath = "(//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwOutTime\"])[1]")
    public WebElement outtime;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwDay\"]")
    public WebElement Attendday;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwDate\"]")
    public WebElement Attenddate;

    @FindBy(xpath = "(//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwPdays\"])[1]")
    public WebElement Presentday;

    @FindBy(xpath = "(//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txt1\"])[3]")
    public WebElement Presentstatus;

    @FindBy(xpath = "//android.widget.RelativeLayout[@resource-id=\"com.orange.payroll:id/mapTrack_history_rl\"]/android.widget.ImageView")
    public WebElement MapTrackhistory;

    // ── Working Hours ────────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwWorkingHours")
    public WebElement workingHours;

    // ── Status label (Present / Absent / Leave / Holiday / Week Off) ─────────
    @FindBy(xpath = "(//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwStatus\"])[1]")
    public WebElement attendanceStatus;

    // ── Month/Year display label ─────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwMonthYear")
    public WebElement monthYearLabel;

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc=\"Navigate up\"]")
    WebElement Navigateback;

    // ── Constructor ──────────────────────────────────────────────────────────
    public AttendancePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  METHODS
    // ════════════════════════════════════════════════════════════════════════

    public boolean isAttendanceTabVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(Myattendance)).isDisplayed();
        } catch (Exception e) { return false; }
    }

    public String getEmpName() {
        try { return wait.until(ExpectedConditions.visibilityOf(empname)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getDeptName() {
        try { return wait.until(ExpectedConditions.visibilityOf(deptname)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getInTime() {
        try { return wait.until(ExpectedConditions.visibilityOf(intime)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getOutTime() {
        try { return wait.until(ExpectedConditions.visibilityOf(outtime)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getAttendDay() {
        try { return wait.until(ExpectedConditions.visibilityOf(Attendday)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getAttendDate() {
        try { return wait.until(ExpectedConditions.visibilityOf(Attenddate)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getMonthSelection() {
        try { return wait.until(ExpectedConditions.visibilityOf(Monthselection)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getYearSelection() {
        try { return wait.until(ExpectedConditions.visibilityOf(Yearselection)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getTotalMonthlyHours() {
        try { return wait.until(ExpectedConditions.visibilityOf(totalmonthlyhour)).getText(); }
        catch (Exception e) { return ""; }
    }

    public String getWorkingHours() {
        try { return wait.until(ExpectedConditions.visibilityOf(workingHours)).getText(); }
        catch (Exception e) { return ""; }
    }

    public void Navigateback() {
        wait.until(ExpectedConditions.elementToBeClickable(Navigateback)).click();
    }

    public boolean isElementPresent(String resourceId) {
        return !driver.findElements(By.id(resourceId)).isEmpty();
    }

    public void clickRefresh() {
        wait.until(ExpectedConditions.elementToBeClickable(Refreshbtn)).click();
    }

    public void clickMyAttendanceTab() {
        wait.until(ExpectedConditions.elementToBeClickable(Myattendance)).click();
    }

    public void clickTeamAttendanceTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(Teamattendance)).click();
        } catch (Exception e) {
            System.out.println("Team Attendance tab not clickable: " + e.getMessage());
        }
    }

    public void clickApply() {
        wait.until(ExpectedConditions.elementToBeClickable(Applybtn)).click();
    }

    public void clickRegularize() {
        wait.until(ExpectedConditions.elementToBeClickable(Regularizebtn)).click();
    }
}