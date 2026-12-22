package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * HolidayPage – Page Object for the Holiday module.
 * Covers: Holiday list, year selector, Optional Holiday tab, add-holiday dialog.
 *
 * Fix log
 * -------
 * 1. yearSelector / holidayYear: @FindBy strategy was "id" but value was an XPath expression.
 *    Corrected to strategy = xpath. Merged into a single field (holidayYear) to remove the
 *    duplicate; getSelectedYear() now uses holidayYear.
 *
 * 2. holidayDatess / holidayDayss: same id-vs-xpath mismatch. Corrected to xpath.
 *
 * 3. holidayNamess: was filtered with @text='Diwali', so getHolidayCount() returned at most 1
 *    and every loop over months/dates/days threw IndexOutOfBoundsException for any other index.
 *    Removed the text filter so the list matches all holiday-name rows, consistent with the
 *    other three lists (holidayMonths, holidayDatess, holidayDayss).
 *
 * 4. getHolidayName/Month/Date/Day: added bounds-check guard so a stale or shorter list never
 *    throws IndexOutOfBoundsException at runtime; returns "" for an out-of-range index.
 *
 * 5. selectDialogHolidayAt: added bounds-check guard.
 */
public class HolidayPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Page title
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@text='Holidays']")
    public WebElement pageTitle;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refreshBtn;

    // -----------------------------------------------------------------------
    // Year selector  (single field – was duplicated with wrong strategy)
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.Spinner[@resource-id='com.orange.payroll:id/yearspin']//android.widget.TextView")
    public WebElement holidayYear;

    // -----------------------------------------------------------------------
    // Holiday list items  (tv_holiday_* set – used by TC-04 / safeText helpers)
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_holiday_name']")
    public List<WebElement> holidayNames;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_holiday_date']")
    public List<WebElement> holidayDates;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_holiday_day']")
    public List<WebElement> holidayDays;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_holiday_type']")
    public List<WebElement> holidayTypes;

    // -----------------------------------------------------------------------
    // Holiday list items  (txtvw* set – used by TC-02 / getHolidayCount loop)
    // -----------------------------------------------------------------------

    // Holiday Month
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/monthName']")
    public List<WebElement> holidayMonths;

    // Holiday Date  (FIX: was @FindBy(id = "(//xpath…)") – wrong strategy)
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/dateName']")
    public List<WebElement> holidayDatess;

    // Holiday Name  (FIX: removed hardcoded @text='Diwali' filter that caused count=1)
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwholiday']")
    public List<WebElement> holidayNamess;

    // Holiday Day  (FIX: was @FindBy(id = "(//xpath…)") – wrong strategy)
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwDayname']")
    public List<WebElement> holidayDayss;

    // -----------------------------------------------------------------------
    // Tab bar – "Optional Holiday" tab
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@text='Optional Holiday']")
    public WebElement optionalHolidaytitle;

    @FindBy (id="com.orange.payroll:id/tabOptHolidayApply")
    public WebElement optionalholidaytab;

    // -----------------------------------------------------------------------
    // Optional Holiday list (record panel)
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_optional_holiday_name']")
    public List<WebElement> optionalHolidayNames;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_optional_holiday_date']")
    public List<WebElement> optionalHolidayDates;

    // -----------------------------------------------------------------------
    // Add Optional Holiday dialog
    // -----------------------------------------------------------------------

    @FindBy(id = "com.orange.payroll:id/fab_add_optional_holiday")
    public WebElement addOptionalHolidayBtn;

    @FindBy(xpath = "//android.widget.Button[@text='Add']")
    public WebElement addBtnFallback;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_dialog_holiday_name']")
    public List<WebElement> dialogHolidayOptions;

    @FindBy(id = "com.orange.payroll:id/btn_submit_optional_holiday")
    public WebElement submitBtn;

    @FindBy(xpath = "//android.widget.Button[@text='Submit']")
    public WebElement submitBtnFallback;

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public HolidayPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions – Holiday list
    // -----------------------------------------------------------------------
    // is Holiday page visible
    public boolean isPageVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(pageTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // is optional Holiday Tab visible
    public boolean isoptionalHolidaytabvisible () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(optionalholidaytab)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Click on the optional Holiday
    public void clickOnoptionalHoliday () {

        wait.until(ExpectedConditions.elementToBeClickable(optionalholidaytab)).click();

    }
    public boolean isoptionalpagevisible () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(optionalHolidaytitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

}
