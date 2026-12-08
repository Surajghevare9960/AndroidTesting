package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import io.qameta.allure.*;
import listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.ChangeRequestPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


@Epic("HRMS Mobile App")
@Feature("Change Request")
public class ChangeRequestTest extends BaseTest {

    LoginPage         loginPage;
    ChangeRequestPage crPage;
    Menu_drawer       menuDrawer;
    ExcelUtils        excel;

    @BeforeMethod
    public void initPages() {
        loginPage  = new LoginPage(driver);
        crPage     = new ChangeRequestPage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel      = new ExcelUtils(ConfigReader.get("excel.output.path"));
    }

    // Firstly login the page
    @Test(priority = 1, description = "Login before Change Request module tests")
    public void initiateLogin() throws InterruptedException {
        loginPage.login(
                ConfigReader.get("serverName"),
                ConfigReader.get("username"),
                ConfigReader.get("password")
        );
        ExtentReportListener.logPass("Login completed successfully");
    }


    // Then Navigate to the Change Rquest page and Check for the change Request page is visible or not
    @Test(priority = 2, description = "Navigate to Change Request module and verify page loads")
    public void verifyChangeRequestNavigation() {
        menuDrawer.goToChangeRequest();
        boolean displayed = crPage.isPageVisible();
        System.out.println("Change Request page displayed: " + displayed);
        ExtentReportListener.logStep("Verifying Change Request page title");
        Assert.assertTrue(displayed, "Change Request page did not load - title not visible");
    }

    // Check for the pending button is clickable or not , it navigate to the pending button
    @Test(priority = 3, description = "Verify Pending radio button is clickable and selectable")
    public void verifyPendingRadioButton() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        ExtentReportListener.logStep("Tapping Pending radio button");
        boolean clicked = crPage.selectPending();
        Assert.assertTrue(clicked, "Pending radio button could not be clicked");
        ExtentReportListener.logPass("Pending radio button tapped successfully");
    }
    // Check for the approve button is clickable and selectable or not
    @Test(priority = 4, description = "Verify Approve radio button is clickable and selectable")
    public void verifyApproveRadioButton() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        ExtentReportListener.logStep("Tapping Approve radio button");
        boolean clicked = crPage.selectApprove();
        Assert.assertTrue(clicked, "Approve radio button could not be clicked");
        ExtentReportListener.logPass("Approve radio button tapped successfully");
    }

    // Check for the Reject radio button is clickable or selectable or not
    @Test(priority = 5, description = "Verify Reject radio button is clickable and selectable")
    public void verifyRejectRadioButton() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        ExtentReportListener.logStep("Tapping Reject radio button");
        boolean clicked = crPage.selectReject();
        Assert.assertTrue(clicked, "Reject radio button could not be clicked");
        ExtentReportListener.logPass("Reject radio button tapped successfully");
    }

    @Test(priority = 8, description = "Verify Add button opens the Change Request form")
    public void verifyAddButtonOpensForm() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        ExtentReportListener.logStep("Tapping Add (+) button");
        boolean tapped = crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        boolean depTabVisible = crPage.isDependentTabVisible();
        Assert.assertTrue(tapped, "Add button could not be tapped");
        WaitUtils.sleep(1500);
        boolean formVisible = crPage.isaddnewform();
        System.out.println("Add form visible after tapping Add: " + formVisible);

        Assert.assertTrue(formVisible, "Add Change Request form did not open after tapping Add button");
        ExtentReportListener.logPass("Add button working - form opened successfully");
    }


}
