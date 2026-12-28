package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.component.OptionalFind;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsLikeRelatedTest extends BaseTestRunner {

    private static final String ARTICLE = "#/greenCity/news/13193";
    private static final By LIKE = By.cssSelector("img.news_like");
    private static final By LIKE_DISABLED = By.cssSelector("img.news_like.disable");
    private static final By AUTH_MODAL = By.cssSelector("app-auth-modal");

    @Test
    void registeredUserLikesNewsAndOpensRelatedNews() {
        homePage.getHeader().selectLanguage("En");
        homePage.getHeader().openSignIn().signIn(
                testValueProvider.getUserEmail(),
                testValueProvider.getUserPassword());

        String origin = driver.getCurrentUrl().replaceAll("#.*", "");
        driver.get(origin + ARTICLE);
        NewsDetailPage article = new NewsDetailPage(driver);
        assertTrue(article.isLoaded());
        assertEquals("News for comment testing", article.getTitle());
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                OptionalFind.displayed(driver, LIKE) != null);
        assertNull(OptionalFind.displayed(driver, LIKE_DISABLED));

        boolean liked = article.getContent().isLiked();
        try {
            article.getContent().like();
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                    article.getContent().isLiked() != liked);
            assertNull(OptionalFind.displayed(driver, AUTH_MODAL));
            assertTrue(driver.getCurrentUrl().contains("/news/13193"));

            article.getContent().like();
            new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                    article.getContent().isLiked() == liked);

            new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                    !article.getRelated().getCards().isEmpty());
            NewsCard related = article.getRelated().getCards().get(0);
            String relatedTitle = related.getTitle();
            NewsDetailPage opened = related.open();
            assertTrue(opened.isLoaded());
            assertEquals(relatedTitle, opened.getTitle());
            assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/\\d+$"));
            assertFalse(driver.getCurrentUrl().contains("/news/13193"));
        } finally {
            if (driver.getCurrentUrl().contains("/news/13193")
                    && article.getContent().isLiked() != liked) {
                article.getContent().like();
            }
        }
    }
}
