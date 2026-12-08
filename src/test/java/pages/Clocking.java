package pages;

import io.appium.java_client.android.AndroidDriver;
import io.github.bonigarcia.wdm.webdriver.WebDriverBrowser;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.beans.ExceptionListener;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Clocking {

    public WebElement clockIn;
    AndroidDriver driver;
    static WebDriverWait wait;


    public Clocking(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ==============================
    // ELEMENTS
    // ==============================

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Open navigation drawer']")
    public static WebElement Menu;

    @FindBy(xpath = "//android.widget.CheckedTextView[@resource-id='com.orange.payroll:id/design_menu_item_text' and @text='Clocking']")
    public static WebElement Clockingmodule;

    @FindBy(id = "com.orange.payroll:id/clockingTypeLayout")
    public static WebElement clockingType;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwReason\" and @text=\"test123\"]")
    public static WebElement Clockinoption1;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwReason\" and @text=\"Krishna KT|\"]")
    public static WebElement Clockinoption2;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"android:id/message\"]")
    static WebElement ClockMessage;

  //  @FindBy(xpath = "//android.widget.Button[@resource-id=\"android:id/button1\"]")

    public static WebElement CloseMessage;

    @FindBy(id = "com.orange.payroll:id/btnIn")
    public static WebElement clockInBtn;

    @FindBy(id = "com.orange.payroll:id/btnOut")
    public static WebElement clockOutBtn;

    @FindBy(id = "com.orange.payroll:id/txtvwCheckStatus")
    public static WebElement clockStatusText;

    @FindBy(id = "android:id/button1")
    public WebElement Closeconfirmationmessage;

    @FindBy(xpath = "//android.widget.ImageView[@content-desc='Done']")
    WebElement doneBtn;


    @FindBy(xpath = "//android.widget.TextView[@text=\"Clocking\"]")
    WebElement Clockingpage;

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc=\"Navigate up\"]")
    WebElement Navigateback;

    // ── Address & Buffer Timer ───────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwCurrentAddress")
    public  WebElement Currentclocaddress;

    @FindBy(id = "android:id/button1")
    public  WebElement successfullmessage;

    @FindBy(id = "com.orange.payroll:id/tv_minute")
    public  WebElement bufferTimer;



    // ── Last Clock Record (bottom of screen) ────────────────────────────────
    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/txtvwCheckStatus\"]")
    public  WebElement lastClockStatusonclockinpage;

    @FindBy(id = "com.orange.payroll:id/txtvwCheckAddress")
    public  WebElement lastClockAddress;

    @FindBy(id = "com.orange.payroll:id/txtvwCheckTime")
    public  WebElement lastClockTime;
    // Attendance history card locators in the clockin page

    @FindBy(id="com.orange.payroll:id/txtvwCheckTime")
    public WebElement attendancecardclocktime;


    // ── Attendance Panel ─────────────────────────────────────────────────────
    @FindBy(id = "com.orange.payroll:id/txtvwInTime")
    public  WebElement attInTime;

    @FindBy(id = "com.orange.payroll:id/txtvwOutTime")
    public  WebElement attOutTime;

    @FindBy(id = "com.orange.payroll:id/txtvwPresentDays")
    public  WebElement attPresentDays;

    @FindBy(id = "com.orange.payroll:id/txtvwAttStatus")
    public  WebElement attStatus;


    //==================================
    // Last clocking history pages
    //==================================
    @FindBy (id = "com.orange.payroll:id/iv_arrow")
    public static WebElement Lastclockinghistoryarrow;




    // ==============================
    // NAVIGATION
    // ==============================

    // Open Clocking module and Check the clockin page displaying or not

    public void openClockingScreen() {

        wait.until(ExpectedConditions.elementToBeClickable(Menu)).click();

        wait.until(ExpectedConditions.elementToBeClickable(Clockingmodule)).click();

        wait.until(ExpectedConditions.visibilityOf(Clockingpage)).isDisplayed();

    }




    // Navigate from the clock in screen

    public void Navigateback() {
        wait.until(ExpectedConditions.elementToBeClickable(Navigateback)).click();
    }

    // Open Clocking module and Navigate back to the dashboard
    public void openclockinandnavigateback() {
        wait.until(ExpectedConditions.elementToBeClickable(Menu)).click();

        wait.until(ExpectedConditions.elementToBeClickable(Clockingmodule)).click();

        wait.until(ExpectedConditions.visibilityOf(Clockingpage)).isDisplayed();

        wait.until(ExpectedConditions.elementToBeClickable(Navigateback)).click();

    }
    // Get Clock in status

    public String getClockStatus() {
        return wait.until(ExpectedConditions.visibilityOf(lastClockStatusonclockinpage)).getText();

    }



    // =========================================
    // CLOCKING DROPDOWN ACTIONS
    // =========================================

    public void openClockingType() {

        wait.until(ExpectedConditions.elementToBeClickable(clockingType)).click();
    }


    public void selectClockInoption1() {

        openClockingType();
        wait.until(ExpectedConditions.elementToBeClickable(Clockinoption1)).click();
    }

    public void selectClockInoption2() {

        openClockingType();
        wait.until(ExpectedConditions.elementToBeClickable(Clockinoption2)).click();
    }

    // =========================================
    // CLOCK-IN/OUT ACTION
    // =========================================

    public void performClockIn() {

        //openClockingScreen();
        wait.until(ExpectedConditions.elementToBeClickable(clockInBtn)).click();
        wait.until(ExpectedConditions.elementToBeClickable(Closeconfirmationmessage)).click();
    }

    public void performClockout(){
       // openClockingScreen();
        wait.until(ExpectedConditions.elementToBeClickable(clockOutBtn)).click();
        wait.until(ExpectedConditions.elementToBeClickable(Closeconfirmationmessage)).click();
    }

    // =========================================
    // Pop ACTION after clock-in/out
    // =========================================

    public String getConfirmationMessage() {


        return wait.until(ExpectedConditions.visibilityOf(ClockMessage)).getText();

    }

     // Close confirmation message after clockin or clock out action
    public void closeConfirmationMessage() {

        wait.until(ExpectedConditions.elementToBeClickable(Closeconfirmationmessage)).click();
    }

    // Get currentclockaddress
    public String getAddress() {

        return wait.until(ExpectedConditions.visibilityOf(Currentclocaddress)).getText();
    }


    // get buffer Timer
    public String getBufferTimer() {

        return wait.until(ExpectedConditions.visibilityOf(bufferTimer)).getText();
    }


    // get Last clock status in clock in page
    public String getLastClockStatus() {
        return wait.until(ExpectedConditions.visibilityOf(lastClockStatusonclockinpage)).getText();

    }


    // get Last clock Address in clock in page
    public String getLastClockAddress() {
        return wait.until(ExpectedConditions.visibilityOf(lastClockAddress)).getText();

    }


    // get last Clock time in Clock in page
    public String getLastClockTime() {
        String actualTime = wait.until(ExpectedConditions.visibilityOf(lastClockTime)).getText().trim();

        wait.until(ExpectedConditions.visibilityOf(lastClockTime)).getText();
        DateTimeFormatter inputFormat = DateTimeFormatter.ofPattern("hh:mm:ss a");

        DateTimeFormatter outputFormat = DateTimeFormatter.ofPattern("hh:mm a");

        LocalTime time = LocalTime.parse(actualTime, inputFormat);

        return time.format(outputFormat);


    }
    // Method To get the status in boolean value

    public boolean isClockedIn() {

        String status = wait.until(ExpectedConditions.visibilityOf(lastClockStatusonclockinpage)).getText().trim().toLowerCase();

        return status.contains("clocked-in");
    }

    public boolean isclokedOut () {
        String status = wait.until(ExpectedConditions.visibilityOf(lastClockStatusonclockinpage)).getText().trim().toLowerCase();

        return status.contains("clocked-out");
    }

    public static void navigatetoattendancehistory() {
        wait.until(ExpectedConditions.elementToBeClickable(Lastclockinghistoryarrow)).click();

    }


    // get Attendance history Time

}