
package tests;

import Base.BaseTest;
import org.apache.hc.core5.reactor.Command;
import pages.AttendanceHistory;
import pages.Clocking;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import com.microsoft.playwright.*;

public class ClockingTest extends BaseTest {

    public Clocking clocking;
    AttendanceHistory attendanceHistory;

    @BeforeMethod(alwaysRun = true)
    public void initializeClockingPage() {

        System.out.println("===== INITIALIZING CLOCKING PAGE =====");

        // Check BaseTest driver
        Assert.assertNotNull(BaseTest.driver, "Driver is NULL! BaseTest setup did not execute.");

        // Initialize Page Class
        clocking = new Clocking(BaseTest.driver);

        // Verify object
        Assert.assertNotNull(clocking, "Clocking Page Object is NULL!");

        System.out.println("Clocking Page initialized successfully!");
    }

    // TC_01 - Open Clocking Module
    @Test(priority = 1)
    public void openclockinModule() {

        clocking.openClockingScreen();
        clocking.Navigateback();

        System.out.println("Clocking module opened successfully!");
    }

    // TC_02 - Verify Clocking Screen
    @Test(priority = 2)
    public void verifyclockinscreen() {

        clocking.openClockingScreen();

        String actualStatus = clocking.getClockStatus();

       // System.out.println(actualStatus);

        Assert.assertNotNull(actualStatus, "Clocking status should be displayed");

        Assert.assertFalse(actualStatus.trim().isEmpty(), "Clocking status should not be empty");

        System.out.println("Actual Clocking Status: " + actualStatus);
        clocking.Navigateback();
    }

    // TC_04 - Verify Clock-In Flow
    @Test (priority = 3)
    public void VerifyClockInFlow() {


       clocking.openClockingScreen();
        String actualStatus = clocking.getClockStatus();
        System.out.println("current clocking status: " + actualStatus);
        if (actualStatus.toLowerCase().contains("clocked-out")){
            System.out.println("Employee alredy clocked out. Proceeeding with Clockin");
            clocking.performClockIn();
        }
        else {
            System.out.println("Employee is Cloked in . Perform Clock in out first ");
            clocking.performClockout();

        }

    }


    @Test(priority = 4)
    public void VerifyClockOutFlow() throws InterruptedException {

        // Open Clocking Screen
        clocking.openClockingScreen();
        Thread.sleep(60000);

        // Get current clocking status
        String actualStatus = clocking.getClockStatus();

        System.out.println("Current Clocking Status: " + actualStatus);

        // Check current status
        if (actualStatus.toLowerCase().contains("clocked-in")) {

            System.out.println("Employee is already Clocked-In. Proceeding with Clock-Out.");

        } else {

            System.out.println("Employee is Clocked-Out. Performing Clock-In first.");

            // Perform Clock-In
            clocking.performClockIn();

            // Reopen Clocking Screen because Clock-In navigates to Dashboard
            clocking.openClockingScreen();

            // Verify Clock-In status
            String clockInStatus = clocking.getClockStatus();

            System.out.println("Updated Clock-In Status: " + clockInStatus);

            Assert.assertTrue(clockInStatus.toLowerCase().contains("clocked-in"), "Clock-In operation failed!");
        }

        // Perform Clock-Out
        clocking.performClockout();
        clocking.Navigateback();
    }

    // TC_06 - Verify Address
    @Test(priority = 5)
    public void verifyClockingAddress() {
        clocking.openClockingScreen();
        String actualAddress = clocking.getAddress();

        System.out.println("Clocking Address: " + actualAddress);

        Assert.assertNotNull(actualAddress, "Clocking address should not be null");

        Assert.assertFalse(actualAddress.trim().isEmpty(), "Clocking address should not be empty");
    }

    // verify Buffer Timer showing or not
     @Test (priority = 6)
    public void VerifyBufferTimer() throws InterruptedException {
        clocking.openClockingScreen();
         VerifyClockOutFlow();

        String actualTimer = clocking.getBufferTimer();

        System.out.println("Buffer Timer: " + actualTimer);

        Assert.assertNotNull(actualTimer, "Buffer timer should be displayed");
    }


    @Test (priority = 7)
    // verify Last clock status in CLocking screen
    public void VerifyLastClockRecord() {
        clocking.openClockingScreen();

        String lastClockStatus = clocking.getLastClockStatus();
        String lastClockAddress = clocking.getLastClockAddress();
        String lastClockTime = clocking.getLastClockTime();

        System.out.println("Last Clock Status: " + lastClockStatus);
        System.out.println("Last Clock Address: " + lastClockAddress);
        System.out.println("Last Clock Time: " + lastClockTime);

        Assert.assertNotNull(lastClockStatus);
        Assert.assertNotNull(lastClockAddress);
        Assert.assertNotNull(lastClockTime);
    }

    // Verify Clocking status and Time in Attendance History
    @Test (priority = 8)
    public void verifyStatusInAttendanceHistory() throws InterruptedException {
        attendanceHistory = new AttendanceHistory(driver);

        // Step 1: Open Clocking Screen
        clocking.openClockingScreen();

        System.out.println("Clocking Screen Opened Successfully");


        // Step 2: Capture Clock-In Time
        String actualClockInTime = clocking.getLastClockTime();

        System.out.println("Captured Clock-In Time: " + actualClockInTime);


        // Step 3: Navigate Back to Dashboard
        clocking.Navigateback();


        // Step 4: Navigate to Attendance History
        clocking.navigatetoattendancehistory();

        System.out.println("Attendance History Opened Successfully");


        // Step 5: Capture Latest Attendance History

        String latestHistoryTime = attendanceHistory.getLatestAttendanceTime();
        System.out.println("get time from the attendance history !!" + latestHistoryTime);

       // String latestHistoryStatus = attendanceHistory.getLatestAttendanceStatus();
        //System.out.println("attendance statuss get sucessfully");



        System.out.println("Latest History Time: " + latestHistoryTime);
       // System.out.println("Latest History Status: " + latestHistoryStatus);


        Thread.sleep(3000);
        // Step 6: Verify Clock-In Time with Attendance History
        Assert.assertEquals(latestHistoryTime, actualClockInTime, "Clock-In time does match Attendance History!");



        System.out.println("Navigated Back to Dashboard");


        // Step 8: Perform Sign Out
        clocking.Navigateback();

        System.out.println("Sign Out Successfully");
    }

}
