package com.greencity.ui.news;

import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import com.greencity.utils.TestValueProvider;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("authorized")
abstract class RegisteredEcoNewsBase extends BaseTestRunner {

    static boolean registeredEnglishRun() {
        TestValueProvider config = new TestValueProvider();

        return config.isAuthorizedUser()
                && "En".equals(config.getUiLanguage());
    }

    protected NewsListPage openNews() {
        NewsListPage news = new NewsListPage(driver).open();

        assertTrue(news.isLoaded(), "Eco news did not load");

        return news;
    }

    protected WebDriverWait waitForFeed(String message) {
        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        wait.ignoring(StaleElementReferenceException.class)
                .withMessage(message);

        return wait;
    }
}