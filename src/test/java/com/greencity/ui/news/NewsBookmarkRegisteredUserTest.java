package com.greencity.ui.news;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsBookmarkRegisteredUserTest extends BaseTestRunner {

    private static final String TITLE = "News for comment testing";

    private boolean bookmarked = false;

    @Test
    @DisplayName("TC-P1-NVW-04. Registered user bookmarks a card")
    void registeredUserBookmarksCard() {
        // Preconditions
        homePage.getHeader().selectLanguage("En");
        if (!testValueProvider.isAuthorizedUser()) {
            signIn();
        }
        NewsListPage list = openMainListAndFindCard();
        if (list.getCard(TITLE).isFavorite()) {
            setBookmark(list, false);
        }

        // Step 1: bookmark the card
        bookmarked = true;
        setBookmark(list, true);
        assertFalse(AuthModal.isShown(driver), "Bookmark must not open Sign in");

        // Step 2: open saved news
        list.getHeader().openSaved();
        driver.navigate().refresh();
        NewsListPage saved = new NewsListPage(driver);
        waitFor(saved::isSavedMode, "Saved news page is not opened");
        waitFor(() -> hasCard(saved), "Bookmarked title is not in saved news");

        // Step 3: remove the bookmark
        saved.getCard(TITLE).toggleFavorite();
        waitFor(() -> !hasCard(saved), "Title is still in saved news");
        bookmarked = false;

        // Step 4: open the card body from the main list
        NewsDetailPage article = openMainListAndFindCard().getCard(TITLE).open();
        assertTrue(article.isLoaded());
        assertEquals(TITLE, article.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/\\d+$"), driver.getCurrentUrl());
    }

    @AfterEach
    void removeBookmark() {
        if (!bookmarked) {
            return;
        }
        NewsListPage list = openMainListAndFindCard();
        if (list.getCard(TITLE).isFavorite()) {
            setBookmark(list, false);
        }
    }

    private NewsListPage openMainListAndFindCard() {
        new NewsListPage(driver).open();
        driver.navigate().refresh();
        NewsListPage list = new NewsListPage(driver);
        assertTrue(list.isLoaded());

        int countBefore = list.getLoadedItemsCount();
        list.getFilterBar().search(TITLE);
        waitFor(() -> list.getItemsCount() != countBefore && hasCard(list), "Card is not found: " + TITLE);
        return list;
    }

    private void setBookmark(NewsListPage list, boolean expected) {
        list.getCard(TITLE).toggleFavorite();
        waitFor(() -> list.getCard(TITLE).isFavorite() == expected, "Bookmark state must be " + expected);
    }

    private boolean hasCard(NewsListPage page) {
        return page.getCards().stream().anyMatch(card -> TITLE.equals(card.getTitle()));
    }

    private void waitFor(BooleanSupplier condition, String message) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .withMessage(message)
                .until(d -> condition.getAsBoolean());
    }

    private void signIn() {
        AuthModal modal = homePage.getHeader().openSignIn();
        modal.signIn(testValueProvider.getUserEmail(), testValueProvider.getUserPassword());
        assertFalse(modal.isOpen(), "Sign in failed: " + modal.getError());
    }
}