package Reusable_methods;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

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
    public void clickMenu() {
        try {
            // If drawer is already open the button says "Close navigation drawer"
            boolean alreadyOpen = !driver
                    .findElements(By.xpath(
                        "//android.widget.ImageButton[@content-desc=\"Close navigation drawer\"]"))
                    .isEmpty();
            if (!alreadyOpen) {
                wait.until(ExpectedConditions.elementToBeClickable(menuOpenBtn)).click();
            }
            // Wait for the RecyclerView (nav menu list) to be visible
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.id("com.orange.payroll:id/design_navigation_view")));
        } catch (Exception e) {
            System.out.println("⚠️  clickMenu failed: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  DIRECT NAVIGATION METHODS  (resource-id based – fastest, most reliable)
    // ════════════════════════════════════════════════════════════════════════

    /** Dashboard */
    public void goToDashboard() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navDashboard)).click();
    }

    /** Field Visit */
    public void goToFieldVisit() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navFieldVisit)).click();
    }

    /** Clocking (resource-id: nav_geofence) */
    public void goToClocking() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navClocking)).click();

    }

    /** Attendance (resource-id: nav_attendancerecod) */
    public void goToAttendance() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navAttendance)).click();
        click(navAttendance, "Attendance");
    }

    /** Leaves */
    public void goToLeaves() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navLeaves)).click();
        //click(navLeaves, "Leaves");
    }

    /** Approvals */
    public void goToApprovals() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navApprovals)).click();
    }

    /** Change Request */
    public void goToChangeRequest() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navChangeRequest)).click();

    }

    /** Travel */
    public void goToTravel() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navTravel)).click();
    }

    /** Salary */
    public void goToSalary() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navSalary)).click();
    }


    /** Photo Gallery (resource-id: nav_Gallery) */
    public void goToPhotoGallery() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navPhotoGallery)).click();
    }

    /** Grievance */
    public void goToGrievance() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navGrievance)).click();
    }

    /** Canteen */
    public void goToCanteen() {
        clickMenu();
        wait.until(ExpectedConditions.elementToBeClickable(navCanteen)).click();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SCROLL-BASED NAVIGATION  (items below Canteen – need scroll in drawer)
    //  Uses CheckedTextView with exact text from DOM
    // ════════════════════════════════════════════════════════════════════════

    /** CRM */
    public void goToCRM() {
        clickMenu();
        clickByMenuText("CRM");
    }

    /** Birthday & Anniversary */
    public void goToBirthdayAnniversary() {
        clickMenu();
        clickByMenuText("Birthday & Anniversary");
    }

    /** Holiday */
    public void goToHoliday() {
        clickMenu();
        clickByMenuText("Holiday");
    }

    /** Ticket Application */
    public void goToTicketApplication() {
        clickMenu();
        clickByMenuText("Ticket Application");
    }

    /** Survey */
    public void goToSurvey() {
        clickMenu();
        clickByMenuText("Survey");
    }

    /** Policy & Documents */
    public void goToPolicyDocuments() {
        clickMenu();
        clickByMenuText("Policy & Documents");
    }

    /** Claim */
    public void goToClaim() {
        clickMenu();
        clickByMenuText("Claim");
    }

    /** My Team Attendance */
    public void goToMyTeamAttendance() {
        clickMenu();
        clickByMenuText("My Team Attendance");
    }

    /** Exit Application */
    public void goToExitApplication() {
        clickMenu();
        clickByMenuText("Exit Application");
    }

    /** Settings */
    public void goToSettings() {
        clickMenu();
        clickByMenuText("Settings");
    }

    /** My Profile (header area in drawer) */
    public void goToMyProfile() {
        clickMenu();
        // Profile pic in drawer header
        try {
            wait.until(ExpectedConditions.elementToBeClickable(By.id("com.orange.payroll:id/profilePic"))).click();
        } catch (Exception e) {
            System.out.println("⚠️  My Profile click failed: " + e.getMessage());
        }
    }

    /** Sign Out */
    public void signOut() {
        clickMenu();
        // Try "Sign Out" first, then "Logout"
        if (!clickByMenuText("Signout")) {
            clickByMenuText("Logout");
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
