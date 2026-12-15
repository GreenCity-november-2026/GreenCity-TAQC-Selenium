package com.greencity.ui.news;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsCardBookmarkTest extends BaseTestRunner {

    private static final String TITLE = "News for comment testing";

    @Test
    void guestBookmarkOpensSignInAndCardOpensArticle() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());

        list.getFilterBar().search(TITLE);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getCards().stream().anyMatch(card -> TITLE.equals(card.getTitle())));

        AuthModal modal = list.getCard(TITLE).openBookmark();
        assertEquals("Welcome back!", modal.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/?$"));

        modal.close();
        if (!driver.getCurrentUrl().matches(".*#/greenCity/news/?$")) {
            list.open();
            assertTrue(list.isLoaded());
            list.getFilterBar().search(TITLE);
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                    list.getCards().stream().anyMatch(card -> TITLE.equals(card.getTitle())));
        }
        NewsDetailPage article = list.getCard(TITLE).open();
        assertTrue(article.isLoaded());
        assertEquals(TITLE, article.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/\\d+$"));
    }
}
