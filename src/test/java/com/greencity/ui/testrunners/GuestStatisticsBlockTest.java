package com.greencity.ui.testrunners;

import com.greencity.ui.component.home.StatRow;
import com.greencity.ui.container.home.HomeStats;
import com.greencity.ui.modal.auth.AuthModal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GuestStatisticsBlockTest extends BaseTestRunner {
    private static final String BAGS = "bags";
    private static final String CUPS = "cups";
    private static final String BAGS_QUESTION = "And how many packages did you not take today?";
    private static final String CUPS_QUESTION = "And how many cups did you not throw away today?";
    private static final String START_HABIT_BUTTON = "Start forming a habit!";
    private static final String SIGN_IN_TITLE = "Welcome back!";

    @Test
    @Tag("P1")
    @Tag("functional")
    @DisplayName("TC-P1-STAT-01. Statistics block")
    void statisticsRowsOpenSignInForGuest() {
        //Preconditions: language -English, role - Guest
        homePage.getHeader().selectLanguage("En");
        assertTrue(homePage.isLoaded(), "Home Page is not opened");

        //Step 1 - Scroll to the Statistics block
        HomeStats stats = homePage.getStats();
        stats.scrollToElementJs(stats.getRootElement());
        checkRow(stats.getRow(BAGS), BAGS_QUESTION);
        checkRow(stats.getRow(CUPS), CUPS_QUESTION);

        //Step 2 - Click "Start forming a habit!" on the Bags row
        AuthModal modal = stats.getRow(BAGS).startHabitAsGuest().waitUntilSignInOpen();
        assertEquals(SIGN_IN_TITLE, modal.getTitle(), "Sign In title after the Bags row button mismatch");

        //Step 3 - Close the modal
        modal.close();
        assertFalse(modal.isOpen(), "Sing In modal is still opened");

        //Step 4 - Click "Start forming a habit!" on the Cups row
        modal = stats.getRow(CUPS).startHabitAsGuest().waitUntilSignInOpen();
        assertEquals(SIGN_IN_TITLE, modal.getTitle(), "Sign In title after the Cups row button mismatch");
    }

    private void checkRow(StatRow row, String expectedQuestion) {
        assertTrue(row.isDisplayed(), "Row is not visible");
        assertEquals(expectedQuestion, row.getQuestion(), "Row question mismatch");
        assertEquals(START_HABIT_BUTTON, row.getStartHabitButtonText(), "Row button text mismatch");
    }
}