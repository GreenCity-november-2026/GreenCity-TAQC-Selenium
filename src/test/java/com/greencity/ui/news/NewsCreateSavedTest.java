package com.greencity.ui.news;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.CreateEditNewsPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsCreateSavedTest extends BaseTestRunner {

    private static final String CREATE_NEWS = "#/greenCity/news/create-news";
    private static final String FORM_TITLE = "Create news";

    @Test
    void guestHasNoCreateButtonAndSavedOpensSignIn() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());
        assertFalse(list.getFilterBar().isCreateAvailable());

        CreateEditNewsPage form = list.getFilterBar().openCreateAsGuest();
        assertTrue(form.isLoaded());
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                !form.getFormTitle().isBlank());
        assertEquals(FORM_TITLE, form.getFormTitle());
        assertTrue(driver.getCurrentUrl().matches(".*" + CREATE_NEWS + "/?$"));

        NewsListPage back = new NewsListPage(driver).open();
        assertTrue(back.isLoaded());
        AuthModal modal = back.getFilterBar().openSaved();
        assertEquals("Welcome back!", modal.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/?$"));
    }
}
