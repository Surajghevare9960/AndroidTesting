package tests;


import Reusable_methods.Menu_drawer;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

public class LoginTest extends Base.BaseTest {

    @Test
    public void verifyLogin() throws Exception {

        LoginPage loginPage = new LoginPage(driver);

        String serverName = "qa9999";
        String username = "0001@apkauto";
        String password = "m5o0t5";

        // Perform Login
        loginPage.login(serverName, username, password);

        // =============================
        // Validation (Dashboard)
        // =============================

        boolean isDashboardDisplayed = driver.getPageSource().contains("Dashboard");

        Assert.assertTrue(isDashboardDisplayed, "Login Passed → Dashboard visible");

        System.out.println("Login Successful → Dashboard loaded");
    }
    public void tearDownloginpage() {

        if (driver != null) {

            // Initialize Menu Drawer
            Menu_drawer menuDrawer = new Menu_drawer(driver);

            // Logout from application
            menuDrawer.signOutAndConfirm();
            System.out.println("signout action is completed successfully !!");

            // Close Appium session
            driver.quit();
        }
    }

}