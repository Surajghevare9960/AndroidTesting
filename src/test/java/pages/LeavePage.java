package pages;

import Reusable_methods.Menu_drawer;
import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import io.appium.java_client.AppiumBy;

import java.time.Duration;
import java.util.List;

/**
 * LeavePage – Page Object for the HRMS Leave module.
 *
 * All locators are derived from the live DOM (resource-id / content-desc / text)
 * as observed in the running application.  No locator is invented.
 *
 * Resource-id prefix: com.orange.payroll:id/
 */
public class LeavePage {

    AndroidDriver driver;
    WebDriverWait wait;
    Menu_drawer menuDrawer;
    public Properties properties = new Properties();
    LoginPage   loginPage;


    // ── Navigation ────────────────────────────────────────────────────────────

    /** "Leaves" title label on the Leave module screen */
    @FindBy(xpath = "//android.widget.TextView[@text='Leaves']")
    public WebElement LeaveTitle;

    // ── Top-level tabs ────────────────────────────────────────────────────────

    /** Balance tab (content-desc="Balance") */
    @FindBy(xpath = "//android.widget.LinearLayout[@content-desc='Balance']")
    public WebElement LeaveBalanceTab;

    /** Status tab (content-desc="Status") */
    @FindBy(xpath = "//android.widget.LinearLayout[@content-desc='Status']")
    public WebElement LeaveStatusTab;

    // ── Month / Year filter ───────────────────────────────────────────────────

    /** Month selector Spinner */
    @FindBy(id = "com.orange.payroll:id/spinnerMonth")
    public WebElement MonthSelection;

    /** Year selector Spinner */
    @FindBy(id = "com.orange.payroll:id/yearspin")
    public WebElement YearSelection;

    /** Apply / Change button for month-year filter */
    @FindBy(id = "com.orange.payroll:id/buttonChange")
    public WebElement ApplyButton;

    // ── Leave Balance section ─────────────────────────────────────────────────

    /** Date-range header shown on the Balance tab */
    @FindBy(id = "com.orange.payroll:id/textViewDateRange")
    public WebElement LeaveBalanceHeader;

    /** "Code" column header */
    @FindBy(xpath = "//android.widget.TextView[@text='Code']")
    public WebElement CodeColumn;

    /** "Opening" column header */
    @FindBy(xpath = "//android.widget.TextView[@text='Opening']")
    public WebElement OpeningColumn;

    /** "Used" column header */
    @FindBy(xpath = "//android.widget.TextView[@text='Used']")
    public WebElement UsedColumn;

    /** "Balance" column header */
    @FindBy(xpath = "//android.widget.TextView[@text='Balance']")
    public WebElement BalanceColumn;

    // ── Comp-Off ──────────────────────────────────────────────────────────────

    /** Comp-Off calendar / icon button */
    @FindBy(id = "com.orange.payroll:id/compoffLeave")
    public WebElement CompOffButton;

    // ── Add Leave button ──────────────────────────────────────────────────────

    /** FAB / image-view that opens the Add Leave form */
    @FindBy(id = "com.orange.payroll:id/addTicketImgView")
    public WebElement AddLeaveButton;

    // ── Leave Record panel (Status tab) ───────────────────────────────────────

    /** Leave type label on a record row */
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/txtvwLeaveType']")
    public WebElement LeaveTypeRecord;

    /** Leave status icon on a record row */
    @FindBy(xpath = "//android.widget.ImageView[@resource-id='com.orange.payroll:id/imgvwLeaveStatus']")
    public WebElement LeaveStatusIcon;

    /** "Applied On:" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Applied On:']")
    public WebElement AppliedOnLabel;

    /** Applied-on date value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveAppliedOn")
    public WebElement LeaveAppliedDate;

    /** Leave ID label */
    @FindBy(xpath = "//android.widget.TextView[@text='ID:']")
    public WebElement LeaveIdLabel;

    /** Leave ID value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveId")
    public WebElement LeaveIdValue;

    /** "Leave From" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Leave From']")
    public WebElement LeaveFromLabel;

    /** Leave-from date value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveFrom")
    public WebElement LeaveFromDate;

    /** "Leave To" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Leave To']")
    public WebElement LeaveToLabel;

    /** Leave-to date value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveTo")
    public WebElement LeaveToDate;

    /** "Period" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Period']")
    public WebElement LeavePeriodLabel;

    /** Period (number of days) value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeavePeriod")
    public WebElement LeavePeriodValue;

    /** "Reason" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Reason']")
    public WebElement LeaveReasonLabel;

    /** Reason value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveReason")
    public WebElement LeaveReasonValue;

    /** "Assigned as:" label */
    @FindBy(xpath = "//android.widget.TextView[@text='Assigned as: ']")
    public WebElement AssignedAsLabel;

    /** Assigned-as value */
    @FindBy(id = "com.orange.payroll:id/txtvwLeaveAssignedAs")
    public WebElement AssignedAsValue;

    // ── Approval hierarchy ────────────────────────────────────────────────────

    /** Applicant icon in the approval hierarchy */
    @FindBy(id = "com.orange.payroll:id/iv_A")
    public WebElement ApplicantIcon;

    /** Level-1 approver icon */
    @FindBy(xpath = "(//android.widget.ImageView[@resource-id='com.orange.payroll:id/img_level'])[1]")
    public WebElement LevelOneApprover;

    /** Level-2 approver icon */
    @FindBy(xpath = "(//android.widget.ImageView[@resource-id='com.orange.payroll:id/img_level'])[2]")
    public WebElement LevelTwoApprover;

    // ── Add Leave Application form ────────────────────────────────────────────

    /** Leave-type spinner / dropdown on the Add Leave form */
    @FindBy(id = "android:id/text1")
    public WebElement LeaveTypeSpinner;

    /** From-date input field */
    @FindBy(id = "com.orange.payroll:id/input_dateTime")
    public WebElement FromDateInput;

    /** To-date input field */
    @FindBy(id = "com.orange.payroll:id/input_ToDate")
    public WebElement ToDateInput;

    /** Number-of-days / period input */
    @FindBy(id = "com.orange.payroll:id/input_days")
    public WebElement DaysInput;

    /** Reason text input */
    @FindBy(id = "com.orange.payroll:id/input_reason")
    public WebElement ReasonInput;

    /** Submit / Save button on the Add Leave form */
    @FindBy(id = "com.orange.payroll:id/buttonSave")
    public WebElement SubmitButton;

    // ── Status-tab filter (From / To date labels) ─────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@text='From Date']")
    public WebElement FromDateLabel;

    @FindBy(xpath = "//android.widget.TextView[@text='To Date']")
    public WebElement ToDateLabel;

    @FindBy(id = "com.orange.payroll:id/textviewFromDate")
    public WebElement FromDateSelection;

    @FindBy(id = "com.orange.payroll:id/textviewToDate")
    public WebElement ToDateSelection;



    // Montyh Year scrolling element
    @FindBy(id = "com.orange.payroll:id/spinnerMonth")
    private WebElement monthSpinner;

    @FindBy(id = "com.orange.payroll:id/yearspin")
    private WebElement yearSpinner;

    @FindBy(id = "com.orange.payroll:id/buttonChange")
    private WebElement applyButton;


    // ── Constructor ───────────────────────────────────────────────────────────

    public LeavePage(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
        this.menuDrawer = new Menu_drawer(driver);
        try {
            FileInputStream fis = new FileInputStream(
                    "C:\\Users\\Heli\\Suraj\\AndroidTesting-master\\AndroidTesting-master\\src\\test\\resources\\config\\config.properties"
            );

            properties.load(fis);
            fis.close();

        } catch (IOException e) {
            throw new RuntimeException("Unable to load config.properties", e);
        }

    }


    // ═════════════════════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns true when the "Leaves" title is visible on screen,
     * confirming the Leave module has loaded.
     */
    public boolean isLeavePageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(LeaveTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }


    public void goToLeave() {
        menuDrawer.goToLeaves();
    }

    public void openAddLeaveForm(){
        wait.until(ExpectedConditions.elementToBeClickable(AddLeaveButton)).click();
    }


    // ═════════════════════════════════════════════════════════════════════════
    //  TABS
    // ═════════════════════════════════════════════════════════════════════════

    /** Click the Balance tab. */
    public void clickBalanceTab() {
        wait.until(ExpectedConditions.elementToBeClickable(LeaveBalanceTab)).click();
    }

    /** Click the Status tab. */
    public void clickStatusTab() {
        wait.until(ExpectedConditions.elementToBeClickable(LeaveStatusTab)).click();
    }

    /** Returns true when the Balance tab header (date-range) is visible. */
    public boolean isBalanceHeaderVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(LeaveBalanceHeader)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  LEAVE BALANCE DATA
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns all leave-code values visible in the Balance table.
     * DOM-confirmed resource-id: com.orange.payroll:id/textViewDate (Code column)
     */
    public List<WebElement> getAllLeaveCodeElements() {
        return driver.findElements(By.xpath(
            "//android.widget.RecyclerView[@resource-id='com.orange.payroll:id/recycleViewAttendance']"
            + "//android.widget.TextView[@resource-id='com.orange.payroll:id/textViewDate']"));
    }

    /**
     * Returns all Opening values visible in the Balance table.
     * DOM-confirmed resource-id: com.orange.payroll:id/textViewInTime (Opening column)
     */
    public List<WebElement> getAllOpeningElements() {
        return driver.findElements(By.xpath(
            "//android.widget.RecyclerView[@resource-id='com.orange.payroll:id/recycleViewAttendance']"
            + "//android.widget.TextView[@resource-id='com.orange.payroll:id/textViewInTime']"));
    }

    /**
     * Returns all Used values visible in the Balance table.
     * DOM-confirmed resource-id: com.orange.payroll:id/textViewOutTime (Used column)
     */
    public List<WebElement> getAllUsedElements() {
        return driver.findElements(By.xpath(
            "//android.widget.RecyclerView[@resource-id='com.orange.payroll:id/recycleViewAttendance']"
            + "//android.widget.TextView[@resource-id='com.orange.payroll:id/textViewOutTime']"));
    }

    /**
     * Returns all Balance values visible in the Balance table.
     * DOM-confirmed resource-id: com.orange.payroll:id/textViewTotal (Balance column)
     */
    public List<WebElement> getAllBalanceElements() {
        return driver.findElements(By.xpath(
            "//android.widget.RecyclerView[@resource-id='com.orange.payroll:id/recycleViewAttendance']"
            + "//android.widget.TextView[@resource-id='com.orange.payroll:id/textViewTotal']"));
    }

    /** Safe getText – returns empty string instead of throwing. */
    public String getTextSafe(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    /** Safe getText by resource-id – returns empty string instead of throwing. */
    public String getTextById(String resourceId) {
        try {
            List<WebElement> els = driver.findElements(By.id(resourceId));
            return els.isEmpty() ? "" : els.get(0).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  MONTH / YEAR FILTER
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Month spinner is displayed. */
    public boolean isMonthSelectorDisplayed() {
        return isElementPresent("com.orange.payroll:id/spinnerMonth");
    }

    /** Returns true when the Year spinner is displayed. */
    public boolean isYearSelectorDisplayed() {
        return isElementPresent("com.orange.payroll:id/yearspin");
    }

    /** Returns the currently displayed month text from the Spinner. */
    public String getSelectedMonth() {
        try {
            List<WebElement> tv = driver.findElements(
                By.xpath("//android.widget.Spinner[@resource-id='com.orange.payroll:id/spinnerMonth']"
                    + "//android.widget.TextView"));
            return tv.isEmpty() ? "" : tv.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    /** Returns the currently displayed year text from the Spinner. */
    public String getSelectedYear() {
        try {
            List<WebElement> tv = driver.findElements(
                By.xpath("//android.widget.Spinner[@resource-id='com.orange.payroll:id/yearspin']"
                    + "//android.widget.TextView"));
            return tv.isEmpty() ? "" : tv.get(0).getText().trim();
        } catch (Exception e) { return ""; }
    }

    /** Clicks the Month spinner to open the dropdown. */
    public void clickMonth() {
        wait.until(ExpectedConditions.elementToBeClickable(MonthSelection)).click();
    }

    /** Clicks the Year spinner to open the dropdown. */
    public void clickYear() {
        wait.until(ExpectedConditions.elementToBeClickable(YearSelection)).click();
    }

    /**
     * Selects a month from the spinner dropdown by its display text (e.g. "September").
     */
    public void selectMonthByText(String monthText) {

        try {

            // Open Month Spinner
            wait.until(ExpectedConditions.elementToBeClickable(monthSpinner)).click();

            // Find month from dropdown
            By monthLocator = By.xpath("//android.widget.TextView[@text='" + monthText + "']");

            // Wait and click the required month
            WebElement month = wait.until(ExpectedConditions.elementToBeClickable(monthLocator));

            month.click();

            System.out.println("Selected Month: " + monthText);

        } catch (Exception e) {

            System.out.println("Unable to select month: " + monthText);
            e.printStackTrace();

        }
    }

    /**
     * Selects a year from the spinner dropdown by its display text (e.g. "2026").
     */
    public void selectYearByText(String yearText) {
        By locator = By.xpath("//android.widget.TextView[@text='" + yearText + "']");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (Exception e) {
            try {
                driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" +
                    ".scrollIntoView(new UiSelector().text(\"" + yearText + "\"))"));
                driver.findElement(locator).click();
            } catch (Exception ex) {
                System.out.println("⚠️  Could not select year [" + yearText + "]: " + ex.getMessage());
            }
        }
    }

    /** Clicks the Apply / Change button to apply the month-year filter. */
    public void clickApply() {
        wait.until(ExpectedConditions.elementToBeClickable(ApplyButton)).click();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  COMP-OFF
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Comp-Off button is visible. */
    public boolean isCompOffDisplayed() {
        return !driver.findElements(By.id("com.orange.payroll:id/compoffLeave")).isEmpty();
    }

    /** Clicks the Comp-Off button. */
    public void clickCompOff() {
        wait.until(ExpectedConditions.elementToBeClickable(CompOffButton)).click();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ADD LEAVE BUTTON
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Add Leave button is visible. */
    public boolean isAddButtonDisplayed() {
        return !driver.findElements(By.id("com.orange.payroll:id/addTicketImgView")).isEmpty();
    }

    /** Returns true when the Add Leave button is enabled. */
    public boolean isAddButtonEnabled() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(AddLeaveButton)).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    /** Clicks the Add Leave button. */
    public void clickAdd() {
        wait.until(ExpectedConditions.elementToBeClickable(AddLeaveButton)).click();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ADD LEAVE FORM
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Leave-type spinner on the Add form is visible. */
    public boolean isLeaveFormDisplayed() {
        return !driver.findElements(By.id("android:id/text1")).isEmpty();
    }

    /**
     * Selects a leave type from the spinner by its text.
     * Clicks the spinner first, then picks the matching item.
     */
    public void selectLeaveType(String leaveTypeText) {
        wait.until(ExpectedConditions.elementToBeClickable(LeaveTypeSpinner)).click();
        By option = By.xpath("//android.widget.TextView[@text='" + leaveTypeText + "']");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(option)).click();
        } catch (Exception e) {
            try {
                driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" +
                    ".scrollIntoView(new UiSelector().text(\"" + leaveTypeText + "\"))"));
                driver.findElement(option).click();
            } catch (Exception ex) {
                System.out.println("⚠️  Could not select leave type [" + leaveTypeText + "]: " + ex.getMessage());
            }
        }
    }

    /**
     * Enters the From date.  The field accepts text input (EditText).
     * Format should match the app's expected format (e.g. "01/06/2026").
     */
    public void enterFromDate(String date) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(FromDateInput));
        el.click();
        el.clear();
        el.sendKeys(date);
    }

    /**
     * Enters the To date.
     */
    public void enterToDate(String date) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(ToDateInput));
        el.click();
        el.clear();
        el.sendKeys(date);
    }

    /**
     * Returns the number of days calculated by the app (read from DaysInput).
     */
    public String getNumberOfDays() {
        return getTextSafe(DaysInput);
    }

    /**
     * Enters the leave reason.
     */
    public void enterReason(String reason) {
        WebElement el = wait.until(ExpectedConditions.elementToBeClickable(ReasonInput));
        el.click();
        el.clear();
        el.sendKeys(reason);
    }

    /** Clicks the Submit / Save button on the Add Leave form. */
    public void clickSubmit() {
        wait.until(ExpectedConditions.elementToBeClickable(SubmitButton)).click();
    }

    /** Clicks the Android back button to cancel / go back. */
    public void clickBack() {
        driver.navigate().back();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  VALIDATION MESSAGES
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns true when any Toast or validation message is visible.
     * Checks common Toast resource-id and generic message patterns.
     */
    public boolean isValidationMessageDisplayed() {
        // Toast messages
        if (!driver.findElements(By.xpath(
                "//android.widget.Toast")).isEmpty()) return true;
        // Inline error / snackbar
        if (!driver.findElements(By.id(
                "com.orange.payroll:id/snackbar_text")).isEmpty()) return true;
        // AlertDialog message
        if (!driver.findElements(By.id(
                "android:id/message")).isEmpty()) return true;
        return false;
    }

    /**
     * Returns the text of the first visible validation / Toast message.
     */
    public String getValidationMessage() {
        List<WebElement> toasts = driver.findElements(
                By.xpath("//android.widget.Toast"));
        if (!toasts.isEmpty()) return toasts.get(0).getText().trim();

        List<WebElement> snack = driver.findElements(
                By.id("com.orange.payroll:id/snackbar_text"));
        if (!snack.isEmpty()) return snack.get(0).getText().trim();

        List<WebElement> dialog = driver.findElements(
                By.id("android:id/message"));
        if (!dialog.isEmpty()) return dialog.get(0).getText().trim();

        return "";
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  LEAVE RECORD PANEL
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns all visible leave-type elements in the Status/Record panel. */
    public List<WebElement> getAllRecordLeaveTypeElements() {
        return driver.findElements(By.id("com.orange.payroll:id/txtvwLeaveType"));
    }

    /** Returns the leave-type text of the first visible record. */
    public String getFirstRecordLeaveType() {
        List<WebElement> els = getAllRecordLeaveTypeElements();
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    /** Returns the leave-from date of the first visible record. */
    public String getFirstRecordFromDate() {
        return getTextById("com.orange.payroll:id/txtvwLeaveFrom");
    }

    /** Returns the leave-to date of the first visible record. */
    public String getFirstRecordToDate() {
        return getTextById("com.orange.payroll:id/txtvwLeaveTo");
    }

    /** Returns the period (days) of the first visible record. */
    public String getFirstRecordPeriod() {
        return getTextById("com.orange.payroll:id/txtvwLeavePeriod");
    }

    /** Returns the reason of the first visible record. */
    public String getFirstRecordReason() {
        return getTextById("com.orange.payroll:id/txtvwLeaveReason");
    }

    /** Returns the applied-on date of the first visible record. */
    public String getFirstRecordAppliedOn() {
        return getTextById("com.orange.payroll:id/txtvwLeaveAppliedOn");
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  GENERIC HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the element with the given resource-id is present in the DOM. */
    public boolean isElementPresent(String resourceId) {
        return !driver.findElements(By.id(resourceId)).isEmpty();
    }

    /**
     * Scrolls down once using a swipe gesture.
     * Used to reveal off-screen elements in lists.
     */
    public void scrollDown() {
        try {
            driver.executeScript("mobile: swipeGesture",
                ImmutableMap.of(
                    "left", 100, "top", 600, "width", 800, "height", 400,
                    "direction", "up", "percent", 0.5));
        } catch (Exception e) {
            System.out.println("⚠️  scrollDown failed: " + e.getMessage());
        }
    }

    /**
     * Dismisses an alert dialog by clicking the positive button (android:id/button1).
     * Safe to call even when no dialog is present.
     */
    public void dismissAlertIfPresent() {
        try {
            List<WebElement> btn = driver.findElements(By.id("android:id/button1"));
            if (!btn.isEmpty()) btn.get(0).click();
        } catch (Exception e) {
            // No dialog – ignore
        }
    }

    /**
     * Clicks the negative / Cancel button on an alert dialog (android:id/button2).
     */
    public void cancelAlertIfPresent() {
        try {
            List<WebElement> btn = driver.findElements(By.id("android:id/button2"));
            if (!btn.isEmpty()) btn.get(0).click();
        } catch (Exception e) {
            // No dialog – ignore
        }
    }

    public void selectConfiguredMonth() {


        String selection = properties.getProperty("leave.month.selection", "CURRENT");

        String monthText;

        if (selection.equalsIgnoreCase("CURRENT")) {

            monthText = LocalDate.now()
                    .getMonth()
                    .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        } else {

            monthText = properties.getProperty("leave.selected.month");
        }

        // Validate configured month
        List<String> months = Arrays.asList(
                properties.getProperty("months").split(",")
        );

        if (!months.contains(monthText)) {
            throw new IllegalArgumentException("Invalid month: " + monthText);
        }

        // Click Month Spinner
        By monthSpinner = By.id("com.orange.payroll:id/spinnerMonth");

        wait.until(ExpectedConditions.elementToBeClickable(monthSpinner)).click();

        // Select month from dropdown
        By monthOption = AppiumBy.androidUIAutomator(
                "new UiSelector().text(\"" + monthText + "\")"
        );

        wait.until(ExpectedConditions.elementToBeClickable(monthOption)).click();

        // Click Apply
        By applyButton = By.id("com.orange.payroll:id/buttonChange");

        wait.until(ExpectedConditions.elementToBeClickable(applyButton)).click();

        System.out.println("Selected Month: " + monthText);
    }

}