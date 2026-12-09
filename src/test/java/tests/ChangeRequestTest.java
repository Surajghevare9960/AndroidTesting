package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import io.qameta.allure.*;
import listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.ChangeRequestPage;
import pages.LoginPage;
import utils.ConfigReader;
import utils.ExcelUtils;
import utils.ScrollUtils;
import utils.WaitUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


@Listeners(ExtentReportListener.class)
@Epic("HRMS Mobile App")
@Feature("Change Request")
public class ChangeRequestTest extends BaseTest {

    LoginPage         loginPage;
    ChangeRequestPage crPage;
    Menu_drawer       menuDrawer;
    ExcelUtils        excel;
    ScrollUtils scrollDown;

    @BeforeMethod
    public void initPages() {
        loginPage  = new LoginPage(driver);
        crPage     = new ChangeRequestPage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel      = new ExcelUtils(ConfigReader.get("excel.output.path"));
        scrollDown = new ScrollUtils(driver);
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
    // Check for the add button working or not and check the add new Request form open or not

    @Test(priority = 8, description = "Verify Add button opens the Change Request form")
    public void verifyAddButtonOpensForm() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        ExtentReportListener.logStep("Tapping Add (+) button");
        boolean tapped = crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        // open the dependant card
        crPage.opendependantcard();
        // click on the add new Request
        crPage.selectaddnewform();
        WaitUtils.sleep(1500);
        boolean depTabVisible = crPage.isDependentTabVisible();
        Assert.assertTrue(tapped, "Add button could not be tapped");
        WaitUtils.sleep(1500);
       // boolean formVisible = crPage.isaddnewform();
        System.out.println("Add form visible after tapping Add: " + depTabVisible);

        Assert.assertTrue(depTabVisible, "Add Change Request form did not open after tapping Add button");
        ExtentReportListener.logPass("Add button working - form opened successfully");
        // Click on the back navigation two times
        for (int i=0; i<2; i++)
        {
            menuDrawer.navigateup();
            WaitUtils.sleep(1500);

        }

    }


    // Checked for he Date picker is visible working or not and able to open the date picker or not
    @Test(priority = 9, description = "Verify From-date calendar picker opens and can be confirmed")
    public void verifyFromDateCalendarPicker() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        String beforeVal = crPage.getFromDateValue();
        System.out.println("Static from date showing the datepicket : "+ beforeVal);
        ExtentReportListener.logStep("From-date current value: " + beforeVal);
        boolean tapped = crPage.tapFromDate();
        Assert.assertTrue(tapped, "From-date field could not be tapped");
        WaitUtils.sleep(1000);
        boolean pickerVisible = crPage.isDatePickerVisible();
        crPage.selectYear();
        scrollDown.scrollDownn();
        crPage.selectYearasperconfig(ConfigReader.getProperty("year"));
        WaitUtils.sleep(2000);

        System.out.println("From-date picker visible: " + pickerVisible);
        if (pickerVisible) {
            boolean confirmed = crPage.confirmDatePicker();
            WaitUtils.sleep(500);
            String selectedDate = crPage.getFromDateValue();
            boolean dateSet = selectedDate != null && !selectedDate.isEmpty();
            ExtentReportListener.logPass("From-date calendar picker working - date: " + selectedDate);
        } else {
            boolean prePopulated = beforeVal != null && !beforeVal.isEmpty();
            ExtentReportListener.logPass("From-date field tappable - pre-populated value: " + beforeVal);
        }
    }

    // Checked for he Date picker is visible working or not and able to open the date picker or not (To date)

    @Test(priority = 10, description = "Verify To-date calendar picker opens and can be confirmed")
    public void verifyToDateCalendarPicker() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "Change Request page not loaded");
        String beforeVal = crPage.getToDateValue();
        System.out.println("Before To date : " + beforeVal);
        ExtentReportListener.logStep("To-date current value: " + beforeVal);
        boolean tapped = crPage.tapToDate();
        Assert.assertTrue(tapped, "To-date field could not be tapped");
        WaitUtils.sleep(1000);
        boolean pickerVisible = crPage.isDatePickerVisible();
        System.out.println("To-date picker visible: " + pickerVisible);
        if (pickerVisible) {
            boolean confirmed = crPage.confirmDatePicker();
            WaitUtils.sleep(500);
            String selectedDate = crPage.getToDateValue();
            boolean dateSet = selectedDate != null && !selectedDate.isEmpty();
            Assert.assertTrue(dateSet, "To-date was not set after confirming the picker");
            ExtentReportListener.logPass("To-date calendar picker working - date: " + selectedDate);
        } else {
            boolean prePopulated = beforeVal != null && !beforeVal.isEmpty();
            ExtentReportListener.logPass("To-date field tappable - pre-populated value: " + beforeVal);
        }
    }



    // Check for the dependant tab is visible or not

    @Test(priority = 12, description = "Verify Dependent tab visible after tapping Add")
    public void verifyDependentTabVisible() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "CR page not loaded");
        crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        boolean depTabVisible = crPage.isDependentTabVisible();
        Assert.assertTrue(depTabVisible, "Dependent tab not visible after tapping Add");
        System.out.println("Dependant tab is visible");
    }

    @Test(priority = 13, description = "Verify Favourite tab visible after tapping Add")
    public void verifyFavouriteTabVisible() {
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "CR page not loaded");
        crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        boolean favTabVisible = crPage.isFavouriteTabVisible();
        ExtentReportListener.logStep("Favourite tab visible: " + favTabVisible);
        Assert.assertTrue(favTabVisible, "Favourite tab not visible after tapping Add");
        System.out.println("Favourite tab visible");
    }

     // Check for depedant child tabs opens or not or getting the validate with the title (Checked for the add form visibility)
    @Test(priority = 14, description = "verify add new dependant detail open")
    public void verifyaddnewandupdateexistingtabopen (){
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "CR page not loaded");
        crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        crPage.opendependantcard();
        crPage.selectaddnewform();
        WaitUtils.sleep(1500);
        boolean newdepvisbile = crPage.getaddnewdependantrequesttitle();
        Assert.assertTrue(newdepvisbile, "Add new depeartment form not opened after add on");
        //Assert.assertFalse(newdepvisbile, "Add new depeartment form opened after add on");
        menuDrawer.navigateup();
        WaitUtils.sleep(1500);
        crPage.selectupdateexisting();;
        WaitUtils.sleep(1500);
        boolean updateexistdepvisible = crPage.getupdateexistingrequesttitle();
        Assert.assertTrue(updateexistdepvisible, "Udate existing depeartment form not opened after add on");
        //Assert.assertFalse(updateexistdepvisible, "Update existing depeartment form opened after add on");
        for(int i=0; i<2; i++)
        {
            menuDrawer.navigateup();
            WaitUtils.sleep(1500);
        }
    }

    @Test(priority = 15, description = "verify the fav details form open or not ")
    public void verifyaddfavformopen (){
        menuDrawer.goToChangeRequest();
        Assert.assertTrue(crPage.isPageVisible(), "CR page not loaded");
        crPage.tapAddRequest();
        WaitUtils.sleep(1500);
        crPage.selectfavbutton();
        boolean favtabvisible = crPage.getfavdetailpagetitle();
        Assert.assertTrue(favtabvisible, "Add fav details form not opened on add on ");
        for (int i=0; i<2; i++)
        {
            menuDrawer.navigateup();
            WaitUtils.sleep(1500);
        }
    }




}
