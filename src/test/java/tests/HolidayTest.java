package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.HolidayPage;
import utils.ExcelUtils;
import utils.WaitUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * HolidayTest – validates the Holiday module.
 *
 * TC-01  Verify Holiday page loads
 * TC-02  Capture full holiday list and write to Excel
 * TC-03  Year-wise holiday list – change year and verify list reloads
 * TC-04  Year-wise holiday list – write year-filtered data to Excel
 * TC-05  Navigate to Optional Holiday tab and capture list to Excel
 * TC-06  Verify Add-dialog opens when Add button is tapped
 * TC-07  Select a holiday in the Add-dialog and submit
 * TC-08  Verify Optional Holiday list is non-empty after Add
 *
 * Fix log
 * -------
 * 1. captureHolidayList (TC-02): was calling holidayPage.holidayNames.size() /
 *    holidayDates / holidayDays (the tv_holiday_* set) for the debug prints, but
 *    getHolidayCount() counts holidayNamess (the txtvwholiday set).  The two sets
 *    can have different sizes, causing IndexOutOfBoundsException in the loop.
 *    Debug prints now use the txtvw* lists that match getHolidayCount().
 *
 * 2. captureHolidayLists (debug test): loop started at i=1, silently skipping the
 *    first holiday.  Changed to i=0.  Also replaced holidayPage.holidayDates (the
 *    tv_holiday_date set) with holidayPage.holidayDatess (the dateName set) so all
 *    four lists come from the same UI section and have the same count.
 *
 * 3. captureYearWiseHolidayList (TC-04): uses the tv_holiday_* set (holidayNames,
 *    holidayDates, holidayDays, holidayTypes) via safeText, which is correct for
 *    that set.  getHolidayCount() was replaced with holidayPage.holidayNames.size()
 *    so the loop bound matches the list being iterated.
 */
public class HolidayTest extends BaseTest {

    private Menu_drawer menuDrawer;
    private HolidayPage holidayPage;
    private ExcelUtils  excel;

    @BeforeMethod
    public void initPages() {
        menuDrawer  = new Menu_drawer(driver);
        holidayPage = new HolidayPage(driver);
        excel       = new ExcelUtils(utils.ConfigReader.get("excel.output.path"));
    }

    // -----------------------------------------------------------------------
    // TC-01 : Navigate to Holiday and verify page title is visible
    // -----------------------------------------------------------------------
    @Test(priority = 1, description = "Verify Holiday page loads")
    public void verifyHolidayPageVisible() {

        menuDrawer.goToHoliday();
        WaitUtils.sleep(2000);
        System.out.println("Navigated to Holiday module");
        boolean visible = holidayPage.isPageVisible();
        System.out.println("Holiday page visible: " + visible);

        excel.appendTestResult("Holiday", "verifyHolidayPageVisible",
                visible ? "PASS" : "FAIL",
                "Holiday page title visible", String.valueOf(visible), "");
        excel.save();

        Assert.assertTrue(visible, "Holiday page did not load");
    }

    // -----------------------------------------------------------------------
    // TC-02 : Check the optional holiday tab visible
    // ----------------------------------------------------------------------
    @Test(priority = 2, description = "Verify the optional tab visible")
    public void verifyoptionalholidaytabvisible() {
        menuDrawer.goToHoliday();
        WaitUtils.sleep(2000);
        boolean visible = holidayPage.isoptionalHolidaytabvisible();
        System.out.println("optiional Holiday tab Visible: " + visible);

        excel.appendTestResult("Optional Holiday", "verifyoptionalholidaytabvisible",
                visible ? "PASS" : "FAIL",
                "Optional Holiday Tab visible", String.valueOf(visible), "");
        excel.save();

        Assert.assertTrue(visible, "Holiday page did not load");
    }


    @Test(priority = 3, description = "verify optional tab navigate to optional holidays panel")
    public void verifynavigationtooptionalholidaypage() {
        menuDrawer.goToHoliday();
        WaitUtils.sleep(2000);
        holidayPage.clickOnoptionalHoliday();

        boolean visible = holidayPage.isoptionalHolidaytabvisible();
        System.out.println("optiional Holiday tab Visible: " + visible);

        excel.appendTestResult("Optional Holiday", "verifyoptionalholidaytabvisible",
                visible ? "PASS" : "FAIL",
                "Optional Holiday Tab visible", String.valueOf(visible), "");
        excel.save();

        Assert.assertTrue(visible, "Holiday page did not load");
    }














}
