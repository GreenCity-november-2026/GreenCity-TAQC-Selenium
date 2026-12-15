package com.greencity.ui.testrunners;

import com.greencity.ui.container.home.SubscribeForm;
import com.greencity.ui.utils.QrCodeReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class NewsletterSubscriptionTest extends BaseTestRunner {
    private static final String SUBSCRIBE_BUTTON = "Subscribe!";
    private static final String SUBSCRIBE_MESSAGE_SUCCESS = "You successfully subscribed to the newsletter";
    private static final String SUBSCRIBE_MESSAGE_UNSUCCESS = "You are already subscribed";
    private static final String SUBSCRIBED_EMAIL = "iruska.m2@gmail.com";
    private static final String HEADING = "Receive interesting news";
    private static final String PIECE_OF_DESCRIPTION = "Subscribe for our newsletter";
    private static final String DEFAULT_PLACEHOLDER = "Enter your email";
    private static final String URL_FROM_QR_CODE =
            "https://ita-social-projects.github.io/GreenCityClient/#/auth/sign-up";
    private static final String EMPTY_STRING = "";
    private static final String INVALID_EMAIL = "invalid-email";

    private SubscribeForm subscribeForm;

    @BeforeEach
    void openSubscribeForm() {
        //Preconditions: guest, language En, #/greenCity is opened
        homePage.getHeader().selectLanguage("En");
        assertTrue(homePage.isLoaded(), "Home page is not loaded");
        subscribeForm = homePage.getSubscribe();
    }

    @Test
    @Tag("P1")
    @Tag("functional")
    @DisplayName("TC-P1-NSL-02. Newsletter with a valid email")
    void guestSubscribesWithValidEmail() {
        //Step 1-2 -Enter the unique valid email and click "Subscribe!"
        subscribeForm.subscribe(uniqueEmail());

        // Expected: a success snackbar and the "Subscribe!" label
        assertFalse(subscribeForm.getSuccessMessage().isBlank(), "Snackbar message is empty");
        assertEquals(SUBSCRIBE_MESSAGE_SUCCESS, subscribeForm.getSuccessMessage(),
                "Snackbar message is incorrect");
    }

    @Test
    @Tag("P1")
    @Tag("functional")
    @DisplayName("TC-P1-NSL-01. Newsletter with an invalid email")
    void guestSubscribesWithInvalidEmail() {
        //Step 1 - Check the heading, description, QR image, placeholder, and Subscribe!

        // Check QR code
        String content = subscribeForm.getQrCodeContent();
        assertEquals(URL_FROM_QR_CODE, content, "QR code content mismatch!");

        //Check header
        String header = subscribeForm.getHeaderText();
        assertFalse(header.isBlank(), "Header is empty");
        assertTrue(header.contains(HEADING), "Text of heading mismatch");

        //Check description
        String description = subscribeForm.getDescriptionText();
        assertFalse(description.isBlank(), "Description is empty");
        assertTrue(description.contains(PIECE_OF_DESCRIPTION), "Text of description mismatch");

        //Check placeholder
        String placeholder = subscribeForm.getPlaceholder();
        String text = subscribeForm.getTextOfInput();
        assertEquals(DEFAULT_PLACEHOLDER, placeholder, "Text of default placeholder mismatch: " +
                "Expected: '" + DEFAULT_PLACEHOLDER + "', but Actual: '" + placeholder + "'.");
        assertTrue(text.isBlank(), "Default text of input is not blank: '" + text + "'.");

        //Check placeholder after some text was sent
        subscribeForm.enterEmail(SUBSCRIBED_EMAIL);
        String placeholder_after_send = subscribeForm.getPlaceholder();
        String text_after_send = subscribeForm.getTextOfInput();
        assertEquals(DEFAULT_PLACEHOLDER, placeholder_after_send, "Text of default placeholder mismatch: " +
                "Expected: '" + DEFAULT_PLACEHOLDER + "', but Actual: '" + placeholder_after_send + "'.");
        assertEquals(SUBSCRIBED_EMAIL, text_after_send, "Default text of input mismatch: '"
                + text_after_send + "'.");

        // Check 'Subscribe!' button
        assertEquals(SUBSCRIBE_BUTTON, subscribeForm.getSubscribeButtonText(),
                "Submit button text is incorrect");

        //Step 2 - Submit an empty email
        subscribeForm.subscribe(EMPTY_STRING);
        String placeholder_after_empty = subscribeForm.getPlaceholder();
        String text_after_empty = subscribeForm.getTextOfInput();
        assertEquals(DEFAULT_PLACEHOLDER, placeholder_after_empty, "Text of default placeholder mismatch: " +
                "Expected: '" + DEFAULT_PLACEHOLDER + "', but Actual: '" + placeholder_after_empty + "'.");
        assertEquals(EMPTY_STRING, text_after_empty, "Default text of input mismatch: '"
                + text_after_empty + "'.");
        assertFalse(subscribeForm.getValidationError().isEmpty(), "Validation error is not visible");
        assertFalse(subscribeForm.isSuccessMessageDisplayed(), "Success Snackbar message is visible");

        //Step 3 - Submit not-an-email
        subscribeForm.subscribe(INVALID_EMAIL);
        String placeholder_after_invalid = subscribeForm.getPlaceholder();
        String text_after_invalid = subscribeForm.getTextOfInput();
        assertEquals(DEFAULT_PLACEHOLDER, placeholder_after_invalid, "Text of default placeholder mismatch: " +
                "Expected: '" + DEFAULT_PLACEHOLDER + "', but Actual: '" + placeholder_after_invalid + "'.");
        assertEquals(INVALID_EMAIL, text_after_invalid, "Default text of input mismatch: '"
                + text_after_invalid + "'.");
        assertFalse(subscribeForm.getValidationError().isEmpty(), "Validation error is not visible");
        assertFalse(subscribeForm.isSuccessMessageDisplayed(), "Success Snackbar message is visible");
    }

    @Test
    @Tag("P1")
    @Tag("functional")
    @DisplayName("TC-P1-NSL-03. Newsletter with the already registered valid email")
    void guestRepeatSubscriptionsWithAlreadyRegisteredEmail() {
        //Step 1  - Enter the unique valid email and click "Subscribe!"
        String email = uniqueEmail();
        subscribeForm.subscribe(email);

        assertFalse(subscribeForm.getSuccessMessage().isBlank(), "Snackbar message is empty");
        assertEquals(SUBSCRIBE_MESSAGE_SUCCESS, subscribeForm.getSuccessMessage(),
                "Snackbar message is incorrect");

        //Clear Post-conditions
        subscribeForm.waitUntilMessageDisappears();

        //Step 2 - Repeat subscription again with already registered valid email.
        subscribeForm.subscribe(email);
        assertTrue(subscribeForm.isSuccessMessageDisplayed(), "Success Snackbar message is not visible");
        assertEquals(SUBSCRIBE_MESSAGE_UNSUCCESS, subscribeForm.getSuccessMessage(),
                "Snackbar message is incorrect");
        assertTrue(subscribeForm.getValidationError().isEmpty(), "Validation error is visible");
    }

    private String uniqueEmail() {
        return "greencity.sub." + UUID.randomUUID() + "@example.com";
    }
}