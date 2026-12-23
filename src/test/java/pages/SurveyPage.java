package pages;

import Reusable_methods.Menu_drawer;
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

/** PageFactory locators and simple actions for Survey screens. */
public class SurveyPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final Menu_drawer menuDrawer;

    @FindBy(xpath = "//android.widget.TextView[@text='Survey']")
    public WebElement surveyPageTitle;
    @FindBy(id = "com.orange.payroll:id/surveyView")
    public List<WebElement> surveyCards;
    @FindBy(id = "com.orange.payroll:id/surveyTitleTxtView")
    public List<WebElement> surveyTitles;
    @FindBy(id = "com.orange.payroll:id/dateTxtView")
    public List<WebElement> validTillDates;

    @FindBy(xpath = "//android.widget.TextView[@text='Questions']")
    public WebElement questionsPageTitle;
    @FindBy(id = "com.orange.payroll:id/textViewFileName")
    public WebElement surveyExpiryText;
    @FindBy(className = "android.widget.CheckBox")
    public List<WebElement> checkBoxAnswers;
    @FindBy(className = "android.widget.RadioButton")
    public List<WebElement> radioAnswers;
    @FindBy(className = "android.widget.EditText")
    public List<WebElement> textAnswers;
    @FindBy(className = "android.widget.Spinner")
    public List<WebElement> dropdownAnswers;
    @FindBy(id = "com.orange.payroll:id/submitBtn")
    public WebElement submitSurveyButton;
    @FindBy(id = "android:id/message")
    public WebElement alertMessage;
    @FindBy(id = "android:id/button1")
    public WebElement alertOkButton;
    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    public WebElement navigateUpButton;

    public SurveyPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.menuDrawer = new Menu_drawer(driver);
        PageFactory.initElements(driver, this);
    }

    public void openSurveyList() {
        if (isQuestionsPageVisible()) {
            navigateBackToSurveyList();
        }
        menuDrawer.goToSurvey();
        wait.until(ExpectedConditions.visibilityOf(surveyPageTitle));
    }

    public boolean isSurveyPageVisible() {
        return isVisible(surveyPageTitle);
    }

    public int getSurveyCount() {
        return surveyCards.size();
    }

    public boolean isValidTillDateVisible() {
        return !validTillDates.isEmpty() && !validTillDates.get(0).getText().isBlank();
    }

    public String getFirstValidTillDate() {
        return validTillDates.get(0).getText();
    }

    public void openFirstSurvey() {
        wait.until(d -> !surveyCards.isEmpty());
        surveyCards.get(0).click();
        wait.until(ExpectedConditions.visibilityOf(questionsPageTitle));
    }

    public boolean isQuestionsPageVisible() {
        return isVisible(questionsPageTitle);
    }

    public void navigateBackToSurveyList() {
        wait.until(ExpectedConditions.elementToBeClickable(navigateUpButton)).click();
        wait.until(ExpectedConditions.visibilityOf(surveyPageTitle));
    }

    public void submitBlankSurvey() {
        wait.until(ExpectedConditions.elementToBeClickable(submitSurveyButton)).click();
    }

    public String getValidationMessage() {
        try {
            WebDriverWait snackbarWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            snackbarWait.pollingEvery(Duration.ofMillis(50));
            return snackbarWait.until(d -> {
                for (WebElement message : d.findElements(
                        By.id("com.orange.payroll:id/snackbar_text"))) {
                    if (message.isDisplayed()) {
                        String text = message.getText().trim();
                        if (!text.isEmpty()) return text;
                    }
                }
                return null;
            });
        } catch (Exception e) {
            try {
                return wait.until(ExpectedConditions.visibilityOf(alertMessage)).getText().trim();
            } catch (Exception ignored) {
                return "";
            }
        }
    }

    public boolean selectFirstCheckboxAnswer() {
        for (WebElement checkbox : checkBoxAnswers) {
            if (checkbox.isDisplayed() && checkbox.isEnabled() && !checkbox.isSelected()) {
                checkbox.click();
                try {
                    return new WebDriverWait(driver, Duration.ofSeconds(2))
                            .until(d -> checkbox.isSelected());
                } catch (Exception ignored) {
                    return checkbox.isSelected();
                }
            }
        }
        return false;
    }
    public void selectRadioAnswers() {
        // Keep the first pass before scrolling, then select the remaining visible choices.
        for (int index = 0; index < radioAnswers.size(); index += 2) {
            WebElement answer = radioAnswers.get(index);
            if (answer.isDisplayed() && answer.isEnabled() && !answer.isSelected()) answer.click();
        }

        try {
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().scrollable(true))" + ".scrollForward()"));
        } catch (Exception e) {
            // No scrollable survey content is fine when there are no further radio choices.
        }

        for (int index = 1; index < radioAnswers.size(); index += 2) {
            WebElement answer = radioAnswers.get(index);
            if (answer.isDisplayed() && answer.isEnabled() && !answer.isSelected()) {
                answer.click();
            }
        }
    }

    public void enterTextAnswer(String answer) {
        for (WebElement field : textAnswers) {
            if (field.isDisplayed() && field.isEnabled()) {
                field.clear();
                field.sendKeys(answer);
            }
        }
    }

    public void selectDropdownAnswers() {
        for (WebElement dropdown : dropdownAnswers) {
            if (!dropdown.isDisplayed() || !dropdown.isEnabled()) continue;
            dropdown.click();
            List<WebElement> options = driver.findElements(By.className("android.widget.CheckedTextView"));
            if (options.isEmpty()) {
                options = driver.findElements(By.xpath("//android.widget.ListView//android.widget.TextView"));
            }
            for (WebElement option : options) {
                if (option.isDisplayed() && option.isEnabled()) {
                    option.click();
                    break;
                }
            }
        }
    }

    public void answerAllQuestions() {
        selectFirstCheckboxAnswer();
        selectRadioAnswers();
        enterTextAnswer("I wanted to help and support the blood donation camp.");
        selectDropdownAnswers();
    }

    public void submitSurvey() {
        wait.until(ExpectedConditions.elementToBeClickable(submitSurveyButton)).click();
    }

    public String getSubmitMessage() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(alertMessage)).getText();
        } catch (Exception e) {
            List<WebElement> messages = driver.findElements(
                    By.xpath("//*[contains(translate(@text,'SUCCESS','success'),'success')]") );
            return messages.isEmpty() ? "" : messages.get(0).getText();
        }
    }

    public void clickMessageOk() {
        wait.until(ExpectedConditions.elementToBeClickable(alertOkButton)).click();
    }

    public boolean hasMessage(String message, String expectedText) {
        return message != null && message.toLowerCase().contains(expectedText.toLowerCase());
    }

    private boolean isVisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
