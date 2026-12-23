package Base;

import Reusable_methods.ExcelLoginData;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Allure;
import listeners.ExtentReportListener;
import listeners.MultiUserSuiteListener;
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

/** Shared Appium lifecycle. One clean login session is established per Excel row. */
public class BaseTest {
    public static AndroidDriver driver;
    public static WebDriverWait wait;
    private static boolean sessionStarted;

    @BeforeSuite(alwaysRun = true)
    public synchronized void setup() throws Exception {
        if (!sessionStarted || driver == null) {
            DesiredCapabilities caps = new DesiredCapabilities();
            caps.setCapability("platformName", "Android");
            caps.setCapability("appium:automationName", "UiAutomator2");
            caps.setCapability("appium:deviceName", "JFJVZ5P7O7ORCQIR");
            caps.setCapability("appium:udid", "JFJVZ5P7O7ORCQIR");
            caps.setCapability("appium:appPackage", "com.orange.payroll");
            caps.setCapability("appium:appActivity", "com.orange.payroll.Activity.SplashActivity");
            caps.setCapability("appium:noReset", true);
            caps.setCapability("appium:uiautomator2ServerInstallTimeout", 120000);
            String appiumUrl = utils.ConfigReader.get("appiumUrl");
            driver = new AndroidDriver(new URL(appiumUrl), caps);
            wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            sessionStarted = true;
            System.out.println("Appium driver started: " + appiumUrl);
        } else {
            System.out.println("Reusing Appium driver for the next Excel login.");
        }

        int userNumber = Integer.parseInt(MultiUserSuiteListener.getActiveUserIndex());
        Object[] user = ExcelLoginData.getUsers(userNumber)[0];
        ExtentReportListener.setRunIdentity((String) user[0], (String) user[3], (String) user[1]);
        try {
            if (new pages.LoginPage(driver).isAuthenticated()) {
                if (!ExcelLoginData.logoutAndVerify(driver)) {
                    throw new IllegalStateException("Could not clear the previous app session before login");
                }
            }
            ExcelLoginData.login(driver, (String) user[0], (String) user[1], (String) user[2]);
            ExtentReportListener.logRunStatus("Login successful");
        } catch (Exception e) {
            ExtentReportListener.logRunStatus("Login failed: " + e.getMessage());
            throw e;
        }
    }

    @AfterMethod
    public void captureScreenshotOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            try {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                Allure.addAttachment("Screenshot - " + result.getMethod().getMethodName(),
                        "image/png", new ByteArrayInputStream(screenshot), "png");
            } catch (Exception e) {
                System.err.println("Screenshot failed: " + e.getMessage());
            }
        }
    }

    @AfterSuite(alwaysRun = true)
    public void tearDown() {
        if (driver == null) return;
        boolean loggedOut = false;
        try {
            loggedOut = ExcelLoginData.logoutAndVerify(driver);
            ExtentReportListener.logRunStatus(loggedOut ? "Logout successful" : "Logout verification failed");
            if (!loggedOut) throw new IllegalStateException("App did not return to login screen after logout");
        } catch (Exception e) {
            ExtentReportListener.logRunStatus("Logout failed: " + e.getMessage());
            System.err.println("Sign-out failed: " + e.getMessage());
        }

        int runNumber = Integer.parseInt(MultiUserSuiteListener.getActiveRunNumber());
        int runCount = Integer.parseInt(MultiUserSuiteListener.getActiveRunCount());
        if (!loggedOut || runNumber == runCount) {
            driver.quit();
            driver = null;
            sessionStarted = false;
            System.out.println("Appium driver closed after final Excel login.");
        }
    }
}
