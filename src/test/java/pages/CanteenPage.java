package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * CanteenPage – Page Object for the Canteen module.
 */
public class CanteenPage {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Locators
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@text='Canteen']")
    public WebElement pageTitle;

    @FindBy(xpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='--Select Canteen--']")
    public WebElement canteendropdown;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refreshBtn;

    // Menu items
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_canteen_item_name']")
    public List<WebElement> menuItemNames;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_canteen_item_price']")
    public List<WebElement> menuItemPrices;

    // Order form
    @FindBy(id = "com.orange.payroll:id/et_canteen_quantity")
    public WebElement quantityField;

    @FindBy(id = "com.orange.payroll:id/btn_canteen_order")
    public WebElement orderBtn;


    // Order history
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_order_date']")
    public List<WebElement> orderDates;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_order_total']")
    public List<WebElement> orderTotals;


    // Canteen Record panel locators
    @FindBy(id = "com.orange.payroll:id/addTicketImgView")
    public WebElement addbtn;


    @FindBy(id = "com.orange.payroll:id/textviewFromDate_can")
    public WebElement Fromdatedropdown;

    @FindBy(id = "com.orange.payroll:id/textviewToDate_can")
    public WebElement Todatedropdown;

    @FindBy(id = "com.orange.payroll:id/buttonChange_can")
    public WebElement Applybtn;

    @FindBy (xpath = "//android.widget.FrameLayout[@resource-id=\"com.orange.payroll:id/container\"]/android.widget.RelativeLayout/android.widget.LinearLayout")
    public WebElement pagedata;

    //==================================
    //   canteen application form
    //==================================
    @FindBy(id = "com.orange.payroll:id/tv_ApplicationNo")
    public WebElement Applicationnum;


    @FindBy(id = "com.orange.payroll:id/tv_app_date")
    public WebElement txtApplicationDate;

    // Application Type
    @FindBy(id = "com.orange.payroll:id/sp_Application_type")
    public WebElement ApplicationTypedropdown;

    // Canteen Name
    @FindBy(id = "com.orange.payroll:id/sp_Canteen_name")
    public WebElement canteenNamedropdown;

    // Employee Name
    @FindBy(id = "com.orange.payroll:id/tv_employee_name")
    public WebElement EmployeeNametxt;

    // Food
    @FindBy(id = "com.orange.payroll:id/sp_food")
    public WebElement Fooddropdown;

    // Duration
    @FindBy(id = "com.orange.payroll:id/sp_duration")
    public WebElement Durationdropdown;

    // Time
    @FindBy(id = "com.orange.payroll:id/et_From_time")
    public WebElement FromTimetxt;

    @FindBy(id = "com.orange.payroll:id/et_To_time")
    public WebElement ToTimetxt;

    // Description
    @FindBy(id = "com.orange.payroll:id/et_description")
    public WebElement Descriptiontxt;

    // Buttons
    @FindBy(id = "com.orange.payroll:id/clear_btn")
    public WebElement Clearbtn;

    @FindBy(id = "com.orange.payroll:id/submit_btn")
    public WebElement btnSubmitbtn;



    // Datepicker locators //
    @FindBy (id = "android:id/button1")
    public WebElement Datepickerokbtn;

    @FindBy(id = "android:id/button2")
    public WebElement Datepickercancelbtn;

    @FindBy (id = "android:id/date_picker_header_year")
    public WebElement Datepickerselectyear;

    @FindBy (id = "android:id/next")
    public WebElement DatepickerselectMonthnext;

    @FindBy (id = "android:id/prev")
    public WebElement datepickerselectMonthprev;


    // Application information locators from Record panel
    @FindBy (id ="com.orange.payroll:id/tv_appNO")
    public WebElement RecordapplicationNO;

    @FindBy (id ="com.orange.payroll:id/tv_appDate")
    public WebElement RecordapplicationDate;

    @FindBy (id="com.orange.payroll:id/tv_application_by")
    public WebElement RecordapplicationBy;

    @FindBy (id ="com.orange.payroll:id/tv_food_name")
    public WebElement RecordapplicationFoodName;

    @FindBy (id ="com.orange.payroll:id/tv_duration")
    public WebElement Recordapplicationduration;

    @FindBy (id = "com.orange.payroll:id/tv_canteen_name")
    public WebElement Recordapplicationcanteenname;

    @FindBy (id ="com.orange.payroll:id/tv_application_type")
    public WebElement Recordapplicationtype;

    @FindBy (xpath ="//android.widget.FrameLayout[@resource-id=\"com.orange.payroll:id/cardview\"]/android.widget.RelativeLayout/android.widget.ImageView")
    public WebElement NavgatetoRecordView;

    @FindBy (id= "android:id/message")
    public WebElement loadermessage;





















    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public CanteenPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // -----------------------------------------------------------------------
    // Actions
    // -----------------------------------------------------------------------

    public boolean isPageVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(pageTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void Clickonaddbtn (){

        wait.until(ExpectedConditions.elementToBeClickable(addbtn)).click();
        WaitUtils.sleep(2000);
    }

    public void clickonFromDate () {
        wait.until(ExpectedConditions.elementToBeClickable(Fromdatedropdown)).click();
    }

    public void clickonToDat () {
        wait.until(ExpectedConditions.elementToBeClickable(Todatedropdown)).click();
    }

    public void ClickApplybtn () {
        wait.until(ExpectedConditions.elementToBeClickable(Applybtn)).click();
    }

    public boolean isNoDataAvailable() {
        try {
            String status = pagedata.getText();
            return status.equalsIgnoreCase("No Data Available");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isElementDisplayed(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // Application Form methods //


    // Applcation Number
    public String getApplicationNumber() {
        return Applicationnum.getText();
    }

    public String getApplicationDate() {
        return txtApplicationDate.getText();
    }

    public String getEmployeeName() {
        return EmployeeNametxt.getText();
    }

    public void selectSpinnerValue(WebElement spinner, String value) {

        wait.until(ExpectedConditions.elementToBeClickable(spinner)).click();

        WebElement option = wait.until(ExpectedConditions.elementToBeClickable(AppiumBy.androidUIAutomator("new UiSelector().text(\"" + value + "\")")));

        option.click();
    }

    public void selectApplicationType(String value) {
        selectSpinnerValue(ApplicationTypedropdown, value);
    }

    public void selectCanteen(String value) {
        selectSpinnerValue(canteenNamedropdown, value);
    }

    public void selectFood(String value) {
        selectSpinnerValue(Fooddropdown, value);
    }

    public void selectDuration(String value) {
        selectSpinnerValue(Durationdropdown, value);
    }

    public String clickFromTime() {
       String Fromtimeshows = wait.until(ExpectedConditions.visibilityOf(FromTimetxt)).getText();
        return Fromtimeshows;
    }

    public String clickToTime() {
        String Totimeshows = wait.until(ExpectedConditions.visibilityOf(ToTimetxt)).getText();
        return Totimeshows;
    }

    public void enterDescription(String description) {
        Descriptiontxt.sendKeys(description);
    }

    public String getDescription() {
        return Descriptiontxt.getText();
    }

    public void clickClear() {
        wait.until(ExpectedConditions.elementToBeClickable(Clearbtn)).click();
    }

    public void clickSubmit() {
       wait.until(ExpectedConditions.elementToBeClickable(btnSubmitbtn)).click();
    }

    //===============================================
    //
    //==============================================

    // get application information from Record panel
    public String getapplicationNo () {
       String ApplicationNo= wait.until(ExpectedConditions.visibilityOf(RecordapplicationNO)).getText();
       return ApplicationNo;
    }

    // Get application Date from the Record panel
    public String getapplicationdate (){
        String ApplicationDate = wait.until(ExpectedConditions.visibilityOf(RecordapplicationDate)).getText();
        return ApplicationDate;
    }

    // Get Application By from the Record panel
    public String getapplicationBy (){
        String ApplicationBy = wait.until(ExpectedConditions.visibilityOf(RecordapplicationDate)).getText();
        return ApplicationBy;
    }

    //Get Application RecordapplicationFoodName from Record panel
    public String getapplicationFoodName() {
         String ApplicationFoodName = wait.until(ExpectedConditions.visibilityOf(RecordapplicationFoodName)).getText();
         return ApplicationFoodName;
    }
    // get Application duration from Record panel
    public String getapplicationduration () {
        String Applicationduration = wait.until(ExpectedConditions.visibilityOf(Recordapplicationduration)).getText();
        return Applicationduration;
    }

    public String getapplicationcanteenname () {
        String Applicationcanteenname = wait.until(ExpectedConditions.visibilityOf(Recordapplicationcanteenname)).getText();
        return Applicationcanteenname;
    }

    public String getapplicationType () {
        String ApplicationType = wait.until(ExpectedConditions.visibilityOf(Recordapplicationtype)).getText();
        return ApplicationType;
    }

    public void NavigatetoRecorddetails () {
        wait.until(ExpectedConditions.elementToBeClickable(NavgatetoRecordView)).click();
    }

    public boolean showingloader () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(loadermessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }














    // Click on the date from date and ok button visibility
    public boolean clickfromdateandokbuttonvisbility() {

        try {

            wait.until(ExpectedConditions.elementToBeClickable(Fromdatedropdown)).click();

            if (wait.until(ExpectedConditions.visibilityOf(Datepickerokbtn)).isDisplayed()) {

                wait.until(ExpectedConditions.elementToBeClickable(Datepickerokbtn)).click();

                return true;
            }

            return false;

        } catch (Exception e) {

            return false;
        }
    }

    public boolean clickTodateandokbuttonvisbility() {

        try {

            wait.until(ExpectedConditions.elementToBeClickable(Todatedropdown)).click();

            if (wait.until(ExpectedConditions.visibilityOf(Datepickerokbtn)).isDisplayed()) {

                wait.until(ExpectedConditions.elementToBeClickable(Datepickerokbtn)).click();

                return true;
            }

            return false;

        } catch (Exception e) {

            return false;
        }
    }




    //===========================================
    //       canteen Form application
    //===========================================
    // Application Number visisbilty and navigate back
    public boolean isApplicationNumvisible (){
        try {
            return wait.until(ExpectedConditions.visibilityOf(Applicationnum)).isDisplayed();

        } catch (Exception e){
            return false;

        }
    }

    // Application date visibility
    public boolean isApplicationDatevisible (){
        try {
            return wait.until(ExpectedConditions.visibilityOf(txtApplicationDate)).isDisplayed();
        } catch (Exception e){
            return false;
        }
    }

    // Applant name visibility on the application form


    public boolean isApplicantnamevisible (){
        try {
            return wait.until(ExpectedConditions.visibilityOf(txtApplicationDate)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isClearbuttonvisible (){
        try {
            return wait.until(ExpectedConditions.visibilityOf(Clearbtn)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean issubmittbuttonvisible () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(btnSubmitbtn)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
























    String canteenname;

    public void selectcanteenname() {
        wait.until(ExpectedConditions.elementToBeClickable(canteendropdown)).click();

        ExcelUtils.setExcelFile("TestData.xlsx", "Canteen");

        canteenname = ExcelUtils.getCellData(1, 1);


        System.out.println("Canteen Name : " + canteenname);
        // System.out.println("Salary Year: " + year);

        String canteennameXpath = "//android.widget.CheckedTextView[@resource-id=\"android:id/text1\"and@text='" + canteenname + "']";
        ////android.widget.CheckedTextView[@resource-id="android:id/text1"and@text="Canteen Device"]
        System.out.println("Generated xpath as fowllo of canteen : " + canteennameXpath);
        driver.findElement(By.xpath(canteennameXpath)).click();
        WaitUtils.sleep(2000);

    }



    // get the list of all the food values available in the dropdown
    public List<String> getAllFoodValues() {
        List<String> foodList = new ArrayList<>();

        wait.until(ExpectedConditions.elementToBeClickable(Fooddropdown)).click();

        WaitUtils.sleep(1000);

        List<WebElement> foodElements = driver.findElements(By.xpath("//android.widget.CheckedTextView[@resource-id='android:id/text1']"));

        for (WebElement element : foodElements) {

            String foodName = element.getText().trim();

            if (!foodName.isEmpty() && !foodName.equalsIgnoreCase("--Select Food--")) {

                foodList.add(foodName);
            }
        }

        System.out.println("Available Food List: " + foodList);

        return foodList;
    }

    // Capture food timing by clicking different foods

    public void captureAllFoodTimingss() {
        // Capture all food values initially
        //wait.until(ExpectedConditions.elementToBeClickable(Fooddropdown)).click();

        List<String> foodList = getAllFoodValues();

        int excelRow = 7;

        // Initially no food is selected
        String previousFoodXpath = null;

        for (int i = 1; i < foodList.size(); i++) {

            String foodName = foodList.get(i);

            // First iteration: dropdown is already open
            // Next iterations: click previous selected food to reopen dropdown
            if (previousFoodXpath != null) {

                WebElement previousFood = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(previousFoodXpath)));

                previousFood.click();
            }

            // Generate XPath for current food
            String foodXpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='" + foodName + "']";

            System.out.println("Selecting Food: " + foodName);
            System.out.println("Generated XPath: " + foodXpath);

            // Select current food
            WebElement food = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(foodXpath)));

            food.click();

            WaitUtils.sleep(1000);

            // Capture timings
            String fromTime = clickFromTime();
            String toTime = clickToTime();

            // Store in Excel
            ExcelUtils.setCellData(excelRow, 0, foodName);
            ExcelUtils.setCellData(excelRow, 1, fromTime);
            ExcelUtils.setCellData(excelRow, 2, toTime);

            excelRow++;

            // Store current food XPath for next iteration
            previousFoodXpath = foodXpath;
        }
    }


    // Select the Food based on the time inserted in the excel

    public void selectFoodBasedOnCurrentTime() {

        ExcelUtils.setExcelFile("TestData.xlsx", "Canteen");

        // Get current time from D8
        String currentTime = ExcelUtils.getCellData(7, 3).trim();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime selectedTime = LocalTime.parse(currentTime, formatter);

        System.out.println("Current Time: " + selectedTime);

        String matchingFood = null;

        // Read food timings from Excel rows 8 to 11
        for (int row = 7; row <= 10; row++) {

            String foodName = ExcelUtils.getCellData(row, 0).trim();
            String fromTime = ExcelUtils.getCellData(row, 1).trim();
            String toTime = ExcelUtils.getCellData(row, 2).trim();

            if (foodName.isEmpty() || fromTime.isEmpty() || toTime.isEmpty()) {
                continue;
            }

            LocalTime availableFrom = LocalTime.parse(fromTime, formatter);

            LocalTime availableTo = LocalTime.parse(toTime, formatter);

            boolean isAvailable;

            // Handle timings that cross midnight
            if (availableTo.isBefore(availableFrom)) {

                isAvailable = !selectedTime.isBefore(availableFrom) || selectedTime.isBefore(availableTo);

            } else {

                isAvailable = !selectedTime.isBefore(availableFrom) && selectedTime.isBefore(availableTo);
            }

            System.out.println(foodName + " : " + fromTime + " - " + toTime);

            if (isAvailable) {

                matchingFood = foodName;

                System.out.println("Matching Food Found: " + matchingFood);

                break;
            }
        }

        if (matchingFood == null) {
            throw new AssertionError("No Food available for current time: " + currentTime);
        }


        // Open Food dropdown
        wait.until(
                ExpectedConditions.elementToBeClickable(Fooddropdown)
        ).click();

        // Select matching Food
        String foodXpath =
                "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='"
                        + matchingFood + "']";

        WebElement foodElement = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath(foodXpath)
                )
        );

        foodElement.click();

        System.out.println("Successfully selected Food: " + matchingFood);
    }











    // ==========================================================================================================
    // get Application Date from excel and from locator //////////
    String Currentdate;
    public String getExpectedApplicationDateFromExcel() {

         // if want to take the value from the Test data excel sheet
        //ExcelUtils.setExcelFile("TestData.xlsx", "Canteen");
        //Currentdate = ExcelUtils.getCellData(7, 4).trim();

        // if want to get the date from the bydefault java funtion
        Currentdate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));


        System.out.println("Expected Application Date from Excel: " + Currentdate);

        return Currentdate;
    }

    public String getActualApplicationDate() {

        wait.until(ExpectedConditions.visibilityOf(txtApplicationDate));

        String actualDate = txtApplicationDate.getText();

        System.out.println("Actual Application Date from Application: " + actualDate);

        return actualDate.trim();
    }
        // compare both dates
    public boolean verifyApplicationDate() {

        String expectedDate = getExpectedApplicationDateFromExcel();

        String actualDate = getActualApplicationDate();

        return expectedDate.equalsIgnoreCase(actualDate);
    }

    // ==========================================================================================================

}
