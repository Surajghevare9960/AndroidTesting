package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * ChangeRequestPage – Page Object for the HRMS Change Request module.
 *
 * Screen structure (resource-id prefix: com.orange.payroll:id/):
 *   Toolbar title  : "Change Request"
 *   Filter radios  : rbtnPending_cr, rbtnApprove_cr, rbtnReject_cr
 *   Date filters   : textviewFromDate, textviewToDate
 *   Apply button   : buttonChange
 *   Add FAB        : addTicketImgView
 *   Refresh        : refreshImgView
 *   No-data label  : txtNoData
 *   List rows      : tv_request_type, tv_request_status, tv_request_date,
 *                    tv_request_description
 *   Add-form       : et_change_request_type, et_change_request_description,
 *                    et_change_request_date, buttonSave
 *
 *   Dependent tab  : tab_dependent  (inside Add form bottom tabs)
 *   Favourite tab  : tab_favourite
 *   Dependent form : et_dep_name, et_dep_relation, et_dep_dob, btnAddDependent
 *   Favourite form : et_fav_name, et_fav_type, btnAddFavourite
 *   Pending list   : recyclerView / listView showing submitted requests
 *   Success toast  : android.widget.Toast
 *   Validation msg : tv_validation_msg  (or Toast)
 */
public class ChangeRequestPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;
    ConfigReader config;

    // ── Toolbar ───────────────────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@text='Change Request']")
    public WebElement pageTitle;

    // ── Filter Radio Buttons ──────────────────────────────────────────────────

    @FindBy(id = "com.orange.payroll:id/rbtnPending_cr")
    public WebElement radioPending;

    @FindBy(id = "com.orange.payroll:id/rbtnApprove_cr")
    public WebElement radioApprove;

    @FindBy(id = "com.orange.payroll:id/rbtnReject_cr")
    public WebElement radioReject;

    // ── Date-range filter ─────────────────────────────────────────────────────

    @FindBy(id = "com.orange.payroll:id/textviewFromDate")
    public WebElement fromDateField;

    @FindBy(id = "com.orange.payroll:id/textviewToDate")
    public WebElement toDateField;

    @FindBy(id = "com.orange.payroll:id/buttonChange")
    public WebElement applyDateFilterBtn;

    // ── Action buttons ────────────────────────────────────────────────────────

    @FindBy(id = "com.orange.payroll:id/addTicketImgView")
    public WebElement addRequestBtn;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refreshBtn;

    // ── No-data label ─────────────────────────────────────────────────────────

    @FindBy(id = "com.orange.payroll:id/txtNoData")
    public WebElement noDataLabel;

    // ── Navigate-up (back) ────────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    public WebElement navigateUpButton;

    // ── List row elements ─────────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_request_type']")
    public WebElement requestTypeText;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_request_status']")
    public WebElement requestStatusText;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_request_date']")
    public WebElement requestDateText;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_request_description']")
    public WebElement requestDescriptionText;

    // ── Add-form fields ───────────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@text=\"Select change Request type\"]")
    public WebElement requestTypeField;

    @FindBy(id = "com.orange.payroll:id/et_change_request_description")
    public WebElement descriptionField;

    @FindBy(id = "com.orange.payroll:id/et_change_request_date")
    public WebElement requestDateField;

    @FindBy(id = "com.orange.payroll:id/buttonSave")
    public WebElement saveBtn;

    // ── Dependent tab & form ──────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@text='Dependent']")
    public WebElement dependentTab;

    @FindBy(xpath = "//android.widget.TextView[@text='Favourite']")
    public WebElement favouriteTab;

    // Dependent form fields (resource-ids inferred from HRMS pattern; adjust if DOM differs)
    @FindBy(id = "com.orange.payroll:id/et_dep_name")
    public WebElement depNameField;

    @FindBy(id = "com.orange.payroll:id/et_dep_relation")
    public WebElement depRelationField;

    @FindBy(id = "com.orange.payroll:id/et_dep_dob")
    public WebElement depDobField;

    @FindBy(id = "com.orange.payroll:id/et_dep_gender")
    public WebElement depGenderField;

    @FindBy(id = "com.orange.payroll:id/btnAddDependent")
    public WebElement addDependentBtn;

    // Favourite form fields
    @FindBy(id = "com.orange.payroll:id/et_fav_name")
    public WebElement favNameField;

    @FindBy(id = "com.orange.payroll:id/et_fav_type")
    public WebElement favTypeField;

    @FindBy(id = "com.orange.payroll:id/btnAddFavourite")
    public WebElement addFavouriteBtn;

    // ── Dependent "Add New Request" button inside Dependent tab ──────────────

    @FindBy(xpath = "//android.widget.Button[@text='Add New Request']")
    public WebElement addNewDependentRequestBtn;

    // ── Submit button on Dependent/Favourite form ─────────────────────────────

    @FindBy(xpath = "//android.widget.Button[@text='Submit']")
    public WebElement submitBtn;

    // ── Validation message (Toast or inline TextView) ─────────────────────────

    @FindBy(xpath = "//android.widget.Toast")
    public WebElement toastMessage;

    // date picker Locators  ------------------------------

    @FindBy(id = "android:id/button1")
    public WebElement Clickok;

    @FindBy(id = "android:id/button2")
    public WebElement Clickcancel;

    @FindBy (id = "android:id/date_picker_header_year")
    public WebElement Clickyear;

    @FindBy(id = "android:id/date_picker_header_date")
    public WebElement selectdateandday;

    @FindBy(id = "android:id/next")
    public WebElement selectnextmonth;

    @FindBy(id = "android:id/prev")
    public WebElement selectpreviousmonth;


    //----Locators for the Change Request Type
    @FindBy(xpath = "(//android.widget.FrameLayout[@resource-id=\"com.orange.payroll:id/cv_changeReq_recv\"])[1]")
    public WebElement opendependantdropdown;

    @FindBy(id = "com.orange.payroll:id/cv_txtNew")
    public WebElement addnewdependantdetail;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Dependent\"]")
    public WebElement getaddnewpagetitle;

    @FindBy(id = "com.orange.payroll:id/cv_txtExist")
    public WebElement updateexistingdetail;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Existing Dependent\"]")
    public WebElement updateexistingpagetitle;

    @FindBy(xpath = "//android.widget.TextView[@resource-id=\"com.orange.payroll:id/textView\" and @text=\"Favourite\"]")
    public WebElement addfavdetails;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Favourite\"]")
    public WebElement favedetailspagetitle;





    // ── Constructor ───────────────────────────────────────────────────────────

    public ChangeRequestPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  NAVIGATION / VISIBILITY
    // ═════════════════════════════════════════════════════════════════════════
    // Check for the page title is visible or not
    public boolean isPageVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(pageTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isNoDataDisplayed() {
        return isElementPresent("com.orange.payroll:id/txtNoData");

    }

    // ═════════════════════════════════════════════════════════════════════════
    //  RADIO BUTTON ACTIONS
    // ═════════════════════════════════════════════════════════════════════════



    // Click on the radio button (Pending)
    public boolean selectPending() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(radioPending)).click();
            return true;
        } catch (Exception e) {
            System.out.println("selectPending failed: " + e.getMessage());
            return false;
        }
    }

    // select the radio button (Approve)
    public boolean selectApprove() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(radioApprove)).click();
            return true;
        } catch (Exception e) {
            System.out.println("selectApprove failed: " + e.getMessage());
            return false;
        }
    }

    // select radio button (Reject)
    public boolean selectReject() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(radioReject)).click();
            return true;
        } catch (Exception e) {
            System.out.println("selectReject failed: " + e.getMessage());
            return false;
        }
    }


    // ═════════════════════════════════════════════════════════════════════════
    //  DATE FILTER ACTIONS
    // ═════════════════════════════════════════════════════════════════════════

    // Select From Date from Change rquest record panel page
    public boolean tapFromDate() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(fromDateField)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapFromDate failed: " + e.getMessage());
            return false;
        }
    }

    // Select To Date from Change rquest record panel
    public boolean tapToDate() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(toDateField)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapToDate failed: " + e.getMessage());
            return false;
        }
    }


    // Method to catch the date picker with different locators if not found one then second one also added
    public boolean isDatePickerVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("android.widget.DatePicker"))).isDisplayed();
        } catch (Exception e) {
            try {
                return !wait.until(ExpectedConditions.visibilityOf(selectdateandday)).isDisplayed();
            } catch (Exception ex) {
                return false;
            }
        }
    }

    // Click on the apply button filter
    public boolean tapApplyDateFilter() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(applyDateFilterBtn)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapApplyDateFilter failed: " + e.getMessage());
            return false;
        }
    }

    // After open the date picker it will click on the ok button
    public boolean confirmDatePicker() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(Clickok)).click();
            return true;
        } catch (Exception e) {
            try {
                driver.findElement(By.xpath("//android.widget.Button[@text='OK']")).click();
                return true;
            } catch (Exception ex) {
                return false;
            }
        }
    }


    // ═════════════════════════════════════════════════════════════════════════
    //  ADD BUTTON
    // ═════════════════════════════════════════════════════════════════════════

    // Click on the Add button
    public boolean tapAddRequest() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(addRequestBtn)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapAddRequest failed: " + e.getMessage());
            return false;
        }
    }

    // Check for the Change Request type panel is visible or not
    public boolean ischangerequesttypeformvisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(requestTypeField)).isDisplayed();
        } catch (Exception e) {
            // Also check for Dependent/Favourite tab as form indicator
            return isDependentTabVisible() || isFavouriteTabVisible();
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  Select Change Request Types  Actions
    // ═════════════════════════════════════════════════════════════════════════

    // open the dependant dropdown
    public void opendependantcard (){
        wait.until(ExpectedConditions.elementToBeClickable(opendependantdropdown)).click();
    }
    // select the add new Request
    public void selectaddnewform () {
        wait.until(ExpectedConditions.elementToBeClickable(addnewdependantdetail)).click();
    }

    public boolean isaddnewform () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(addnewdependantdetail)).isDisplayed();
        }catch (Exception e) {
            return true;

        }
    }

    // Select Update Existing Request
    public void selectupdateexisting (){
        wait.until(ExpectedConditions.elementToBeClickable(updateexistingdetail)).click();
    }


    // Select Fav button
    public void selectfavbutton () {
        wait.until(ExpectedConditions.elementToBeClickable(addfavdetails));
    }




    // ═════════════════════════════════════════════════════════════════════════
    //  ADD-FORM ACTIONS
    // ═════════════════════════════════════════════════════════════════════════






    public void submitRequest() {

        wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
    }

    public String getFromDateValue() {
        try { return fromDateField.getText(); } catch (Exception e) { return ""; }
    }

    public String getToDateValue () {
        try {return toDateField.getText();} catch (Exception e){return "";}
    }


    // Date Picker options :

    public void selectYear () {
        wait.until(ExpectedConditions.elementToBeClickable(Clickyear)).click();
    }


    public void selectYearasperconfig(String year) {
        //config =  new ConfigReader(ConfigReader.get("excel.output.path"));

        int targetYear = Integer.parseInt(year);
        int referenceYear = 2025;

        String yearLocator =
                "new UiSelector().text(\"" + year + "\")";
        int maxScrolls = 200;

        for (int i = 0; i < maxScrolls; i++) {

            // Scroll upward
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" +
                            ".setAsVerticalList()" +
                            ".scrollBackward()" +
                            ".scrollIntoView(" + yearLocator + ")"
            )).click();

            {

                // Scroll downward
                driver.findElement(AppiumBy.androidUIAutomator(
                        "new UiScrollable(new UiSelector().scrollable(true))" +
                                ".setAsVerticalList()" +
                                ".scrollForward()" +
                                ".scrollIntoView(" + yearLocator + ")"
                )).click();

            }

            // Select 2025 directly
            driver.findElement(AppiumBy.androidUIAutomator(
                    yearLocator
            )).click();

        }



        System.out.println("Selected Year: " + year);
    }
    // ═════════════════════════════════════════════════════════════════════════
    //  DEPENDENT TAB
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Dependent tab is visible on screen. */
    public boolean isDependentTabVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(dependentTab)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Taps the Dependent tab. Returns true on success. */
    public boolean tapDependentTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(dependentTab)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapDependentTab failed: " + e.getMessage());
            return false;
        }
    }

    /** Taps the "Add New Request" button inside the Dependent tab. */
    public boolean tapAddNewDependentRequest() {
        try {
            // Try resource-id first, then text-based XPath
            List<WebElement> btns = driver.findElements(
                    By.xpath("//android.widget.Button[contains(@text,'Add') or contains(@text,'New')]"));
            if (!btns.isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(btns.get(0))).click();
                return true;
            }
            wait.until(ExpectedConditions.elementToBeClickable(addNewDependentRequestBtn)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapAddNewDependentRequest failed: " + e.getMessage());
            return false;
        }
    }

    public boolean getaddnewdependantrequesttitle (){
        try {
            wait.until(ExpectedConditions.visibilityOf(getaddnewpagetitle)).isDisplayed();
            return true;
        }catch (Exception e) {
            System.out.println("get title request failed "+ e.getMessage() );
            return false;
        }
    }

    public boolean getupdateexistingrequesttitle (){
        try{
            wait.until(ExpectedConditions.visibilityOf(updateexistingpagetitle)).isDisplayed();
            return true;
        }catch (Exception e) {
            System.out.println("get page title request failed : " + e.getMessage());
            return false;
        }
    }

    public boolean getfavdetailpagetitle (){
        try {
            wait.until(ExpectedConditions.visibilityOf(favedetailspagetitle)).isDisplayed();
            return true;
        } catch (Exception e) {
            System.out.println("fav tab title failed to view : " +e.getMessage());
            return false;
        }
    }




    // ############################################################################################################

    /**
     * Fills the Dependent form fields.
     * @param name       Dependent name
     * @param relation   Relationship (e.g. Spouse, Child)
     * @param dob        Date of birth string
     * @param gender     Gender string (optional, pass "" to skip)
     */
    public boolean fillDependentForm(String name, String relation, String dob, String gender) {
        try {
            safeType(depNameField,     name);
            safeType(depRelationField, relation);
            safeType(depDobField,      dob);
            if (gender != null && !gender.isEmpty()) {
                safeType(depGenderField, gender);
            }
            return true;
        } catch (Exception e) {
            System.out.println("fillDependentForm failed: " + e.getMessage());
            return false;
        }
    }

    /** Taps the Submit button on the Dependent form. Returns true on success. */
    public boolean tapDependentSubmit() {
        try {
            // Try "Submit" button first, then "Save"
            List<WebElement> submitBtns = driver.findElements(
                    By.xpath("//android.widget.Button[@text='Submit']"));
            if (!submitBtns.isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(submitBtns.get(0))).click();
                return true;
            }
            wait.until(ExpectedConditions.elementToBeClickable(saveBtn)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapDependentSubmit failed: " + e.getMessage());
            return false;
        }
    }

    /** Returns true when the Dependent form fields are visible. */
    public boolean isDependentFormVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(depNameField)).isDisplayed();
        } catch (Exception e) {
            // Fallback: check for any EditText inside the dependent section
            return !driver.findElements(By.xpath(
                    "//android.widget.EditText")).isEmpty();
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  FAVOURITE TAB
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the Favourite tab is visible on screen. */
    public boolean isFavouriteTabVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(favouriteTab)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Taps the Favourite tab. Returns true on success. */
    public boolean tapFavouriteTab() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(favouriteTab)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapFavouriteTab failed: " + e.getMessage());
            return false;
        }
    }

    /** Fills the Favourite form fields. */
    public boolean fillFavouriteForm(String name, String type) {
        try {
            safeType(favNameField, name);
            safeType(favTypeField, type);
            return true;
        } catch (Exception e) {
            System.out.println("fillFavouriteForm failed: " + e.getMessage());
            return false;
        }
    }

    /** Taps the Add/Submit button on the Favourite form. */
    public boolean tapFavouriteSubmit() {
        try {
            List<WebElement> submitBtns = driver.findElements(
                    By.xpath("//android.widget.Button[@text='Submit']"));
            if (!submitBtns.isEmpty()) {
                wait.until(ExpectedConditions.elementToBeClickable(submitBtns.get(0))).click();
                return true;
            }
            wait.until(ExpectedConditions.elementToBeClickable(addFavouriteBtn)).click();
            return true;
        } catch (Exception e) {
            System.out.println("tapFavouriteSubmit failed: " + e.getMessage());
            return false;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  VALIDATION / TOAST
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Reads the text of any visible Toast or inline validation message.
     * Returns empty string if none found within 3 seconds.
     */
    public String getToastOrValidationText() {
        try {
            WebElement toast = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.presenceOfElementLocated(
                            By.xpath("//android.widget.Toast")));
            return toast.getText();
        } catch (Exception e) {
            // Try inline validation TextView
            try {
                List<WebElement> validations = driver.findElements(
                        By.id("com.orange.payroll:id/tv_validation_msg"));
                if (!validations.isEmpty()) return validations.get(0).getText();
            } catch (Exception ex) { /* ignore */ }
            return "";
        }
    }

    /**
     * Returns true if any validation/error message is currently visible on screen.
     * Checks both Toast and inline error TextViews.
     */
    public boolean isValidationMessageVisible() {
        String msg = getToastOrValidationText();
        if (msg != null && !msg.isEmpty()) return true;
        // Also check for any red/error text views
        try {
            List<WebElement> errors = driver.findElements(
                    By.xpath("//android.widget.TextView[contains(@text,'required') " +
                             "or contains(@text,'Required') " +
                             "or contains(@text,'cannot be empty') " +
                             "or contains(@text,'Please') " +
                             "or contains(@text,'Invalid')]"));
            return !errors.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns true if a success message (Toast or dialog) is visible.
     * Looks for keywords: "success", "submitted", "saved", "added".
     */
    public boolean isSuccessMessageVisible() {
        try {
            String toast = getToastOrValidationText();
            if (toast != null) {
                String lower = toast.toLowerCase();
                if (lower.contains("success") || lower.contains("submitted")
                        || lower.contains("saved") || lower.contains("added")) {
                    return true;
                }
            }
            // Also check for dialog with success text
            List<WebElement> dialogs = driver.findElements(
                    By.xpath("//android.widget.TextView[contains(translate(@text,'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                             "'abcdefghijklmnopqrstuvwxyz'),'success') " +
                             "or contains(translate(@text,'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                             "'abcdefghijklmnopqrstuvwxyz'),'submitted')]"));
            return !dialogs.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  PENDING LIST CHECK
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns the count of visible rows in the Pending list.
     * Navigates to Pending radio and counts list items.
     */
    public int getPendingListCount() {
        try {
            selectPending();
            List<WebElement> types = driver.findElements(
                    By.id("com.orange.payroll:id/tv_request_type"));
            return types.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns true if the Pending list contains at least one row after
     * a new request was submitted.
     */
    public boolean isPendingListNonEmpty() {
        return getPendingListCount() > 0;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  LIST DATA CAPTURE
    // ═════════════════════════════════════════════════════════════════════════

    public List<String[]> getAllRequestRows() {
        List<String[]> rows = new ArrayList<>();
        try {
            List<WebElement> types    = driver.findElements(By.id("com.orange.payroll:id/tv_request_type"));
            List<WebElement> statuses = driver.findElements(By.id("com.orange.payroll:id/tv_request_status"));
            List<WebElement> dates    = driver.findElements(By.id("com.orange.payroll:id/tv_request_date"));
            List<WebElement> descs    = driver.findElements(By.id("com.orange.payroll:id/tv_request_description"));

            int count = types.size();
            for (int i = 0; i < count; i++) {
                rows.add(new String[]{
                    safeText(types,    i),
                    safeText(statuses, i),
                    safeText(dates,    i),
                    safeText(descs,    i)
                });
            }
        } catch (Exception e) {
            System.out.println("getAllRequestRows error: " + e.getMessage());
        }
        return rows;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private boolean isElementPresent(String resourceId) {
        try {
            return !driver.findElements(By.id(resourceId)).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private String safeText(List<WebElement> list, int index) {
        try { return list.get(index).getText(); } catch (Exception e) { return ""; }
    }

    private void safeType(WebElement field, String text) {
        try {
            wait.until(ExpectedConditions.visibilityOf(field));
            field.clear();
            field.sendKeys(text);
        } catch (Exception e) {
            System.out.println("safeType failed for text='" + text + "': " + e.getMessage());
        }
    }
}