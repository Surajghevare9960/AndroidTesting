package pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.Duration;
import java.util.List;

/**
 * SalaryPage – Page Object for the Salary / Payslip module.
 */

public class SalaryPage {


    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Locators
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@text='Salary']")
    public WebElement pageTitle;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refreshBtn;

    // Month / Year selector
    @FindBy(xpath = "//android.widget.LinearLayout[@resource-id='com.orange.payroll:id/linearDate']/android.widget.LinearLayout[1]//android.widget.TextView")
    public WebElement monthSelector;

    @FindBy(xpath = "//android.widget.LinearLayout[@resource-id='com.orange.payroll:id/linearDate']/android.widget.LinearLayout[2]//android.widget.TextView")
    public WebElement yearSelector;

    @FindBy(id = "com.orange.payroll:id/buttonChange")
    public WebElement applyBtn;

    // Salary components
    @FindBy(id = "com.orange.payroll:id/TextView_value_net")
    public WebElement netSalary;

    @FindBy(xpath = "//android.widget.TextView[@text=\"Net Salary\"]")
    public WebElement netsalarytext;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_salary_component_name']")
    public List<WebElement> componentNames;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_salary_component_amount']")
    public List<WebElement> componentAmounts;

    @FindBy(id = "com.orange.payroll:id/tv_gross_salary")
    public WebElement grossSalary;

    @FindBy(id = "com.orange.payroll:id/tv_total_deduction")
    public WebElement totalDeduction;

    @FindBy(id = "com.orange.payroll:id/tv_net_salary")
    public WebElement netSalaryLabel;

    // Download payslip
    @FindBy(id = "com.orange.payroll:id/imgvwDownload")
    public WebElement downloadBtn;


    @FindBy (xpath = "//android.widget.LinearLayout[@resource-id=\"com.orange.payroll:id/IV_viewSalary\"]/android.widget.ImageView")
    public WebElement Clickview;

    @FindBy (xpath = "//android.widget.LinearLayout[@resource-id=\"com.orange.payroll:id/downloadView\"]/android.widget.ImageView")
    public WebElement Clickdownload ;

    @FindBy (xpath = "//android.widget.TextView[@resource-id=\"android:id/message\"]")
    public WebElement getpopmessagetext;

    @FindBy (id = "android:id/button3")
    public WebElement Clickokbutton;



    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public SalaryPage(AndroidDriver driver) {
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

    public boolean isNetsalarytextVisible () {
        try {
            return wait.until(ExpectedConditions.visibilityOf(netsalarytext)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    // method for the view the slip
    public void ClickViewsalaryslip () {
        wait.until(ExpectedConditions.elementToBeClickable(Clickview)).click();
    }

    // method for the download the slip
    public void ClickDownloadslip() {
        wait.until(ExpectedConditions.elementToBeClickable(Clickdownload)).click();
    }


    // method to get text of the pop-up message when no record available
    public void popmessageonclickview () {
       String poptext = wait.until(ExpectedConditions.visibilityOf(getpopmessagetext)).getText();
       System.out.println(poptext);
    }

    public void clickokbtn () {
        wait.until(ExpectedConditions.elementToBeClickable(Clickokbutton)).click();
    }

    public String getNetSalary() {
        return wait.until(ExpectedConditions.visibilityOf(netSalary)).getText();
    }

    public String getGrossSalary() {
        try {
            return grossSalary.getText();
        } catch (Exception e) {
            return "N/A";
        }
    }

    public String getTotalDeduction() {
        try {
            return totalDeduction.getText();
        } catch (Exception e) {
            return "N/A";
        }
    }


    public void selectMonthYears(String month, String year) {
        wait.until(ExpectedConditions.elementToBeClickable(monthSelector)).click();
        // Month picker handled by caller (date picker dialog)
    }


    String month;


    @BeforeClass
    public void loadSalaryTestDatamonth() {

        ExcelUtils.setExcelFile(
                "TestData.xlsx",
                "Salary"
        );

        // Second row = index 1
        // First column = index 0
        month = ExcelUtils.getCellData(1, 0);

        // Second row, second column
        //year = ExcelUtils.getCellData(1, 1);

        System.out.println("Salary Month: " + month);
       // System.out.println("Salary Year: " + year);

        String monthXpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='" + month + "']";
        System.out.println("Generated xpath as fowllo of month : "+ monthXpath);

        driver.findElement(By.xpath(monthXpath)).click();
        WaitUtils.sleep(2000);
        /*String Yearxpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='"+year+"']";
        System.out.println("Generated xpath as fowllo of year : "+ Yearxpath);
        driver.findElement(By.xpath(Yearxpath)).click();*/

    }
    String year;

    public void loadsalaryTestDatayear (){
        ExcelUtils.setExcelFile(
                "TestData.xlsx",
                "Salary"
        );
        year = ExcelUtils.getCellData(1, 1);

        System.out.println("Salary Year: " + year);
        String Yearxpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1' and @text='"+year+"']";
        System.out.println("Generated xpath as fowllo of year : "+ Yearxpath);
        driver.findElement(By.xpath(Yearxpath)).click();
    }

    /*public void selectMonthfromlist(String month) {
        //String monthss = "January";

       // String monthXpath = "//android.widget.CheckedTextView[@resource-id='android:id/text1'' and @text='" + month + "']";
        //android.widget.CheckedTextView[@resource-id="android:id/text1" and @text="January"]
        String monthXpath = "new UiSelector().text(" + month + ")";
        System.out.println("xpath as fowllo"+ monthXpath);

        driver.findElement(AppiumBy.androidUIAutomator(monthXpath)).click();

        System.out.println(month + " clicked successfully");


        System.out.println(monthXpath);

        driver.findElement(AppiumBy.xpath(monthXpath)).click();

    }*/

    public void selectYear(String year) {

        String yearXpath = "//android.widget.TextView[@text='" + year + "']";

        driver.findElement(AppiumBy.xpath(yearXpath)).click();

    }



    public void selectMonthdrop(String month) {

        String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

        // Open Month selector
        wait.until(ExpectedConditions.elementToBeClickable(monthSelector)).click();

        // Iterate through month list
        for (String availableMonth : months) {

            String monthXpath = "//android.widget.TextView[@text='" + availableMonth + "']";

            List<WebElement> elements = driver.findElements(By.xpath(monthXpath));

            if (!elements.isEmpty() && elements.get(0).isDisplayed() && elements.get(0).isEnabled()) {

                elements.get(0).click();

                System.out.println("Clicked Month: " + availableMonth);

                break;
            }
        }

    }
    public void selectYeardrop (String year){
        String[] years ={"2020", "2021", "2022", "2023", "2024", "2025", "2026", "2027"};
        // Open Year selector
        wait.until(ExpectedConditions.elementToBeClickable(yearSelector)).click();

        // Iterate through year list
        for(String availableYear : years){
            String yearXpath = "//android.widget.TextView[@text='" + availableYear + "']";
            //android.widget.CheckedTextView[@resource-id="android:id/text1" and @text="2020"]
            List<WebElement> elements = driver.findElements(By.xpath(yearXpath));
            if(!elements.isEmpty() && elements.get(0).isDisplayed() && elements.get(0).isEnabled()){
                elements.get(0).click();
                System.out.println("Clicked Year : " + availableYear);
                break;
            }
        }

    }




    public void tapApply() {
        wait.until(ExpectedConditions.elementToBeClickable(applyBtn)).click();

    }

    public void tapDownload() {
        wait.until(ExpectedConditions.elementToBeClickable(downloadBtn)).click();
    }



   /* String month;
    String year;

    @BeforeClass
    public void loadSalaryTestData() {

        ExcelUtils.setExcelFile(
                "TestData.xlsx",
                "Salary"
        );

        // Second row = index 1
        // First column = index 0
        month = ExcelUtils.getCellData(1, 0);

        // Second row, second column
        year = ExcelUtils.getCellData(1, 1);

        System.out.println("Salary Month: " + month);
        System.out.println("Salary Year: " + year);
    }



    *//*public void filterSalaryDetails(
            String month, String year) {

        // Select Month
        selectMonth(month);

        // Select Year
        selectYear(year);

        // Click Apply button
        clickApplyButton();
    }*//*

*/
}
