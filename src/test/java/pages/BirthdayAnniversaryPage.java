package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * BirthdayAnniversaryPage – Page Object for Birthday & Anniversary module.
 */
public class BirthdayAnniversaryPage  {

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    // -----------------------------------------------------------------------
    // Locators
    // -----------------------------------------------------------------------

    @FindBy(xpath = "//android.widget.TextView[@text='Birthday & Anniversary']")
    public WebElement pageTitle;

    @FindBy(id = "com.orange.payroll:id/refreshImgView")
    public WebElement refreshBtn;

    // Tab selectors
    @FindBy(xpath = "//android.widget.TextView[@text='Birthday']")
    public WebElement birthdayTab;

    @FindBy(xpath = "//android.widget.TextView[@text='Anniversary']")
    public WebElement anniversaryTab;

    // Birthday list
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_emp_name']")
    public List<WebElement> employeeNames;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_emp_dob']")
    public List<WebElement> employeeDOBs;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_emp_department']")
    public List<WebElement> employeeDepartments;

    // Anniversary list
    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_anniversary_date']")
    public List<WebElement> anniversaryDates;

    @FindBy(xpath = "//android.widget.TextView[@resource-id='com.orange.payroll:id/tv_years_completed']")
    public List<WebElement> yearsCompleted;


    //========================================================
    // Birthday card Visibility locators 
    //========================================================
    @FindBy(id="com.orange.payroll:id/sectionHeader")
    public WebElement birthdayCardHeader;
    
    @FindBy(id = "com.orange.payroll:id/textViewUserName")
    public WebElement birthdayEmployeeName;

    @FindBy(id = "com.orange.payroll:id/textViewDesignation")
    public WebElement birthdayDesignation;

    @FindBy(id = "com.orange.payroll:id/textViewBirthDate")
    public WebElement birthdayDate;

    @FindBy(id = "com.orange.payroll:id/textViewBranchName")
    public WebElement birthdayBranch;

    @FindBy(id = "com.orange.payroll:id/likeUnlikeview")
    public WebElement likeButton;

    @FindBy(id = "com.orange.payroll:id/likeOption")
    public WebElement likeOption;

    @FindBy(id = "com.orange.payroll:id/likeCountTxt")
    public WebElement likeCount;

    @FindBy(id = "com.orange.payroll:id/commentArea")
    public WebElement commentButton;

    @FindBy(id = "com.orange.payroll:id/cmntOption")
    public WebElement commentOption;

    @FindBy(id = "com.orange.payroll:id/commentTxtView")
    public WebElement commentText;

    @FindBy(id = "com.orange.payroll:id/deleteImg")
    public WebElement deleteComment;

    @FindBy(id = "android:id/button1")
    public WebElement deleteCommentConfirmation;





    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    public WebElement navigateUpButton;

    private static final By EVENT_DETAILS_TITLE =
            By.xpath("//*[@text='Event Details' or @content-desc='Event Details']");
    private static final By COMMENT_INPUT =
            By.xpath("//android.widget.EditText | //*[@text='Write a comment' or @content-desc='Write a comment']");
    private static final By SEND_BUTTON =
            By.xpath("//android.widget.ImageView[@resource-id=\"com.orange.payroll:id/sendCommentImg\"]");

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public BirthdayAnniversaryPage(AndroidDriver driver) {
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

    public void switchToBirthday() {
        wait.until(ExpectedConditions.elementToBeClickable(birthdayTab)).click();
    }

    public void switchToAnniversary() {
        wait.until(ExpectedConditions.elementToBeClickable(anniversaryTab)).click();
    }

    public int getBirthdayCount() {
        return employeeNames.size();
    }

    public boolean isBirthdaycardVisible (){
        try {
            return wait.until(ExpectedConditions.visibilityOf(birthdayCardHeader)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public String getBirthdayEmployeeName() {
        return wait.until(ExpectedConditions.visibilityOf(birthdayEmployeeName)).getText();
    }

    public String getBirthdayDesignation() {
        return wait.until(ExpectedConditions.visibilityOf(birthdayDesignation)).getText();
    }

    public String getBirthdayDate() {
        return wait.until(ExpectedConditions.visibilityOf(birthdayDate)).getText();
    }

    public String getBirthdayBranch() {
        return wait.until(ExpectedConditions.visibilityOf(birthdayBranch)).getText();
    }

    public void clickLike() {
        wait.until(ExpectedConditions.elementToBeClickable(likeButton)).click();
    }

    public boolean isLiked(int previousCount) {
        try {
            wait.until(ExpectedConditions.textToBePresentInElement(
                    likeCount, String.valueOf(previousCount + 1)
            ));

            int currentCount = Integer.parseInt(likeCount.getText().trim());

            return currentCount == previousCount + 1;

        } catch (Exception e) {
            return false;
        }
    }

    public boolean isCommentVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(commentButton)).isDisplayed()
                    && wait.until(ExpectedConditions.visibilityOf(commentOption)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickComment() {
        wait.until(ExpectedConditions.elementToBeClickable(commentButton)).click();
    }

    public boolean isEventDetailsVisible() {
        try {
            return !driver.findElements(EVENT_DETAILS_TITLE).isEmpty()
                    && driver.findElements(EVENT_DETAILS_TITLE).get(0).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void enterComment(String comment) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(COMMENT_INPUT));
        input.clear();
        input.sendKeys(comment);
    }

    public void clickSend() {
        wait.until(ExpectedConditions.elementToBeClickable(SEND_BUTTON)).click();
    }

    public boolean isCommentSubmitted(String expectedComment) {
        try {
            String actualComment = wait.until(ExpectedConditions.visibilityOf(commentText)).getText().trim();

            return actualComment.equals(expectedComment.trim());

        } catch (Exception e) {
            return false;
        }
    }

    public void deleteenteredComment () {
        wait.until(ExpectedConditions.elementToBeClickable(deleteComment)).click();
        wait.until(ExpectedConditions.elementToBeClickable(deleteCommentConfirmation)).click();
    }

    public void navigateUp() {
        wait.until(ExpectedConditions.elementToBeClickable(navigateUpButton)).click();
    }

    public boolean isNavigationSuccessful() {
        return isBirthdaycardVisible() || isPageVisible();
    }

    public boolean isLogoutSuccessful() {
        try {
            String pageSource = driver.getPageSource();
            String lowerSource = pageSource.toLowerCase();
            return lowerSource.contains("login")
                    || lowerSource.contains("username")
                    || lowerSource.contains("sign in");
        } catch (Exception e) {
            return false;
        }
    }

}
