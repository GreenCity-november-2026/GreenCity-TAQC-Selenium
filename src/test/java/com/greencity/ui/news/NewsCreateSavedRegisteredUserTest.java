package com.greencity.ui.news;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.CreateEditNewsPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsCreateSavedRegisteredUserTest extends BaseTestRunner {

    @Test
    @DisplayName("TC-P0-NEWS-04. Registered user opens create and saved news")
    void registeredUserOpensCreateAndSavedNews() {
        // Preconditions
        homePage.getHeader().selectLanguage("En");
        if (!testValueProvider.isAuthorizedUser()) {
            signIn();
        }
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());
        WebDriverWait pageWait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Step 1: click the create button
        pageWait.until(d -> list.getFilterBar().isCreateAvailable());
        CreateEditNewsPage form = list.getFilterBar().openCreate();
        assertTrue(form.isLoaded());
        pageWait.until(d -> !form.getFormTitle().isBlank());
        assertEquals("Create news", form.getFormTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/create-news/?$"), driver.getCurrentUrl());

        // Step 2: return to the list
        NewsListPage listAgain = new NewsListPage(driver).open();
        assertTrue(listAgain.isLoaded());

        // Step 3: click the saved-news control
        NewsListPage saved = listAgain.getHeader().openSaved();
        pageWait.until(d -> saved.isSavedMode());
        assertEquals("Saved", saved.getSavedTabs().getTitle());
        pageWait.until(d -> saved.getSavedTabs().isNewsTabActive());
        assertFalse(AuthModal.isShown(driver), "Sign in must not open");
    }

    private void signIn() {
        AuthModal modal = homePage.getHeader().openSignIn();
        modal.signIn(testValueProvider.getUserEmail(), testValueProvider.getUserPassword());
        assertFalse(modal.isOpen(), "Sign in failed: " + modal.getError());
    }
}
