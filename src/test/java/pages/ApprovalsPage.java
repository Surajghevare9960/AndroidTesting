package pages;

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
import java.util.Set;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.remote.RemoteWebElement;
import io.appium.java_client.AppiumBy;

public class ApprovalsPage {

    AndroidDriver driver;
    WebDriverWait wait;

    // ── Toolbar ───────────────────────────────────────────────────────────────

    @FindBy(xpath = "//android.widget.TextView[@text='Approvals']")
    public WebElement ApprovalsTitle;

    // ── Approval Category Cards (DOM-confirmed resource-ids) ──────────────────

    @FindBy(id = "com.orange.payroll:id/llLeaveApproval")
    public WebElement leaveApprovals;

    @FindBy(id = "com.orange.payroll:id/regularizationApproval")
    public WebElement attendanceRegularization;

    @FindBy(id = "com.orange.payroll:id/llLeaveCancellationApproval")
    public WebElement leaveCancellation;

    @FindBy(id = "com.orange.payroll:id/compoffApproval")
    public WebElement compOffApproval;

    @FindBy(id = "com.orange.payroll:id/ticketApproval")
    public WebElement ticketApproval;

    @FindBy(id = "com.orange.payroll:id/claimApproval")
    public WebElement claimApproval;

    @FindBy(id = "com.orange.payroll:id/exitApproval")
    public WebElement exitApproval;

    @FindBy(id = "com.orange.payroll:id/travelApprovals")
    public WebElement travelApprovals;

    @FindBy(id = "com.orange.payroll:id/OptionalHolidayApprovals")
    public WebElement optionalHolidayApprovals;

    // ── Count TextViews (DOM-confirmed resource-ids) ──────────────────────────

    @FindBy(id = "com.orange.payroll:id/tv_leave_approval")
    public WebElement leaveApprovalsCount;

    @FindBy(id = "com.orange.payroll:id/tv_attendanceregularization")
    public WebElement attendanceRegularizationCount;

    @FindBy(id = "com.orange.payroll:id/tv_leave_cancleapproval")
    public WebElement leaveCancellationCount;

    @FindBy(id = "com.orange.payroll:id/tv_compoff_approval")
    public WebElement compOffApprovalCount;

    @FindBy(id = "com.orange.payroll:id/tv_ticket_approval")
    public WebElement ticketApprovalCount;

    @FindBy(id = "com.orange.payroll:id/tv_claim_approval")
    public WebElement claimApprovalCount;

    @FindBy(id = "com.orange.payroll:id/tv_exit_approval")
    public WebElement exitApprovalCount;

    @FindBy(id = "com.orange.payroll:id/tv_travel_approval")
    public WebElement travelApprovalCount;

    @FindBy(id = "com.orange.payroll:id/tv_OH_count")
    public WebElement optionalHolidayCount;

    // ── Detail Screen ─────────────────────────────────────────────────────────

    @FindBy(id = "com.orange.payroll:id/textViewNodata")
    public WebElement noDataLabel;

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc='Navigate up']")
    public WebElement navigateUpButton;

    // ── Constructor ───────────────────────────────────────────────────────────

    public ApprovalsPage(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  NAVIGATION
    // ═════════════════════════════════════════════════════════════════════════

    /** Returns true when the "Approvals" title is visible. */
    public boolean isApprovalsPageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(ApprovalsTitle)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns true when the detail screen title matches the given approval type name. */
    public boolean isDetailScreenDisplayed(String approvalTypeName) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//android.widget.TextView[@text='" + approvalTypeName + "']")))
                .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /** Returns true when "No Data Available" is shown on the detail screen. */
    public boolean isNoDataDisplayed() {
        return isElementPresent("com.orange.payroll:id/textViewNodata");
    }

    /** Clicks Navigate-up (back) on the detail screen. */
    public void clickNavigateUp() {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(navigateUpButton)).click();
        } catch (Exception e) {
            driver.navigate().back();
        }
    }

    /** Navigates back using Android back button. */
    public void clickBack() {
        driver.navigate().back();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  APPROVAL CATEGORY CARDS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns all 9 approval categories as a list of String[]:
     * [0]=cardResourceId, [1]=labelText, [2]=countResourceId, [3]=countValue, [4]=visible
     */
    public List<String[]> getAllApprovalCategories() {
        String[][] defs = {
            {"com.orange.payroll:id/llLeaveApproval",
             "Leave Approvals",
             "com.orange.payroll:id/tv_leave_approval"},
            {"com.orange.payroll:id/regularizationApproval",
             "Attendance Regularization Approvals",
             "com.orange.payroll:id/tv_attendanceregularization"},
            {"com.orange.payroll:id/llLeaveCancellationApproval",
             "Leave Cancellation Approvals",
             "com.orange.payroll:id/tv_leave_cancleapproval"},
            {"com.orange.payroll:id/compoffApproval",
             "Comp-Off Approvals",
             "com.orange.payroll:id/tv_compoff_approval"},
            {"com.orange.payroll:id/ticketApproval",
             "Ticket Approvals",
             "com.orange.payroll:id/tv_ticket_approval"},
            {"com.orange.payroll:id/claimApproval",
             "Claim Approvals",
             "com.orange.payroll:id/tv_claim_approval"},
            {"com.orange.payroll:id/exitApproval",
             "Exit Approvals",
             "com.orange.payroll:id/tv_exit_approval"},
            {"com.orange.payroll:id/travelApprovals",
             "Travel Approvals",
             "com.orange.payroll:id/tv_travel_approval"},
            {"com.orange.payroll:id/OptionalHolidayApprovals",
             "Optional Holiday Approvals",
             "com.orange.payroll:id/tv_OH_count"}
        };

        List<String[]> result = new ArrayList<>();
        for (String[] d : defs) {
            result.add(new String[]{
                d[0], d[1], d[2],
                getTextById(d[2]),
                String.valueOf(isElementPresent(d[0]))
            });
        }
        return result;
    }

    /** Clicks a specific approval category card by its resource-id. */
    public void clickApprovalCard(String cardResourceId) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(
                By.id(cardResourceId))).click();
        } catch (Exception e) {
            System.out.println("⚠️  Could not click card [" + cardResourceId + "]: "
                + e.getMessage());
        }
    }

    // ── Individual card click methods ─────────────────────────────────────────

    public void clickLeaveApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(leaveApprovals)).click();
    }

    public void clickRegularizationApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(attendanceRegularization)).click();
    }

    public void clickLeaveCancellationApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(leaveCancellation)).click();
    }

    public void clickCompOffApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(compOffApproval)).click();
    }

    public void clickTicketApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(ticketApproval)).click();
    }

    public void clickClaimApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(claimApproval)).click();
    }

    public void clickExitApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(exitApproval)).click();
    }

    public void clickTravelApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(travelApprovals)).click();
    }

    public void clickOptionalHolidayApprovals() {
        wait.until(ExpectedConditions.elementToBeClickable(optionalHolidayApprovals)).click();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  COUNT GETTERS
    // ═════════════════════════════════════════════════════════════════════════

    public String getLeaveApprovalCount()       { return getTextById("com.orange.payroll:id/tv_leave_approval"); }
    public String getRegularizationCount()      { return getTextById("com.orange.payroll:id/tv_attendanceregularization"); }
    public String getLeaveCancellationCount()   { return getTextById("com.orange.payroll:id/tv_leave_cancleapproval"); }
    public String getCompOffCount()             { return getTextById("com.orange.payroll:id/tv_compoff_approval"); }
    public String getTicketCount()              { return getTextById("com.orange.payroll:id/tv_ticket_approval"); }
    public String getClaimCount()               { return getTextById("com.orange.payroll:id/tv_claim_approval"); }
    public String getExitCount()                { return getTextById("com.orange.payroll:id/tv_exit_approval"); }
    public String getTravelCount()              { return getTextById("com.orange.payroll:id/tv_travel_approval"); }
    public String getOptionalHolidayCount()     { return getTextById("com.orange.payroll:id/tv_OH_count"); }

    // ═════════════════════════════════════════════════════════════════════════
    //  DETAIL SCREEN – APPLICATION LIST
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Returns the count of application rows in the detail RecyclerView.
     * Returns 0 when "No Data Available" is shown.
     */
    public int getApplicationRowCount() {
        if (isNoDataDisplayed()) return 0;
        try {
            return driver.findElements(By.xpath(
                "//androidx.recyclerview.widget.RecyclerView"
                + "/android.widget.LinearLayout")).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Returns the toolbar title text on the current screen.
     * Reads the first non-empty TextView inside the toolbar.
     */
    public String getCurrentScreenTitle() {
        try {
            List<WebElement> els = driver.findElements(
                By.xpath("//android.widget.LinearLayout[@resource-id='com.orange.payroll:id/tull']"
                    + "//android.widget.TextView"
                    + " | //androidx.appcompat.widget.Toolbar//android.widget.TextView"));
            for (WebElement el : els) {
                String t = el.getText().trim();
                if (!t.isEmpty()) return t;
            }
        } catch (Exception ignored) {}
        return "";
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  GENERIC HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    public boolean isElementPresent(String resourceId) {
        return !driver.findElements(By.id(resourceId)).isEmpty();
    }

    public boolean isElementClickable(String resourceId) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(
                By.id(resourceId))).isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    public String getTextById(String resourceId) {
        try {
            List<WebElement> els = driver.findElements(By.id(resourceId));
            return els.isEmpty() ? "" : els.get(0).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public String getTextSafe(WebElement element) {
        try {
            return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
        } catch (Exception e) {
            return "";
        }
    }

    public void scrollDown() {
        try {
            driver.executeScript("mobile: swipeGesture",
                com.google.common.collect.ImmutableMap.of(
                    "left", 100, "top", 600, "width", 800, "height", 400,
                    "direction", "up", "percent", 0.5));
        } catch (Exception e) {
            System.out.println("⚠️  scrollDown failed: " + e.getMessage());
        }
    }
    // To get Total application count by opening each approval record with scrolling the page
    public int getTotalApplicationCount() {

        Set<String> uniqueRecords = new HashSet<>();

        WebElement recycler = driver.findElement(
                AppiumBy.id("com.orange.payroll:id/recycleViewLeaveApproval")
        );

        boolean canScrollMore = true;
        int maxScrolls = 50;

        for (int scroll = 0; scroll < maxScrolls && canScrollMore; scroll++) {

            List<WebElement> containers = driver.findElements(
                    AppiumBy.id("com.orange.payroll:id/ticketListView")
            );

            for (WebElement container : containers) {

                String employee = container.findElement(
                        AppiumBy.id("com.orange.payroll:id/textViewUserName")
                ).getText();

                String fromDate = container.findElement(
                        AppiumBy.id("com.orange.payroll:id/textViewFromDate")
                ).getText();

                String toDate = container.findElement(
                        AppiumBy.id("com.orange.payroll:id/textViewToDate")
                ).getText();

                String key = employee + "|" + fromDate + "|" + toDate;

                uniqueRecords.add(key);
            }

            canScrollMore = (Boolean) ((JavascriptExecutor) driver)
                    .executeScript("mobile: scrollGesture", Map.of(
                            "elementId", ((RemoteWebElement) recycler).getId(),
                            "direction", "down",
                            "percent", 0.75
                    ));
        }

        return uniqueRecords.size();
    }

    // approval count matched or not
    public boolean isApprovalCountMatched(String cardCountText) {

        int cardCount = Integer.parseInt(cardCountText.trim());

        int actualRecordCount = getTotalApplicationCount();

        System.out.println("Card Count: " + cardCount);
        System.out.println("Actual Record Count: " + actualRecordCount);

        return cardCount == actualRecordCount;
    }
}