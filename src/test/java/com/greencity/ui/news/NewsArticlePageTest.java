package com.greencity.ui.news;

import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsArticlePageTest extends BaseTestRunner {

    private static final String ARTICLE = "#/greenCity/news/13193";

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
        pageWait.until(driver -> article.hasShareLinks());
        assertFalse(article.getRelated().getTitle().isBlank());
        assertFalse(article.getRelated().getCards().isEmpty());
        pageWait.until(driver -> article.getComments().hasRenderedCount());
        assertFalse(article.canEdit());
        NewsListPage list = article.back();
        assertTrue(list.isLoaded());
    }
}
