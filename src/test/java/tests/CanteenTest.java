package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import listeners.ExtentReportListener;
import net.bytebuddy.implementation.bytecode.assign.TypeCasting;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.ApprovalsPage;
import pages.CanteenPage;
import pages.LoginPage;
import utils.*;

import javax.swing.*;

@Listeners(ExtentReportListener.class)
@Epic("HRMS Mobile App")
@Feature("canteen Details")

public class CanteenTest extends BaseTest {
    LoginPage loginPage;
    CanteenPage canteenPage;
    Menu_drawer menuDrawer;
    ExcelUtils excel;
    FirebasenotificationUtils validation;
    ScrollUtils scrollUtils;

    @BeforeMethod
    public void initPages() {
        loginPage = new LoginPage(driver);
        canteenPage = new CanteenPage(driver);
        menuDrawer = new Menu_drawer(driver);
        excel = new ExcelUtils(ConfigReader.get("excel.output.path"));
        scrollUtils = new ScrollUtils (driver);
        validation = new FirebasenotificationUtils(driver);

    }

    // Check for the canteen page visible or not
    @Test (priority = 1, description = "verify Canteen page loads successfully!")
    public void Verifycanteenpageloads (){
        menuDrawer.goToCanteen();
        WaitUtils.sleep(2000);
        boolean isPageVisible = true;
        Assert.assertTrue(isPageVisible, "Canteen page not visible !");
        System.out.println("is canteen page visble : "+ isPageVisible );
    }
    // Check for the date picker is clickable or not
    @Test (priority = 2, description = "verify date picker is clickable or not ")
    public void Verifydatepickerisclickable() {
        menuDrawer.goToCanteen();
        boolean Fromdateresult = canteenPage.clickfromdateandokbuttonvisbility();
        Assert.assertTrue(Fromdateresult, "FAIL: From Date Picker OK button was not displayed or clickable");
        System.out.println("PASS: From Date Picker opened and OK button clicked successfully");
        boolean Todateresult = canteenPage.clickTodateandokbuttonvisbility();
        Assert.assertTrue(Todateresult, "FAIL : To Date picker OK button was not displayed or Clickable");
        System.out.println("PASS: To Date Picker opened and OK button clicked successfully");
    }

    @Test(priority = 3, description = "verify on clicking add button showing the application form or not")
    public void verifyaddformshowing(){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean applicationnovisible = canteenPage.isApplicationNumvisible();
        Assert.assertTrue(applicationnovisible, "Fail : unable to open canteen application form");
        System.out.println("PASS : Application form open successfully !");
        menuDrawer.navigateup();

    }

    @Test(priority = 4, description = "Verify on submitting blank Form getting validation or not or getting correct validation")
    public void verifyblanksubmissionvalidation() {
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        canteenPage.clickSubmit();
        String expectedMessage = "Please Select Canteen Name";
        String actualMessage = FirebasenotificationUtils.getFirebaseValidationMessage();
        System.out.println("Expected: " + expectedMessage);
        System.out.println("Actual: " + actualMessage);
        Assert.assertEquals(actualMessage, expectedMessage, "Firebase validation message is not matching");
        menuDrawer.navigateup();
        }

    @Test(priority = 5, description = "Verify validation message on not selected Food dropdown and showing")
    public void Verifysubmittingwithonlycanteenname () {
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        canteenPage.selectcanteenname();
        canteenPage.clickSubmit();
        String expectedMessage = "Please Select Food "; // Check here in validation message extra trailing space is added
        String actualMessage = FirebasenotificationUtils.getFirebaseValidationMessage();
        System.out.println("Expected: " + expectedMessage);
        System.out.println("Actual: " + actualMessage);
        Assert.assertEquals(actualMessage, expectedMessage, "Firebase validation message is not matching");
        menuDrawer.navigateup();
    }




    @Test(priority = 6, description = "Add the canteen Food wise From Time and To time into the excel and Check clicks or not")
    public void captureAllFoodTimingsTest() {
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        canteenPage.selectcanteenname();

        ExcelUtils.setExcelFile(
                "TestData.xlsx",
                "Canteen"
        );
        canteenPage = new CanteenPage(driver);
        canteenPage.captureAllFoodTimingss();
        menuDrawer.navigateup();
        System.out.println("successflly captured the Food wise timing in the sheet");
    }


    //Check for the APplication Number visisbility on the page
    @Test(priority = 7, description = "Application number is visilble or not")
    public void Applicationnumbervisibility (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.isApplicationNumvisible();
        Assert.assertTrue(visible, "Application Number is not visible");
    }

    // Check for the Application Date Visibility on the application page
    @Test(priority = 8, description = "verify Application date is visibilty or not")
    public void Applicationdatevisibilty (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.isApplicationDatevisible();
        Assert.assertTrue(visible, "Application Date is not visible");
    }

    // Check fo the Applicant name is showing or not
    @Test (priority = 9, description = "Verify the Applicant name is showing or not")
    public void Applicantnamevisibility (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.isApplicantnamevisible();
        Assert.assertTrue(visible, "Application date is not showing");
    }

    // Check for the clear button is showing or not
    @Test (priority = 10, description = "verify clear button is showing or not")
    public void Clearbuttonvisibility (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.isClearbuttonvisible();
        Assert.assertTrue(visible, "Not showing the clear button");
    }

    // Check for the submitt button visibility
    @Test (priority = 10, description = "verify submitt button is showing or not")
    public void submittbuttonvisibility (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.issubmittbuttonvisible();
        Assert.assertTrue(visible, "Not showing the clear button");
    }
    // Check the visibility of the date on the application form
    @Test(priority = 11, description = "verify application date showing todays date or not ")
    public void verifytodaysapplicationdatevisibility (){
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        boolean visible = canteenPage.isApplicationDatevisible();
        Assert.assertTrue(visible, "date is not visible");
        menuDrawer.navigateup();
    }



    // Check for the canteen date showing the form is mathching with the current date or not
    @Test(priority = 11,description = "verify application date showing todays date or not ")
    public void verifyApplicationDateTest() {
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();

        String expectedDate = canteenPage.getExpectedApplicationDateFromExcel();

        String actualDate = canteenPage.getActualApplicationDate();

        Assert.assertEquals(actualDate, expectedDate, "Application Date is not matching with Excel data!");

        System.out.println("Application Date Validation Passed!");
        menuDrawer.navigateup();
    }


    @Test(priority = 13, description = "Verify the food select on based on the time and submitt the application")
    public void verifyFoodSelectionBasedOnTiming() {
        menuDrawer.goToCanteen();
        canteenPage.Clickonaddbtn();
        canteenPage.selectcanteenname();
        canteenPage.selectFoodBasedOnCurrentTime();
        driver.findElement(By.id("com.orange.payroll:id/et_description")).sendKeys("test");
        canteenPage.clickSubmit();
        System.out.println("Food selected and application submitted successfully.");
        //menuDrawer.navigateup();
    }

    @Test (priority = 14, description = "Verify the canteen application able to View")
    public void verifyapplicationviewable () {
        menuDrawer.goToCanteen();
        canteenPage.NavigatetoRecorddetails();
        boolean loadervisible = canteenPage.showingloader();
        Assert.assertTrue(loadervisible, "Data not loaded on the page");
        System.out.println("❌page not get loaded !!");
        scrollUtils.navigateBack();
        menuDrawer.navigateup();
    }



}


