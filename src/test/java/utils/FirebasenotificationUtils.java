package utils;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static Base.BaseTest.wait;

public class FirebasenotificationUtils {

    private static AndroidDriver driver;

    public FirebasenotificationUtils(AndroidDriver driver) {
        this.driver = driver;
    }


    public static boolean verifyFirebaseMessage(String expectedMessage) {
        try {

            // Open Android notification panel
            driver.executeScript("mobile: openNotifications");

            // Wait for notification message
            WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + expectedMessage + "\")")));

            String actualMessage = message.getText();

            System.out.println("Actual Message: " + actualMessage);

            return actualMessage.contains(expectedMessage);

        } catch (Exception e) {
            System.out.println("Firebase notification not found: " + e.getMessage());
            return false;
        }
    }

    public static String getFirebaseValidationMessage() {
        try {
            WebElement message = wait.until(ExpectedConditions.presenceOfElementLocated(AppiumBy.xpath("//android.widget.Toast")));

            return message.getText();

        } catch (Exception e) {
            return "N/A";
        }
    }



}
