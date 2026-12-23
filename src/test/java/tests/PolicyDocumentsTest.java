package tests;

import Base.BaseTest;
import listeners.ExtentReportListener;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.PolicyDocumentsPage;
import utils.ExcelUtils;

import java.util.Locale;

/** Sequential end-to-end checks for Files and Policy & Documents. */
public class PolicyDocumentsTest extends BaseTest {
    private PolicyDocumentsPage policyPage;
    private ExcelUtils excel;
    private String uploadedFileName;
    private String uploadedDocumentType;

    @BeforeMethod
    public void initPage() {
        policyPage = new PolicyDocumentsPage(driver);
        excel = new ExcelUtils(utils.ConfigReader.get("excel.output.path"));
    }

    @Test(priority = 1, description = "Open Policy and Documents and verify Files page")
    public void verifyFilesPage() {
        policyPage.openFilesPage();
        boolean visible = policyPage.isFilesPageVisible();
        record("verifyFilesPage", visible, "Files page visible", String.valueOf(visible));
        Assert.assertTrue(visible, "Files page did not open");
    }

    @Test(priority = 2, description = "Verify Add button is visible")
    public void verifyAddButtonVisible() {
        policyPage.openFilesPage();
        boolean visible = policyPage.isAddButtonVisible();
        record("verifyAddButtonVisible", visible, "Add button visible", String.valueOf(visible));
        Assert.assertTrue(visible, "Add button was not visible on Files page");
    }

    @Test(priority = 3, description = "Open Add and verify Upload button")
    public void verifyUploadButtonVisible() {
        policyPage.openUploadForm();
        boolean visible = policyPage.isUploadButtonVisible();
        record("verifyUploadButtonVisible", visible, "Upload button visible", String.valueOf(visible));
        Assert.assertTrue(visible, "Upload button was not visible");
    }

    @Test(priority = 4, description = "Upload with no document type or file shows validation")
    public void verifyBlankUploadValidation() {
        policyPage.openUploadForm();
        String feedback = policyPage.clickUploadAndCaptureFeedback();
        boolean shown = !feedback.isBlank();
        record("verifyBlankUploadValidation", shown, "Validation is displayed", feedback);
        policyPage.dismissFeedbackIfPresent();
        Assert.assertTrue(shown, "No validation appeared when Upload was clicked with an empty form");
    }

    @Test(priority = 5, description = "Document type only shows missing file validation")
    public void verifyDocumentTypeOnlyValidation() {
        policyPage.openUploadForm();
        uploadedDocumentType = policyPage.selectSecondDocumentType();
        String feedback = policyPage.clickUploadAndCaptureFeedback();
        boolean shown = !feedback.isBlank();
        record("verifyDocumentTypeOnlyValidation", shown, "File validation is displayed", feedback);
        policyPage.dismissFeedbackIfPresent();
        Assert.assertTrue(shown, "No validation appeared when the file was missing");
    }

    @Test(priority = 6, description = "File only shows missing document type validation")
    public void verifyFileOnlyValidation() {
        policyPage.openUploadForm();
        policyPage.choosePhotoFromPicker();
        String selected = policyPage.getSelectedFileName();
        String feedback = policyPage.clickUploadAndCaptureFeedback();
        boolean shown = !selected.isBlank() && !feedback.isBlank();
        record("verifyFileOnlyValidation", shown, "Document type validation is displayed", feedback);
        policyPage.dismissFeedbackIfPresent();
        Assert.assertTrue(shown, "File selection or missing document type validation was not shown");
    }

    @Test(priority = 7, description = "Upload a selected photo with a document type")
    public void uploadPhotoDocument() {
        policyPage.openUploadForm();
        uploadedDocumentType = policyPage.selectSecondDocumentType();
        policyPage.choosePhotoFromPicker();
        uploadedFileName = policyPage.getSelectedFileName();
        Assert.assertFalse(uploadedFileName.isBlank(), "Selected image filename was not captured");

        String feedback = policyPage.clickUploadAndCaptureFeedback();
        boolean success = containsAny(feedback, "success", "uploaded", "added");
        record("uploadPhotoDocument", success, "Upload success feedback", feedback);
        Assert.assertTrue(success, "Upload success message was not displayed: " + feedback);
        policyPage.dismissFeedbackIfPresent();
    }

    @Test(priority = 8, description = "Verify uploaded filename and type in My Document")
    public void verifyUploadedRecord() {
        Assert.assertNotNull(uploadedFileName, "Upload test did not capture a filename");
        policyPage.openFilesPage();
        boolean visible = policyPage.isUploadedRecordVisible(uploadedFileName, uploadedDocumentType);
        record("verifyUploadedRecord", visible, "Uploaded filename and type match",
                uploadedFileName + " | " + uploadedDocumentType);
        Assert.assertTrue(visible, "Uploaded file/type was not found in the record panel");
    }

    @Test(priority = 9, description = "View the uploaded document image")
    public void viewUploadedImage() {
        policyPage.openViewForFile(uploadedFileName);
        boolean visible = policyPage.isUploadedImageVisible();
        record("viewUploadedImage", visible, "Uploaded image visible in viewer", String.valueOf(visible));
        Assert.assertTrue(visible, "Uploaded image was not visible in Document Viewer");
    }

    @Test(priority = 10, description = "Download the uploaded document")
    public void downloadUploadedDocument() {
        String feedback = policyPage.downloadFile(uploadedFileName);
        boolean success = containsAny(feedback, "success", "download", "saved", "complete");
        record("downloadUploadedDocument", success, "Download success feedback", feedback);
        Assert.assertTrue(success, "Download success feedback was not displayed: " + feedback);
    }

    @Test(priority = 11, description = "Logout and verify login screen")
    public void logoutAfterPolicyDocumentChecks() {
        boolean loggedOut = policyPage.logoutAndVerify();
        record("logoutAfterPolicyDocumentChecks", loggedOut, "Login screen visible after logout",
                String.valueOf(loggedOut));
        Assert.assertTrue(loggedOut, "Logout did not return to the login screen");
    }

    private void record(String name, boolean passed, String expected, String actual) {
        String status = passed ? "PASS" : "FAIL";
        if (passed) ExtentReportListener.logPass(name + ": " + actual);
        else ExtentReportListener.logFail(name + ": " + actual);
        excel.appendTestResult("Policy & Documents", name, status, expected, actual, "");
        excel.save();
    }

    private boolean containsAny(String value, String... terms) {
        String lower = value == null ? "" : value.toLowerCase(Locale.ROOT);
        for (String term : terms) if (lower.contains(term)) return true;
        return false;
    }
}
