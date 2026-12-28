package com.greencity.ui.news;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsArticleRegisteredUserTest extends BaseTestRunner {

    private static final String ARTICLE = "#/greenCity/news/13193";

    @Test
    @DisplayName("TC-P1-NDT-03. Registered user reads a news article")
    void registeredUserReadsNewsArticle() {
        // Preconditions
        homePage.getHeader().selectLanguage("En");
        if (!testValueProvider.isAuthorizedUser()) {
            signIn();
        }
        assertTrue(new NewsListPage(driver).open().isLoaded());
        String origin = driver.getCurrentUrl().replaceAll("#.*", "");
        driver.get(origin + ARTICLE);
        NewsDetailPage article = new NewsDetailPage(driver);
        assertTrue(article.isLoaded());

        // Step 1: title, text, date, author
        assertEquals("News for comment testing", article.getTitle());
        assertFalse(article.getText().isBlank(), "News text is empty");
        assertFalse(article.getContent().getDate().isBlank(), "Date is empty");
        assertFalse(article.getAuthor().isBlank(), "Author is empty");

        // Step 2: share icons, related news, comments, like
        WebDriverWait pageWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        pageWait.until(d -> article.hasShareLinks());
        pageWait.until(d -> "May be interesting for you".equals(article.getRelated().getTitle()));
        pageWait.until(d -> article.getComments().hasRenderedCount());
        pageWait.until(d -> article.getContent().isLikeEnabled());

        // Step 3: the user is not the author
        assertFalse(article.canEdit(), "Edit must be hidden");
        assertFalse(article.canDelete(), "Delete must be hidden");

        // Step 4: Back to News
        NewsListPage list = article.back();
        assertTrue(list.isLoaded());
    }

    private void signIn() {
        AuthModal modal = homePage.getHeader().openSignIn();
        modal.signIn(testValueProvider.getUserEmail(), testValueProvider.getUserPassword());
        assertFalse(modal.isOpen(), "Sign in failed: " + modal.getError());
    }
}