package com.greencity.ui.news;

import com.greencity.ui.page.news.NewsListPage;
import com.greencity.utils.UiText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIf(
        value = "com.greencity.ui.news.RegisteredEcoNewsBase#registeredEnglishRun",
        disabledReason = "Requires -Pauthorized -Dui.language=En"
)
public class RegisteredEcoNewsLandingTest extends RegisteredEcoNewsBase {

    private final UiText text = new UiText("En");

    @Test
    @Tag("P0")
    @Tag("smoke")
    @DisplayName("TC-P0-NEWS-03. Registered user opens Eco news")
    void opensEcoNewsFromHeader() {
        var header = homePage.getHeader();

        assertAll("Registered header",
                () -> assertFalse(header.isSignInVisible(),
                        "Sign in is visible"),
                () -> assertFalse(header.isSignUpVisible(),
                        "Sign up is visible")
        );

        NewsListPage news = header.openEcoNews();

        assertTrue(news.isLoaded(), "Eco news did not load");

        assertAll("Eco news",
                () -> assertTrue(
                        driver.getCurrentUrl().endsWith("#/greenCity/news"),
                        driver.getCurrentUrl()),

                () -> assertEquals(
                        text.get("homepage.eco-news.title"),
                        news.getPageTitle()),

                () -> assertTrue(
                        news.getHeader().isEcoNewsActive(),
                        "Inactive Eco news link"),

                () -> assertFalse(
                        news.getFilterBar().getTags().getTags().isEmpty(),
                        "Missing filters"),

                () -> assertTrue(
                        news.isItemCounterVisible(),
                        "Missing counter"),

                () -> assertTrue(
                        news.getLoadedItemsCount() > 0,
                        "Empty counter"),

                () -> assertTrue(
                        news.isViewToggleVisible(),
                        "Missing view toggle"),

                () -> assertTrue(
                        news.isGalleryView(),
                        "Expected gallery by default"),

                () -> assertFalse(
                        news.getCards().isEmpty(),
                        "Missing cards"),

                () -> assertTrue(
                        news.getFilterBar().isCreateAvailable(),
                        "Missing create button")
        );
    }
}