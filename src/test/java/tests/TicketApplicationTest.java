package tests;

import Base.BaseTest;
import Reusable_methods.Menu_drawer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.TicketApplicationPage;
import utils.ExcelUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Separate checks for the Ticket Application flow. */
public class TicketApplicationTest extends BaseTest {
    private TicketApplicationPage ticketPage;
    Menu_drawer menuDrawer;

    @BeforeMethod
    public void createPage() {
        menuDrawer = new Menu_drawer(driver);
        ticketPage = new TicketApplicationPage(driver);
        if (ticketPage.isTicketCreateVisible()) {
            driver.navigate().back();
        }
    }

    @Test(priority = 1, description = "Navigate to Ticket Application") //22/12/2026 --added by suraj
    public void verifyTicketModuleNavigation() {
        ticketPage.openTicketApplication();
        Assert.assertTrue(ticketPage.isTicketApplicationVisible(), "Ticket Application did not open");
    }

    @Test(priority = 2, description = "Verify Add button") //22/12/2026 --added by suraj
    public void verifyAddButtonVisible() {
        ticketPage.openTicketApplication();
        Assert.assertTrue(ticketPage.isAddButtonVisible(), "Add button is not visible");
        menuDrawer.navigateup();
    }

    @Test(priority = 3, description = "Open Ticket Create page") //22/12/2026 --added by suraj
    public void verifyAddButtonOpensCreatePage() {
        ticketPage.openCreatePage();
        Assert.assertTrue(ticketPage.isTicketCreateVisible(), "Ticket Create page did not open");
        menuDrawer.navigateup();

    }

    @Test(priority = 4, description = "Capture generated date and time in TestData.xlsx") //22/12/2026 --added by suraj
    public void verifyGeneratedDateTimeAndSaveToExcel() {
        ticketPage.openCreatePage();
        String dateTime = ticketPage.getGeneratedDateTime();
        Assert.assertFalse(dateTime.isBlank(), "Generated date/time is empty");
        System.out.println("Ticket Generate Date time is showing");
        Assert.assertTrue(ticketPage.isEmployeeInformationVisible(), "Employee information is not visible");
        System.out.println("Employee information showing in the ticket");
        ExcelUtils data = new ExcelUtils(ticketPage.getTestDataPath());
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{dateTime});
        data.writeSheet("Ticket_Application", new String[]{"Ticket Generated Date Time"}, rows);
        data.save();
        data.close();
        menuDrawer.navigateup();
    }

    /*@Test(priority = 5, description = "Verify employee information") b
    public void verifyEmployeeInformationVisible() {
        ticketPage.openCreatePage();
        Assert.assertTrue(ticketPage.isEmployeeInformationVisible(), "Employee information is not visible");
        menuDrawer.navigateup();
    }*/

    @Test(priority = 6, description = "Verify Complete Form submission")//22/12/2026 --added by suraj
    public void verifyCompleteFormsubmission() {
        ticketPage.openCreatePage();
        Assert.assertTrue(ticketPage.isAssigneeDropdownVisible(), "Ticket Assignee dropdown is not visible");
         /// can be changed
        ticketPage.selectFirstAssignee("HR");
        Assert.assertTrue(ticketPage.isTypeDropdownVisible(), "Ticket Type dropdown is not visible");
        ticketPage.selectFirstType("Letter Report");
        Assert.assertTrue(ticketPage.isSendToDropdownVisible(), "Ticket Send To dropdown was not found");
        ticketPage.selectFirstSendTo("0006 - Mr. Rushi Harsh Kapilbhai");
        ticketPage.enterDescription("Ticket created by automation");
        Assert.assertEquals(ticketPage.getDescription(), "Ticket created by automation");
        Assert.assertTrue(ticketPage.isPriorityDropdownVisible(), "Ticket Priority dropdown is not visible");
        ticketPage.selectFirstPriority("High");
        ticketPage.clickSubmit();
        try {
            String message = ticketPage.getConfirmationMessage();

            if (ticketPage.isSuccessMessage(message)) {
                Assert.assertTrue(true, "Ticket submitted successfully: " + message);
            } else {
                menuDrawer.navigateup();
                System.out.println("Unable to submit: " + message);
                Assert.fail("Ticket submission failed: " + message);
            }

        } catch (Exception e) {
            menuDrawer.navigateup();
            System.out.println("Unable to submit: Confirmation message not displayed.");
            Assert.fail("Ticket submission failed: Confirmation message not received.");
        }
        ticketPage.clickConfirmationOk();
        ticketPage.DeleteTicket();
        //menuDrawer.navigateup();
    }



    @Test(priority = 7, description = "Submit ticket once for each assignee") //22/12/2026 --added by suraj
    public void verifySubmissionForEachAssignee() {
        List<String> assignees = Arrays.asList(
                "HR",
                "IT",
                "Account"
        );

        List<String> ticketTypes = Arrays.asList(
                "Letter Report",
                "PC Repari",
                "Financial Issue"
        );

        List<String> sendTos = Arrays.asList(
                "0006 - Mr. Rushi Harsh Kapilbhai",
                "0073 - Mr. Manoj Lal Pandya",
                "0070 - Mr. Ravi Sharma"
        );

        boolean failedSubmission = false;
        for (int i = 0; i < assignees.size(); i++) {
            String assignee = assignees.get(i);
            ticketPage.openCreatePage();
            ticketPage.selectFirstAssignee(assignee);
            ticketPage.selectFirstType(ticketTypes.get(i));
            ticketPage.selectFirstSendTo(sendTos.get(i));
            ticketPage.enterDescription("Automation ticket for " + assignee);
            ticketPage.selectFirstPriority("High");
            ticketPage.clickSubmit();

            try {
                String message = ticketPage.getConfirmationMessage();
                if (ticketPage.isSuccessMessage(message)) {
                    System.out.println("Ticket submitted for " + assignee + ": " + message);
                    ticketPage.clickConfirmationOk();
                    ticketPage.DeleteTicket();
                } else {
                    failedSubmission = true;
                    System.out.println("Ticket submission failed for " + assignee + ": " + message);
                    menuDrawer.navigateup();
                }
            } catch (Exception e) {
                failedSubmission = true;
                System.out.println("No success confirmation for " + assignee + ": " + e.getMessage());
                menuDrawer.navigateup();
            }
        }

        Assert.assertFalse(failedSubmission, "One or more assignee ticket submissions failed");
    }
}
