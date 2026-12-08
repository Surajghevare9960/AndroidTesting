package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AttendanceHistory {
    AndroidDriver driver;
    WebDriverWait wait;



    // ── Constructor ──────────────────────────────────────────────────────────
    public AttendanceHistory(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // Attedance Histoy Page Title
    @FindBy(xpath = "//android.widget.TextView[@text=\"Attendance History\"]")
    public WebElement AttedancehistoryTitle;

    // Attendance History page search
    @FindBy(id = "com.orange.payroll:id/ivSearch")
    public WebElement AttendancehistorySearch;


    // Date Filters
    @FindBy(id = "com.orange.payroll:id/textviewFromDate")
    public WebElement Attedancefromdate;

    @FindBy(id = "com.orange.payroll:id/textviewToDate")
    public WebElement AttendanceToDate;

    @FindBy(id = "com.orange.payroll:id/buttonChange")
    public WebElement Applybutton;


    // Timeline
    @FindBy(id = "com.orange.payroll:id/container_timeline_indicator")
    public WebElement timelineContainer;

    @FindBy(id = "com.orange.payroll:id/iv_timeline_indicator")
    public WebElement timelineIndicator;

    @FindBy(id = "com.orange.payroll:id/tv_timeline_indicator_line")
    public WebElement timelineLine;

    @FindBy(id = "com.orange.payroll:id/tv_timeline_time")
    public WebElement timelineDate;

    @FindBy(id = "com.orange.payroll:id/rv_horizontal_timeline")
    public WebElement horizontalTimelineList;

    // Attendance Cards
    @FindBy(id = "com.orange.payroll:id/timeline_obj_cardview")
    public List<WebElement> attendanceCards;

    @FindBy(id = "com.orange.payroll:id/timeTxtView")
    public List<WebElement> attendanceTimes;

    @FindBy(id = "com.orange.payroll:id/In_Out_FlagTxtView")
    public List<WebElement> attendanceStatuses;

    @FindBy(id = "com.orange.payroll:id/locationTxtView")
    public List<WebElement> attendanceLocations;


    // Navigations

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc=\"Navigate up\"]")
    public WebElement navigateback;


    // Methods //



    //  Get Title
    public String Getattendancehistorytitle (){
        return wait.until(ExpectedConditions.visibilityOf(AttedancehistoryTitle)).getText();
    }

    // Click on Search button
    public void searhbuttonclick (){
        wait.until(ExpectedConditions.elementToBeClickable(AttendancehistorySearch)).click();
    }

    // Click on the From date and To date selection
    public void Fromdateclick (){
        wait.until(ExpectedConditions.elementToBeClickable(Attedancefromdate)).click();
    }

    public void Todateclick (){
        wait.until(ExpectedConditions.elementToBeClickable(AttendanceToDate)).click();
    }


    // Get latest Attendance Time //
    List<WebElement> attendanceStatus;
    public String getLatestAttendanceTime() {

        return attendanceTimes.get(0).getText().trim();
    }

    public String getLatestAttendanceStatus() {

        return attendanceStatus.get(0).getText().trim();
    }



}
