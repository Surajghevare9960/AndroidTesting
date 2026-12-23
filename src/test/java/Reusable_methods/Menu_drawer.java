package Reusable_methods;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import utils.WaitUtils;

/**
 * Menu_drawer – Reusable navigation helper for the HRMS side-drawer menu.
 *
 * ALL locators are taken directly from the live DOM (page source / UI hierarchy).
 *
 * DOM-confirmed resource-ids for each menu item:
 *   nav_home           → Dashboard
 *   nav_field_visit    → Field Visit
 *   nav_geofence       → Clocking
 *   nav_attendancerecod→ Attendance
 *   nav_leaves         → Leaves
 *   nav_approvals      → Approvals
 *   nav_changerequest  → Change Request
 *   nav_travel         → Travel
 *   nav_salary         → Salary
 *   nav_Gallery        → Photo Gallery
 *   nav_grievance      → Grievance
 *   nav_Canteen        → Canteen
 *   (remaining items need scroll – navigated by CheckedTextView text)
 */
public class Menu_drawer {

    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private static final String DRAWER_ID = "com.orange.payroll:id/design_navigation_view";
    private static final String MENU_TEXT_ID = "com.orange.payroll:id/design_menu_item_text";
    private static final String BIRTHDAY_ANNIVERSARY_TEXT = "Birthday & Anniversary";

    // ── Hamburger button ────────────────────────────────────────────────────
    // content-desc changes between "Open" and "Close" depending on drawer state
    @FindBy(xpath = "//android.widget.ImageButton[@content-desc=\"Open navigation drawer\"]")
    public WebElement menuOpenBtn;

    // ── DOM-confirmed menu items (resource-id based) ─────────────────────────

    @FindBy(id = "com.orange.payroll:id/nav_home")
    public WebElement navDashboard;

    @FindBy(id = "com.orange.payroll:id/nav_field_visit")
    public WebElement navFieldVisit;

    @FindBy(id = "com.orange.payroll:id/nav_geofence")
    public WebElement navClocking;

    @FindBy(id = "com.orange.payroll:id/nav_attendancerecod")
    public WebElement navAttendance;

    @FindBy(id = "com.orange.payroll:id/nav_leaves")
    public WebElement navLeaves;

    @FindBy(id = "com.orange.payroll:id/nav_approvals")
    public WebElement navApprovals;

    @FindBy(id = "com.orange.payroll:id/nav_changerequest")
    public WebElement navChangeRequest;

    @FindBy(id = "com.orange.payroll:id/nav_travel")
    public WebElement navTravel;

    @FindBy(id = "com.orange.payroll:id/nav_salary")
    public WebElement navSalary;

    @FindBy(id = "com.orange.payroll:id/nav_Gallery")
    public WebElement navPhotoGallery;

    @FindBy(id = "com.orange.payroll:id/nav_grievance")
    public WebElement navGrievance;

    @FindBy(id = "com.orange.payroll:id/nav_Canteen")
    public WebElement navCanteen;

    @FindBy(xpath = "//android.widget.ImageButton[@content-desc=\"Navigate up\"]")
    public WebElement Navigateback;

    // ── Items below Canteen need scroll – located by CheckedTextView text ───
    // XPath pattern confirmed from DOM:
    //   //android.widget.CheckedTextView
    //     [@resource-id='com.orange.payroll:id/design_menu_item_text'
    //      and @text='<MenuText>']

    // ── Constructor ──────────────────────────────────────────────────────────

    public Menu_drawer(AndroidDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        PageFactory.initElements(driver, this);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  OPEN DRAWER
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Opens the navigation drawer.
     * Safe to call even if the drawer is already open – checks first.
     */
    public boolean clickMenu() {
        try {
            if (isDrawerOpen()) {
                return true;
            }

            By openButton = By.xpath("//android.widget.ImageButton[@content-desc='Open navigation drawer']");
            if (driver.findElements(openButton).isEmpty()) {
                // Some app states expose the same drawer control without its accessibility label.
                openButton = By.xpath("//*[@resource-id='com.orange.payroll:id/toolbar']//android.widget.ImageButton");
            }
            if (driver.findElements(openButton).isEmpty()) {
                throw new IllegalStateException("Navigation drawer open control was not found.");
            }

            wait.until(ExpectedConditions.elementToBeClickable(openButton)).click();
            wait.until(d -> isDrawerOpen());
            return true;
        } catch (Exception e) {
            IllegalStateException failure =
                    new IllegalStateException("Could not open the navigation drawer: " + e.getMessage(), e);
            System.err.println("⚠️ " + failure.getMessage());
            throw failure;
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DIRECT NAVIGATION METHODS  (resource-id based – fastest, most reliable)
    // ════════════════════════════════════════════════════════════════════════

    /** Dashboard */
    public void goToDashboard() {
        navigateToResourceId("nav_home", "Dashboard");
    }

    /** Field Visit */
    public void goToFieldVisit() {
        navigateToResourceId("nav_field_visit", "Field Visit");
    }

    /** Clocking (resource-id: nav_geofence) */
    public void goToClocking() {
        navigateToResourceId("nav_geofence", "Clocking");

    }

    /** Attendance (resource-id: nav_attendancerecod) */
    public void goToAttendance() {
        navigateToResourceId("nav_attendancerecod", "Attendance");
    }

    /** Leaves */
    public void goToLeaves() {
        navigateToResourceId("nav_leaves", "Leaves");
    }

    /** Approvals */
    public void goToApprovals() {
        navigateToResourceId("nav_approvals", "Approvals");
    }

    /** Change Request */
    public void goToChangeRequest() {
        navigateToResourceId("nav_changerequest", "Change Request");

    }

    /** Travel */
    public void goToTravel() {
        navigateToResourceId("nav_travel", "Travel");
    }

    /** Salary */
    public void goToSalary() {
        navigateToResourceId("nav_salary", "Salary");
    }


    /** Photo Gallery (resource-id: nav_Gallery) */
    public void goToPhotoGallery() {
        navigateToResourceId("nav_Gallery", "Photo Gallery");
    }

    /** Grievance */
    public void goToGrievance() {
        navigateToResourceId("nav_grievance", "Grievance");
    }

    /** Canteen */
    public void goToCanteen() {
        navigateToMenuText("Canteen");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SCROLL-BASED NAVIGATION  (items below Canteen – need scroll in drawer)
    //  Uses CheckedTextView with exact text from DOM
    // ════════════════════════════════════════════════════════════════════════

    /** CRM */
    public void goToCRM() {
        navigateToMenuText("CRM");
    }

    /** Birthday & Anniversary */
    public void goToBirthdayAnniversary() {
        if (!clickMenu()) {
            throw new IllegalStateException("Birthday & Anniversary navigation stopped because the drawer did not open.");
        }

        By drawerMenuItem = By.xpath(
                "//*[@resource-id='" + DRAWER_ID + "']" +
                "//*[@resource-id='" + MENU_TEXT_ID +
                "' and @text='" + BIRTHDAY_ANNIVERSARY_TEXT + "']");

        try {
            // Scope scrolling to the navigation drawer instead of any scrollable container on screen.
            driver.findElement(AppiumBy.androidUIAutomator(
                    "new UiScrollable(new UiSelector().resourceId(\"" + DRAWER_ID + "\"))" +
                            ".scrollIntoView(new UiSelector().resourceId(\"" + MENU_TEXT_ID +
                            "\").text(\"" + BIRTHDAY_ANNIVERSARY_TEXT + "\"))"));
            logVisibleMenuItems();

            WebElement birthdayAnniversaryMenu = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(drawerMenuItem));

            String actualText = birthdayAnniversaryMenu.getText();
            String actualResourceId = birthdayAnniversaryMenu.getAttribute("resource-id");
            String actualClass = birthdayAnniversaryMenu.getAttribute("class");
            System.out.println("Birthday & Anniversary resolved element: text='" + actualText +
                    "', resource-id='" + actualResourceId + "', class='" + actualClass +
                    "', bounds=" + birthdayAnniversaryMenu.getRect());

            if (!BIRTHDAY_ANNIVERSARY_TEXT.equals(actualText)
                    || !MENU_TEXT_ID.equals(actualResourceId)) {
                throw new IllegalStateException(
                        "Resolved drawer item did not match '" + BIRTHDAY_ANNIVERSARY_TEXT +
                                "' / " + MENU_TEXT_ID);
            }

            wait.until(ExpectedConditions.elementToBeClickable(birthdayAnniversaryMenu)).click();
        } catch (Exception e) {
            IllegalStateException failure = new IllegalStateException(
                    "Could not reliably navigate to Birthday & Anniversary: " + e.getMessage(), e);
            System.err.println("⚠️ " + failure.getMessage());
            throw failure;
        }
    }

    /**
     * Returns the app to a known dashboard state after a test. Drawer state is closed first,
     * then Android back is used only a bounded number of times to leave nested screens.
     */
    public void resetToKnownState() {
        try {
            if (!driver.findElements(By.id(DRAWER_ID)).isEmpty()) {
                driver.navigate().back();
                WaitUtils.sleep(300);
            }

            for (int i = 0; i < 3 && !isKnownDashboardState(); i++) {
                driver.navigate().back();
                WaitUtils.sleep(500);
            }

            if (!isKnownDashboardState()) {
                System.err.println("⚠️ Could not verify dashboard state after reset.");
            }
        } catch (Exception e) {
            System.err.println("⚠️ Reset to known state failed: " + e.getMessage());
        }
    }

    private boolean isKnownDashboardState() {
        return !driver.findElements(By.xpath(
                "//android.widget.TextView[@text='Dashboard']")).isEmpty()
                || !driver.findElements(By.id("com.orange.payroll:id/nav_home")).isEmpty();
    }

    private void logVisibleMenuItems() {
        try {
            Path debugDirectory = Path.of("target", "menu-debug");
            Files.createDirectories(debugDirectory);
            Files.writeString(debugDirectory.resolve("birthday-page-source.xml"),
                    driver.getPageSource(), StandardCharsets.UTF_8);

            File screenshot = driver.getScreenshotAs(OutputType.FILE);
            Files.copy(screenshot.toPath(), debugDirectory.resolve("birthday-before-click.png"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);

            java.util.List<WebElement> menuItems =
                    driver.findElements(By.xpath("//*[@resource-id='" + MENU_TEXT_ID + "']"));
            System.out.println("Visible drawer menu items:");
            java.util.List<WebElement> drawerMenuItems =
                    driver.findElements(By.xpath(
                            "//*[@resource-id='" + DRAWER_ID + "']" +
                                    "//*[@resource-id='" + MENU_TEXT_ID + "']"));
            for (WebElement item : menuItems) {
                if (item.isDisplayed()) {
                    boolean insideDrawer = drawerMenuItems.stream()
                            .anyMatch(drawerItem -> item.getText().equals(drawerItem.getText()));
                    System.out.println("  text='" + item.getText() +
                            "', bounds=" + item.getRect() +
                            ", inside drawer=" + insideDrawer);
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Menu diagnostics failed: " + e.getMessage());
        }
    }
    /** Holiday */
    public void goToHoliday() {
        navigateToMenuText("Holidays");
    }

    /** Ticket Application */
    public void goToTicketApplication() {
        navigateToMenuText("Ticket Application");
    }






    /** Survey */
    public void goToSurvey() {
        navigateToMenuText("Survey");
    }

    /** Policy & Documents */
    public void goToPolicyDocuments() {
        navigateToMenuText("Policy & Document");
    }

    /** Claim */
    public void goToClaim() {
        navigateToMenuText("Claim");
    }

    /** My Team Attendance */
    public void goToMyTeamAttendance() {
        navigateToMenuText("My Team Attendance");
    }

    /** Exit Application */
    public void goToExitApplication() {
        navigateToMenuText("Exit Application");
    }

    /** Settings */
    public void goToSettings() {
        navigateToMenuText("Settings");
    }

    /** My Profile (header area in drawer) */
    public void goToMyProfile() {
        clickMenu();
        // Profile pic in drawer header
        try {
            By profileInDrawer = By.xpath("//*[@resource-id='" + DRAWER_ID
                    + "']//*[@resource-id='com.orange.payroll:id/profilePic']");
            wait.until(ExpectedConditions.elementToBeClickable(profileInDrawer)).click();
        } catch (Exception e) {
            System.out.println("⚠️  My Profile click failed: " + e.getMessage());
        }
    }

    /** Sign Out */
    public void signOut() {
        try {
            navigateToMenuText("Signout");
        } catch (Exception signOutMissing) {
            navigateToMenuText("Logout");
        }
    }

    public void navigateup (){
        wait.until(ExpectedConditions.elementToBeClickable(Navigateback)).click();
    }

    /**
     * Full sign-out flow:
     *   1. Open drawer
     *   2. Click "Sign Out" menu item
     *   3. Confirm the "Are you sure you want to sign out?" popup → click Yes
     *
     * Popup Yes button XPath (confirmed from app):
     *   //android.widget.Button[@resource-id="android:id/button1"]
     *
     * Call this from @AfterSuite / tearDown() so every test class
     * signs out cleanly before driver.quit().
     */
    public void signOutAndConfirm() {
        System.out.println("🔒 Signing out...");

        // Step 1 – open drawer and click Sign Out
        clickMenu();

        //scrolling action
        // Scroll down to Sign Out
        driver.findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true))" +
                        ".scrollIntoView(new UiSelector()" +
                        ".text(\"Signout\"))"
        ));



        boolean clicked = clickByMenuText("Signout");
        if (!clicked) {
            // Some builds label it "Logout"
            clicked = clickByMenuText("Logout");
        }

        if (!clicked) {
            System.out.println("⚠️  Sign Out menu item not found – skipping sign-out.");
            return;
        }

        // Step 2 – wait for the confirmation popup and click Yes (button1)
        By yesBtn = By.xpath("//android.widget.Button[@resource-id=\"com.orange.payroll:id/btnYes\"]");
        try {
            wait.until(ExpectedConditions.elementToBeClickable(yesBtn)).click();
            System.out.println("✅ Sign-out confirmed (Yes clicked).");
        } catch (Exception e) {
            System.out.println("⚠️  Sign-out confirmation popup not found: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PRIVATE HELPERS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Clicks a WebElement that was located via @FindBy (resource-id).
     * Waits for it to be clickable first.
     */
    private boolean isDrawerOpen() {
        By closeButton = By.xpath("//android.widget.ImageButton[@content-desc='Close navigation drawer']");
        return driver.findElements(closeButton).stream().anyMatch(WebElement::isDisplayed);
    }

    private void navigateToResourceId(String id, String label) {
        clickMenu();
        String fullId = "com.orange.payroll:id/" + id;
        By locator = By.xpath("//*[@resource-id='" + DRAWER_ID + "']//*[@resource-id='" + fullId + "']");
        WebElement item = wait.until(ExpectedConditions.elementToBeClickable(locator));
        item.click();
        wait.until(d -> !isDrawerOpen());
        System.out.println("Navigated to: " + label);
    }

    private void navigateToMenuText(String menuText) {
        clickMenu();
        By locator = By.xpath("//*[@resource-id='" + DRAWER_ID + "']//*[@resource-id='" + MENU_TEXT_ID
                + "' and @text=\"" + menuText + "\"]");
        List<WebElement> matches = driver.findElements(locator);
        WebElement item = matches.stream().filter(WebElement::isDisplayed).findFirst().orElse(null);
        if (item == null) {
            String scopedScroll = "new UiScrollable(new UiSelector().resourceId(\"" + DRAWER_ID + "\"))"
                    + ".scrollIntoView(new UiSelector().resourceId(\"" + MENU_TEXT_ID + "\").text(\""
                    + menuText + "\"))";
            try {
                driver.findElement(AppiumBy.androidUIAutomator(scopedScroll));
            } catch (Exception scopedScrollFailed) {
                String fallbackScroll = "new UiScrollable(new UiSelector().scrollable(true))"
                        + ".scrollIntoView(new UiSelector().resourceId(\"" + MENU_TEXT_ID + "\").text(\""
                        + menuText + "\"))";
                driver.findElement(AppiumBy.androidUIAutomator(fallbackScroll));
            }
            item = wait.until(ExpectedConditions.elementToBeClickable(locator));
        } else {
            item = wait.until(ExpectedConditions.elementToBeClickable(item));
        }
        if (!menuText.equals(item.getText().trim())) {
            throw new IllegalStateException("Expected drawer item '" + menuText + "' but found '"
                    + item.getText() + "'");
        }
        item.click();
        wait.until(d -> !isDrawerOpen());
        System.out.println("Navigated to: " + menuText);
    }

    private void click(WebElement element, String label) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
            System.out.println("✅ Navigated to: " + label);
        } catch (Exception e) {
            System.out.println("⚠️  Could not click [" + label + "]: " + e.getMessage());
        }
    }

    /**
     * Clicks a menu item by its exact CheckedTextView text.
     * Scrolls the drawer RecyclerView if the item is not immediately visible.
     * Returns true if click succeeded.
     *
     * XPath confirmed from DOM:
     *   //android.widget.CheckedTextView
     *     [@resource-id='com.orange.payroll:id/design_menu_item_text'
     *      and @text='<menuText>']
     */
    private boolean clickByMenuText(String menuText) {
        By locator = By.xpath(
            "//android.widget.CheckedTextView" +
            "[@resource-id='com.orange.payroll:id/design_menu_item_text'" +
            " and @text='" + menuText + "']"
        );
        try {
            // Try direct click first (item already visible)
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
            System.out.println("✅ Navigated to: " + menuText);
            return true;
        } catch (Exception e) {
            // Item not visible – scroll the drawer RecyclerView
            try {
                io.appium.java_client.AppiumBy.androidUIAutomator(
                    "new UiScrollable(" +
                    "  new UiSelector().resourceId(\"com.orange.payroll:id/design_navigation_view\")" +
                    ").scrollIntoView(" +
                    "  new UiSelector()" +
                    "    .resourceId(\"com.orange.payroll:id/design_menu_item_text\")" +
                    "    .text(\"" + menuText + "\")" +
                    ");"
                );
                driver.findElement(locator).click();
                System.out.println("✅ Navigated to (after scroll): " + menuText);
                return true;
            } catch (Exception ex) {
                System.out.println("⚠️  Could not navigate to [" + menuText + "]: " + ex.getMessage());
                return false;
            }
        }
    }
}
