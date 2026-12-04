package com.greencity.ui.news;

import com.greencity.ui.component.OptionalFind;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsArticlePageTest extends BaseTestRunner {

    private static final String ARTICLE = "#/greenCity/news/13193";
    private static final By TWITTER = By.cssSelector("img.news-links-img[alt='twitter']");
    private static final By LINKEDIN = By.cssSelector("img.news-links-img[alt='linkedin']");
    private static final By FACEBOOK = By.cssSelector("img.news-links-img[alt='facebook']");
    private static final By COMMENTS_COUNT = By.cssSelector("app-comments-container #total-count");
    // test
    @Test
    void guestSeesStableNewsArticle() {
        homePage.getHeader().selectLanguage("En");
        String origin = driver.getCurrentUrl().replaceAll("#.*", "");
        driver.get(origin + "#/greenCity/news");
        assertTrue(new NewsListPage(driver).isLoaded());
        driver.get(origin + ARTICLE);
        NewsDetailPage article = new NewsDetailPage(driver);
        assertTrue(article.isLoaded());
        assertEquals("News for comment testing", article.getTitle());
        assertFalse(article.getText().isBlank());
        assertFalse(article.getContent().getDate().isBlank());
        assertFalse(article.getAuthor().isBlank());
        WebDriverWait pageWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        assertNotNull(pageWait.until(ExpectedConditions.visibilityOfElementLocated(TWITTER)));
        assertNotNull(pageWait.until(ExpectedConditions.visibilityOfElementLocated(LINKEDIN)));
        assertNotNull(pageWait.until(ExpectedConditions.visibilityOfElementLocated(FACEBOOK)));
        assertFalse(article.getRelated().getTitle().isBlank());
        assertFalse(article.getRelated().getCards().isEmpty());
        assertNotNull(OptionalFind.displayed(driver, COMMENTS_COUNT));
        assertTrue(article.getComments().getCount() >= 0);
        assertFalse(article.canEdit());
        NewsListPage list = article.back();
        assertTrue(list.isLoaded());
    }
}
