package pages;

import Reusable_methods.Menu_drawer;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Paths;

/** PageFactory locators and simple actions for Ticket Application. */
public class TicketApplicationPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final Menu_drawer menuDrawer;

    @FindBy(xpath = "//android.widget.TextView[@text='Ticket Application']")
    public WebElement ticketApplicationTitle;
    @FindBy(id = "com.orange.payroll:id/addTicketImgView")
    public WebElement addTicketButton;

    @FindBy(xpath = "//android.widget.TextView[@text='Ticket Create']")
    public WebElement ticketCreateTitle;
    @FindBy(id = "com.orange.payroll:id/inputtxtvw_currentDateTime")
    public WebElement generatedDateTime;
    @FindBy(id = "com.orange.payroll:id/inputtxtvw_employee")
    public WebElement employeeInformation;
    @FindBy(id = "com.orange.payroll:id/spinnerTicketDepartment")
    public WebElement ticketAssigneeDropdown;
    @FindBy(id = "com.orange.payroll:id/spinnerTicketType")
    public WebElement ticketTypeDropdown;
    @FindBy(xpath = "//android.widget.Spinner[.//android.widget.TextView[contains(@text,'Send To')]]")
    public WebElement ticketSendToDropdown;
    @FindBy(id = "com.orange.payroll:id/edttxtTicketDesc")
    public WebElement ticketDescription;
    @FindBy(id = "com.orange.payroll:id/spinnerTicketPriority")
    public WebElement ticketPriorityDropdown;
    @FindBy(id = "com.orange.payroll:id/buttonSend")
    public WebElement submitButton;
    @FindBy(id = "android:id/message")
    public WebElement confirmationMessage;
    @FindBy(id = "android:id/button1")
    public WebElement confirmationOkButton;
    @FindBy(id = "android:id/text1")
    public List<WebElement> dropdownOptions;


    @FindBy (id = "com.orange.payroll:id/iv_delete_ticket")
    public WebElement Deleteticket;
    @FindBy (id = "com.orange.payroll:id/btnYes")
    public WebElement ConfirmdeleteYes;

    public TicketApplicationPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.menuDrawer = new Menu_drawer(driver);
        PageFactory.initElements(driver, this);
    }

    public void openTicketApplication() {
        menuDrawer.goToTicketApplication();
    }

    public void openCreatePage() {
        openTicketApplication();
        clickAddButton();
    }

    public boolean isTicketApplicationVisible() {
        return isVisible(ticketApplicationTitle);
    }

    public boolean isAddButtonVisible() {
        return isVisible(addTicketButton);
    }

    public void clickAddButton() {
        wait.until(ExpectedConditions.elementToBeClickable(addTicketButton)).click();
    }

    public boolean isTicketCreateVisible() {
        return isVisible(ticketCreateTitle);
    }

    public String getGeneratedDateTime() {
        return wait.until(ExpectedConditions.visibilityOf(generatedDateTime)).getText();
    }

    public boolean isEmployeeInformationVisible() {
        return isVisible(employeeInformation);
    }

    public List<String> getAssigneeOptions() {
        ticketAssigneeDropdown.click();
        wait.until(d -> !dropdownOptions.isEmpty());
        List<String> options = new ArrayList<>();
        for (WebElement option : dropdownOptions) {
            String text = option.getText().trim();
            if (option.isDisplayed() && !text.isBlank() && !text.startsWith("Select ")) {
                options.add(text);
            }
        }
        driver.navigate().back();
        return options;
    }

    public boolean isAssigneeDropdownVisible() {
        return isVisible(ticketAssigneeDropdown);
    }

    public boolean isTypeDropdownVisible() {
        return isVisible(ticketTypeDropdown);
    }

    public boolean isSendToDropdownVisible() {
        return isVisible(ticketSendToDropdown);
    }

    public boolean isPriorityDropdownVisible() {
        return isVisible(ticketPriorityDropdown);
    }

    public void selectFirstAssignee(String department) {
        ticketAssigneeDropdown.click();
        By departmentOption = By.xpath(
                "//android.widget.TextView[@resource-id='com.orange.payroll:id/departmentVTxtView' and @text='" + department + "']"
        );

        wait.until(ExpectedConditions.elementToBeClickable(departmentOption)).click();

        System.out.println("Selected Department: " + department);

    }



    public void selectAssignee(String assignee) {
        ticketAssigneeDropdown.click();
        wait.until(d -> !dropdownOptions.isEmpty());
        for (WebElement option : dropdownOptions) {
            if (option.getText().trim().equals(assignee)) {
                option.click();
                return;
            }
        }
        throw new IllegalArgumentException("Assignee option not found: " + assignee);
    }

    public void selectFirstType(String Type) {
        ticketTypeDropdown.click();
        By TypetOption = By.xpath(
                "//android.widget.TextView[@resource-id='com.orange.payroll:id/priorityVTxtView' and @text='" + Type + "']"
        );

        wait.until(ExpectedConditions.elementToBeClickable(TypetOption)).click();

        System.out.println("Selected Department: " + Type);
    }

    public void selectFirstSendTo(String sendTo) {
        ticketSendToDropdown.click();
        By SendtoOption = By.xpath(
                "//android.widget.TextView[@resource-id='com.orange.payroll:id/departmentVTxtView' and @text='" + sendTo + "']"
        );

        wait.until(ExpectedConditions.elementToBeClickable(SendtoOption)).click();

        System.out.println("Selected Department: " + sendTo);
    }

    public void selectFirstPriority(String priority) {
        ticketPriorityDropdown.click();
        By priorityOption = By.xpath(
                "//android.widget.TextView[@resource-id='com.orange.payroll:id/priorityVTxtView' and @text='" + priority + "']"
        );

        wait.until(ExpectedConditions.elementToBeClickable(priorityOption)).click();

        System.out.println("Selected Department: " + priority);
    }

    public void enterDescription(String description) {
        ticketDescription.clear();
        ticketDescription.sendKeys(description);
    }

    public String getDescription() {
        return ticketDescription.getText();
    }

    public void clickSubmit() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public void DeleteTicket () {
        wait.until(ExpectedConditions.elementToBeClickable(Deleteticket)).click();
        wait.until(ExpectedConditions.elementToBeClickable(ConfirmdeleteYes)).click();
    }

    public void submitFirstTicket() {
        openCreatePage();
        selectFirstAssignee("HR");
        selectFirstType("Letter Report");
        enterDescription("Ticket created by automation");
        selectFirstPriority("High");
        clickSubmit();
    }

    public boolean isSuccessMessage(String message) {
        String text = message.toLowerCase();
        return text.contains("success") || text.contains("submitted");
    }

    public String getTestDataPath() {
        return Paths.get(System.getProperty("user.dir"), "src", "test", "resources",
                "config", "TestData.xlsx").toString();
    }

    public String getConfirmationMessage() {
        return wait.until(ExpectedConditions.visibilityOf(confirmationMessage)).getText();
    }

    public void clickConfirmationOk() {
        wait.until(ExpectedConditions.elementToBeClickable(confirmationOkButton)).click();
    }

    private boolean isVisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
