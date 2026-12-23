package tests;

import Base.BaseTest;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.SurveyPage;

/** Separate checks for Survey navigation and response submission. */
public class SurveyTest extends BaseTest {
    private SurveyPage surveyPage;

    @BeforeMethod
    public void createPage() {
        surveyPage = new SurveyPage(driver);
    }

    @Test(priority = 1, description = "Navigate to Survey page")
    public void verifySurveyPageNavigation() {
        surveyPage.openSurveyList();
        Assert.assertTrue(surveyPage.isSurveyPageVisible(), "Survey page did not open");
    }

    @Test(priority = 2, description = "Verify survey applications are displayed")
    public void verifySurveyApplicationsVisible() {
        surveyPage.openSurveyList();
        Assert.assertTrue(surveyPage.getSurveyCount() > 0, "No survey applications are displayed");
    }

    @Test(priority = 3, description = "Verify first survey title")
    public void verifyFirstSurveyTitleVisible() {
        surveyPage.openSurveyList();
        Assert.assertTrue(surveyPage.getSurveyCount() > 0, "No survey applications are displayed");
        Assert.assertFalse(surveyPage.surveyTitles.get(0).getText().isBlank(), "First survey title is blank");
    }

    @Test(priority = 4, description = "Verify survey valid till date")
    public void verifyValidTillDateVisible() {
        surveyPage.openSurveyList();
        Assert.assertTrue(surveyPage.isValidTillDateVisible(), "Survey valid till date is not visible");
        System.out.println("First survey is valid till: " + surveyPage.getFirstValidTillDate());
    }

    @Test(priority = 5, description = "Open the first survey questions")
    public void verifyFirstSurveyQuestionsOpen() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        Assert.assertTrue(surveyPage.isQuestionsPageVisible(), "Questions page did not open");
    }

    @Test(priority = 6, description = "Navigate back from questions to surveys")
    public void verifyNavigateBackFromQuestions() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        surveyPage.navigateBackToSurveyList();
        Assert.assertTrue(surveyPage.isSurveyPageVisible(), "Did not return to Survey page");
    }

    @Test(priority = 7, description = "Blank survey shows required answers message")
    public void verifyBlankSurveyValidation() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        surveyPage.submitBlankSurvey();
        String message = surveyPage.getValidationMessage();
        System.out.println("Blank submission message : " + message);
        Assert.assertTrue(surveyPage.hasMessage(message, "Fill up all answers!"),
                "Expected blank answer validation, got: " + message);
        surveyPage.navigateBackToSurveyList();
    }

    @Test(priority = 8, description = "Select checkbox answer") // Need to check this loop also
    public void verifyCheckboxQuestionCanBeAnswered() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        try {
            if (surveyPage.checkBoxAnswers.isEmpty()) {
                System.out.println("No checkbox answer on this survey; skipping checkbox selection.");
                return;
            }
            Assert.assertTrue(surveyPage.selectFirstCheckboxAnswer(),
                    "Checkbox was not checked after clicking");
        } finally {
            surveyPage.navigateBackToSurveyList();
        }

    }

    @Test(priority = 9, description = "Answer radio and text questions") // Need to check this loop
    public void verifyRadioAndTextQuestionsCanBeAnswered() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        boolean hasRadioAnswers = !surveyPage.radioAnswers.isEmpty();
        boolean hasTextAnswers = !surveyPage.textAnswers.isEmpty();
        if (!hasRadioAnswers && !hasTextAnswers) {
            System.out.println("No radio or text answers on this survey; skipping both.");
            return;
        }
        surveyPage.selectRadioAnswers();
        surveyPage.enterTextAnswer("I want to support the blood donation camp.");
        if (hasRadioAnswers) {
            Assert.assertTrue(surveyPage.radioAnswers.stream().anyMatch(WebElement::isSelected),
                    "No radio answer was selected");
        }
        if (hasTextAnswers) {
            Assert.assertEquals(surveyPage.textAnswers.get(0).getText(),
                    "I want to support the blood donation camp.");
        }
        surveyPage.navigateBackToSurveyList();
    }

    @Test(priority = 10, description = "Answer all questions and submit successfully")
    public void verifyCompletedSurveySubmission() {
        surveyPage.openSurveyList();
        surveyPage.openFirstSurvey();
        surveyPage.answerAllQuestions();
        surveyPage.submitSurvey();
        Assert.assertTrue(surveyPage.isSurveyPageVisible(), "Did not return to Survey page");
        //surveyPage.clickMessageOk();
        //surveyPage.navigateBackToSurveyList();
    }
}
