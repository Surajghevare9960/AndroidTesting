package pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page actions for server connection and app login. */
public class LoginPage {
    private final AndroidDriver driver;

    @FindBy(id = "com.orange.payroll:id/rl_next_screen")
    private WebElement nextScreen;
    @FindBy(id = "com.orange.payroll:id/input_email")
    private WebElement username;
    @FindBy(id = "com.orange.payroll:id/input_password")
    private WebElement password;
    @FindBy(id = "com.orange.payroll:id/buttonLogin")
    private WebElement loginButton;
    @FindBy(id = "com.orange.payroll:id/buttonServerConnection")
    private WebElement serverButton;
    @FindBy(id = "com.orange.payroll:id/serverName")
    private WebElement serverNameField;
    @FindBy(id = "com.orange.payroll:id/btn_connect")
    private WebElement connectButton;
    @FindBy(id = "com.orange.payroll:id/btnYes")
    private WebElement serverConnectedOkButton;

    public LoginPage(AndroidDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void login(String server, String user, String pass) throws InterruptedException {
        if (isAuthenticated()) {
            System.out.println("Authenticated session already active; keeping the current suite user.");
            return;
        }

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(25));
        By nextScreenLocator = By.id("com.orange.payroll:id/rl_next_screen");
        wait.until(d -> isLoginScreenVisible() || isAuthenticated()
                || !d.findElements(nextScreenLocator).isEmpty());

        for (int attempt = 0; attempt < 3 && !isLoginScreenVisible() && !isAuthenticated(); attempt++) {
            String pageBeforeTap = driver.getPageSource();
            wait.until(ExpectedConditions.elementToBeClickable(nextScreen)).click();
            wait.until(d -> isLoginScreenVisible() || isAuthenticated()
                    || !d.getPageSource().equals(pageBeforeTap));
        }

        if (isAuthenticated()) return;
        if (!isLoginScreenVisible()) {
            try {
                wait.until(d -> isLoginScreenVisible() || isAuthenticated());
            } catch (Exception e) {
                String source = driver.getPageSource();
                throw new IllegalStateException("App did not reach login after onboarding. Current UI: "
                        + source, e);
            }
        }
        if (isAuthenticated()) return;

        if (!driver.findElements(By.id("com.orange.payroll:id/buttonServerConnection")).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(serverButton)).click();
            WebElement serverField = wait.until(ExpectedConditions.visibilityOf(serverNameField));
            serverField.clear();
            serverField.sendKeys(server);
            wait.until(ExpectedConditions.elementToBeClickable(connectButton)).click();
            wait.until(ExpectedConditions.elementToBeClickable(serverConnectedOkButton)).click();
            wait.until(d -> isLoginScreenVisible() || isAuthenticated());
            if (isAuthenticated()) return;
        }

        wait.until(ExpectedConditions.visibilityOf(username)).clear();
        username.sendKeys(user);
        password.clear();
        password.sendKeys(pass);
        wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
        wait.until(d -> isAuthenticated());
    }

    public boolean isLoginScreenVisible() {
        return !driver.findElements(By.id("com.orange.payroll:id/input_email")).isEmpty();
    }

    public boolean isAuthenticated() {
        return !driver.findElements(By.xpath("//android.widget.TextView[@text='Dashboard']")).isEmpty()
                || !driver.findElements(By.id("com.orange.payroll:id/refreshImgView")).isEmpty();
    }

    public boolean waitForLoginScreen() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(20)).until(d -> isLoginScreenVisible());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
