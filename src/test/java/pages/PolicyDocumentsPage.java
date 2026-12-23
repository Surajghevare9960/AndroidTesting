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
import java.util.Locale;
import java.util.List;

/** Page actions for the Files and Policy & Documents workflow. */
public class PolicyDocumentsPage {
    private static final String APP_ID = "com.orange.payroll:id/";
    private static final String ROW_ID = APP_ID + "childLayout";
    private static final String FILE_NAME_ID = APP_ID + "txtvwFileName";

    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final Menu_drawer menuDrawer;

    @FindBy(xpath = "//android.widget.TextView[@text='Files']")
    private WebElement filesTitle;
    @FindBy(id = "com.orange.payroll:id/addTicketImgView")
    private WebElement addButton;
    @FindBy(xpath = "//android.widget.TextView[@text='Upload Documents']")
    private WebElement uploadPageTitle;
    @FindBy(id = "com.orange.payroll:id/spnDocumentTypes")
    private WebElement documentTypeSpinner;
    @FindBy(id = "com.orange.payroll:id/btnBrowse")
    private WebElement browseButton;
    @FindBy(id = "com.orange.payroll:id/txtVwFileName")
    private WebElement selectedFileName;
    @FindBy(id = "com.orange.payroll:id/btnUpload")
    private WebElement uploadButton;
    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    private WebElement navigateUpButton;
    @FindBy(id = "com.orange.payroll:id/txtvwDocumentHeaderName")
    private WebElement myDocumentHeader;
    @FindBy(xpath = "//android.widget.TextView[@text='Document Viewer']")
    private WebElement documentViewerTitle;
    @FindBy(className = "android.webkit.WebView")
    private WebElement documentWebView;
    @FindBy(className = "android.widget.Image")
    private List<WebElement> documentImages;
    @FindBy(id = "android:id/title")
    private List<WebElement> overflowActions;

    public PolicyDocumentsPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.menuDrawer = new Menu_drawer(driver);
        PageFactory.initElements(driver, this);
    }

    public void openFilesPage() {
        if (isFilesPageVisibleNow()) return;
        if (isUploadPageVisibleNow() || isDocumentViewerVisibleNow()) {
            wait.until(ExpectedConditions.elementToBeClickable(navigateUpButton)).click();
            if (isFilesPageVisible()) return;
        }
        menuDrawer.goToPolicyDocuments();
        wait.until(ExpectedConditions.visibilityOf(filesTitle));
    }

    public boolean isFilesPageVisible() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(filesTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAddButtonVisible() {
        return isVisible(addButton);
    }

    public void openUploadForm() {
        openFilesPage();
        wait.until(ExpectedConditions.elementToBeClickable(addButton)).click();
        wait.until(ExpectedConditions.visibilityOf(uploadPageTitle));
    }

    public boolean isUploadButtonVisible() {
        return isVisible(uploadButton);
    }

    /** Selects the first real document type after the placeholder in the supplied spinner XML. */
    public String selectSecondDocumentType() {
        wait.until(ExpectedConditions.elementToBeClickable(documentTypeSpinner)).click();
        By educationCertificate = By.xpath(
                "//*[@resource-id='android:id/text1' and @text='EDUCATION CERTIFICATE']");
        wait.until(ExpectedConditions.elementToBeClickable(educationCertificate)).click();
        return wait.until(d -> {
            List<WebElement> selectedType = d.findElements(By.xpath(
                    "//android.widget.Spinner[@resource-id='com.orange.payroll:id/spnDocumentTypes']"
                            + "//android.widget.TextView[@resource-id='android:id/text1']"));
            if (!selectedType.isEmpty()) {
                String value = selectedType.get(0).getText().trim();
                return value.equalsIgnoreCase("EDUCATION CERTIFICATE") ? value : null;
            }
            return null;
        });
    }

    public void choosePhotoFromPicker() {
        wait.until(ExpectedConditions.elementToBeClickable(browseButton)).click();
        By imagePickerSource = By.xpath(
                "//*[@resource-id='android:id/text1' and @text='Images (Photo Picker)']");
        wait.until(ExpectedConditions.elementToBeClickable(imagePickerSource)).click();

        By firstPhoto = By.xpath("//android.view.View[starts-with(@content-desc,'Photo taken on')]");
        wait.until(ExpectedConditions.elementToBeClickable(firstPhoto)).click();
        By doneButton = By.xpath("//android.widget.Button[@text='Done']");
        wait.until(ExpectedConditions.elementToBeClickable(doneButton)).click();
        wait.until(d -> {
            String value = selectedFileName.getText().trim();
            return !value.isEmpty() && !value.equalsIgnoreCase("Browse File*") ? value : null;
        });
    }

    public String getSelectedFileName() {
        return selectedFileName.getText().trim();
    }

    /** Clicks UPLOAD and captures newly displayed feedback without requiring a fixed message. */
    public String clickUploadAndCaptureFeedback() {
        String pageBeforeClick = driver.getPageSource();
        wait.until(ExpectedConditions.elementToBeClickable(uploadButton)).click();
        WebDriverWait feedbackWait = new WebDriverWait(driver, Duration.ofSeconds(4));
        feedbackWait.pollingEvery(Duration.ofMillis(50));
        try {
            return feedbackWait.until(d -> findNewFeedback(pageBeforeClick));
        } catch (Exception e) {
            return "";
        }
    }

    public void dismissFeedbackIfPresent() {
        By okButton = By.id("android:id/button1");
        List<WebElement> buttons = driver.findElements(okButton);
        if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
            wait.until(ExpectedConditions.elementToBeClickable(okButton)).click();
        }
    }

    public boolean isRecordPanelVisible() {
        return isVisible(myDocumentHeader);
    }

    public boolean isUploadedRecordVisible(String fileName, String documentType) {
        openFilesPage();
        wait.until(ExpectedConditions.visibilityOf(myDocumentHeader));
        By uploadedRow = rowForFile(fileName);
        try {
            WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(uploadedRow));
            String actualType = row.findElement(By.id("com.orange.payroll:id/txtvwItemName")).getText().trim();
            String actualFile = row.findElement(By.id("com.orange.payroll:id/txtvwFileName")).getText().trim();
            return fileName.equals(actualFile) && documentType.equalsIgnoreCase(actualType);
        } catch (Exception e) {
            return false;
        }
    }

    public String getRecordFileName(String fileName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowForFile(fileName)))
                .findElement(By.id(FILE_NAME_ID)).getText().trim();
    }

    public String getRecordDocumentType(String fileName) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowForFile(fileName)))
                .findElement(By.id(APP_ID + "txtvwItemName")).getText().trim();
    }

    public void openViewForFile(String fileName) {
        openFilesPage();
        wait.until(ExpectedConditions.elementToBeClickable(moreButtonFor(fileName))).click();
        clickOverflowAction("View Doc");
        wait.until(ExpectedConditions.visibilityOf(documentViewerTitle));
    }

    public boolean isUploadedImageVisible() {
        try {
            wait.until(ExpectedConditions.visibilityOf(documentViewerTitle));
            wait.until(ExpectedConditions.visibilityOf(documentWebView));
            return documentImages.stream().anyMatch(WebElement::isDisplayed);
        } catch (Exception e) {
            return false;
        }
    }

    public String downloadFile(String fileName) {
        openFilesPage();
        wait.until(ExpectedConditions.elementToBeClickable(moreButtonFor(fileName))).click();
        String pageBeforeDownload = driver.getPageSource();
        clickOverflowAction("Download Doc");
        WebDriverWait feedbackWait = new WebDriverWait(driver, Duration.ofSeconds(5));
        feedbackWait.pollingEvery(Duration.ofMillis(50));
        try {
            return feedbackWait.until(d -> findNewFeedback(pageBeforeDownload));
        } catch (Exception e) {
            return "";
        }
    }

    public boolean logoutAndVerify() {
        return Reusable_methods.ExcelLoginData.logoutAndVerify(driver);
    }

    private WebElement moreButtonFor(String fileName) {
        return driver.findElement(rowForFile(fileName)
                .xpath(".//*[@resource-id='" + APP_ID + "imagemore']"));
    }

    private By rowForFile(String fileName) {
        return By.xpath("//android.widget.RelativeLayout[@resource-id='" + ROW_ID + "']"
                + "[.//*[@resource-id='" + FILE_NAME_ID + "' and @text='" + fileName + "']]");
    }

    private void clickOverflowAction(String action) {
        By actionLocator = By.xpath("//*[@resource-id='android:id/title' and @text='" + action + "']");
        wait.until(ExpectedConditions.elementToBeClickable(actionLocator)).click();
    }

    private String findNewFeedback(String pageBeforeClick) {
        for (WebElement element : driver.findElements(By.xpath("//*[@text]"))) {
            if (!element.isDisplayed()) continue;
            String text = element.getText().trim();
            if (text.isEmpty() || pageBeforeClick.contains("text=\"" + text + "\"")) continue;
            String lower = text.toLowerCase(Locale.ROOT);
            if (lower.contains("please") || lower.contains("select") || lower.contains("required")
                    || lower.contains("success") || lower.contains("uploaded") || lower.contains("upload")
                    || lower.contains("download") || lower.contains("saved")) {
                return text;
            }
        }
        return null;
    }

    private boolean isUploadPageVisibleNow() {
        return !driver.findElements(By.xpath("//android.widget.TextView[@text='Upload Documents']")).isEmpty();
    }

    private boolean isDocumentViewerVisibleNow() {
        return !driver.findElements(By.xpath("//android.widget.TextView[@text='Document Viewer']")).isEmpty();
    }

    private boolean isFilesPageVisibleNow() {
        return !driver.findElements(By.xpath("//android.widget.TextView[@text='Files']")).isEmpty();
    }

    private boolean isVisible(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
