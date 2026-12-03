package com.greencity.ui.testrunners;

import com.greencity.ui.container.home.HomeHero;
import com.greencity.ui.modal.auth.AuthModal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GreenCity Home: hero block")
public class GreenCityHomeHeroTest extends BaseTestRunner {

    private static final String EXPECTED_H1 = "A new way to cultivate useful habits";
    private static final String START_BTN_TEXT = "Start forming a habit!";
    private static final String SIGN_IN_TITLE = "Welcome back!";

    @Test
    @Tag("smoke")
    @Tag("P0")
    @DisplayName("TC-P0-HOME-01. Hero and Start forming a habit")
    void heroBlockAndStartFormingHabitOpenSignIn() {
        homePage.getHeader().selectLanguage("En");
        HomeHero hero = homePage.getHero();
        String description = hero.getDescription();

        assertAll("Hero block",
                () -> assertEquals(EXPECTED_H1, hero.getTitle(), "H1 text"),
                () -> assertTrue(description != null && !description.isBlank(), "Hero description text"),
                () -> assertTrue(hero.isIllustrationDisplayed(), "Hero illustration is visible"),
                () -> assertEquals(START_BTN_TEXT, hero.getStartButtonText(), "Start button text")
        );

        AuthModal signIn = hero.startHabitAsGuest().waitUntilSignInOpen();

        assertAll("Sign in from the hero",
                () -> assertTrue(signIn.isOpen(), "Sign in modal is visible"),
                () -> assertEquals(SIGN_IN_TITLE, signIn.getTitle(), "Sign in modal title")
        );
    }
}
