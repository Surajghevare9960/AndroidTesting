package Base;

import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.io.ByteArrayInputStream;
import java.net.URL;
import java.time.Duration;

/**
 * BaseTest – single driver instance shared across all test classes.
 * Wires Allure screenshot-on-failure and ExtentReport logging.
 */
public class BaseTest {

    public static AndroidDriver driver;
    public static WebDriverWait wait;
    private static boolean sessionStarted = false;

    // -----------------------------------------------------------------------
    // Suite setup – runs once across all <test> groups via static guard
    // -----------------------------------------------------------------------
    @BeforeSuite(alwaysRun = true)
    public synchronized void setup() throws Exception {
        if (sessionStarted && driver != null) {
            System.out.println("✅ Reusing existing session.");
            return;
        }

        DesiredCapabilities caps = new DesiredCapabilities();
        caps.setCapability("platformName",          "Android");
        caps.setCapability("appium:automationName", "UiAutomator2");
        caps.setCapability("appium:deviceName",     "JFJVZ5P7O7ORCQIR");
        caps.setCapability("appium:udid",           "JFJVZ5P7O7ORCQIR");
        // new addition appium device name
       // caps.setCapability("appium:deviceName", "CPH2889");
        //caps.setCapability("appium:udid", "adb-JFJVZ5P7O7ORCQIR-rOpBAy._adb-tls-connect._tcp");



        caps.setCapability("appium:appPackage",     "com.orange.payroll");
       caps.setCapability("appium:appActivity",    "com.orange.payroll.Activity.SplashActivity");
        caps.setCapability("appium:noReset",        true);

        // wirelessly added the device
        // Increase APK installation timeout
        caps.setCapability("appium:uiautomator2ServerInstallTimeout", 120000);






        //DesiredCapabilities caps = new DesiredCapabilities();

        //caps.setCapability("platformName", "Android");
       // caps.setCapability("appium:automationName", "UiAutomator2");

       // caps.setCapability("appium:deviceName", "Android Emulator");
       // caps.setCapability("appium:udid", "emulator-5554");

       // caps.setCapability("appium:appPackage", "com.orange.payroll");
        //caps.setCapability("appium:appActivity", "com.orange.payroll.Activity.SplashActivity");

       // caps.setCapability("appium:noReset", true);



        String appiumUrl = utils.ConfigReader.get("appiumUrl");
        driver = new AndroidDriver(new URL(appiumUrl), caps);
        wait   = new WebDriverWait(driver, Duration.ofSeconds(30));
        sessionStarted = true;

        System.out.println("✅ Driver initialised → " + appiumUrl);
    }

    // -----------------------------------------------------------------------
    // After each test – attach screenshot to Allure on failure
    // -----------------------------------------------------------------------
    @AfterMethod
    public void captureScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            try {
                byte[] screenshot = ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BYTES);
                // Attach to Allure report
                Allure.addAttachment(
                        "Screenshot – " + result.getMethod().getMethodName(),
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        "png"
                );
                System.out.println("📸 Screenshot attached to Allure for: "
                        + result.getMethod().getMethodName());
            } catch (Exception e) {
                System.err.println("⚠️  Screenshot failed: " + e.getMessage());
            }
        }
    }

    // -----------------------------------------------------------------------
    // Suite teardown  –  sign out first, then close driver
    // -----------------------------------------------------------------------
    @AfterSuite
    public void tearDown() {
        if (driver != null) {
            try {
                // Sign out via Menu_drawer → confirms the popup automatically
                Reusable_methods.Menu_drawer menuDrawer =
                        new Reusable_methods.Menu_drawer(driver);
                menuDrawer.signOutAndConfirm();
            } catch (Exception e) {
                System.err.println("⚠️  Sign-out during tearDown failed: " + e.getMessage());
            } finally {
                driver.quit();
                System.out.println("✅ Driver closed.");
            }
        }
    }
}
