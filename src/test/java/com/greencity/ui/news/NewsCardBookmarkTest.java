package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsCardBookmarkTest extends BaseTestRunner {

    private static final String TITLE = "News for comment testing";
    private static final By AUTH_MODAL = By.cssSelector("app-auth-modal");
    private static final By CLOSE_AUTH = By.cssSelector("app-auth-modal a.close-modal-window");

    @Test
    void guestBookmarkOpensSignInAndCardOpensArticle() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());

        list.getFilterBar().search(TITLE);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getCards().stream().anyMatch(card -> TITLE.equals(card.getTitle())));

        NewsCard card = list.getCard(TITLE);
        AuthModal modal = card.openBookmark();
        assertEquals("Welcome back!", modal.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/?$"));

        WebElement close = driver.findElement(CLOSE_AUTH);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click()", close);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(
                ExpectedConditions.invisibilityOfElementLocated(AUTH_MODAL));
        NewsDetailPage article = card.open();
        assertTrue(article.isLoaded());
        assertEquals(TITLE, article.getTitle());
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/\\d+$"));
    }
}