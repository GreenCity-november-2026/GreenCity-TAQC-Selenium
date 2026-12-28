package com.greencity.ui.news;

import com.greencity.ui.component.OptionalFind;
import com.greencity.ui.page.news.CreateEditNewsPage;
import com.greencity.ui.page.news.NewsDetailPage;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsPublishDeleteTest extends BaseTestRunner {

    private static final By CROP_SUBMIT = By.cssSelector("app-create-edit-news .cropper-buttons button.primary-global-button");
    private static final By DELETE_BUTTON = By.cssSelector("app-eco-news-detail button.delete-news-button");
    private static final By DELETE_CONFIRM = By.cssSelector("app-dialog-pop-up button.primary-global-button");

    @Test
    void registeredUserPublishesAndDeletesOwnNews() throws IOException {
        String title = uniqueTitle();
        homePage.getHeader().selectLanguage("En");
        homePage.getHeader().openSignIn().signIn(
                testValueProvider.getUserEmail(),
                testValueProvider.getUserPassword());

        NewsListPage list = new NewsListPage(driver).open();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getFilterBar().isCreateAvailable());
        CreateEditNewsPage form = list.getFilterBar().openCreate();
        form.setTitle(title);
        form.selectTag("News");
        form.setContent("Short body for the publish and delete test.");
        form.uploadImage(testImage());
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(CROP_SUBMIT)).click();

        NewsDetailPage preview = form.preview();
        assertEquals(title, preview.getTitle());
        assertTrue(driver.getCurrentUrl().contains("#/greenCity/news/preview"));

        preview.publish();
        NewsListPage published = new NewsListPage(driver);
        published.isLoaded();
        published.getFilterBar().search(title);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                published.getCards().stream().anyMatch(card -> title.equals(card.getTitle())));

        NewsDetailPage article = published.getCard(title).open();
        assertEquals(title, article.getTitle());
        assertTrue(article.getAuthor().contains(testValueProvider.getUserName()));
        assertTrue(driver.getCurrentUrl().matches(".*#/greenCity/news/\\d+$"));
        assertTrue(article.canEdit());
        assertNotNull(OptionalFind.displayed(driver, DELETE_BUTTON));

        article.delete();
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(DELETE_CONFIRM)).click();
        NewsListPage afterDelete = new NewsListPage(driver);
        afterDelete.isLoaded();
        afterDelete.getFilterBar().search(title);
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                afterDelete.getCards().stream().noneMatch(card -> title.equals(card.getTitle())));
    }

    private static String uniqueTitle() {
        StringBuilder title = new StringBuilder("News ");
        long value = System.currentTimeMillis();
        while (value > 0) {
            title.append((char) ('a' + value % 26));
            value /= 26;
        }
        return title.toString();
    }

    private static String testImage() throws IOException {
        Path file = Files.createTempFile("news-", ".png");
        ImageIO.write(new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB), "png", file.toFile());
        file.toFile().deleteOnExit();
        return file.toAbsolutePath().toString();
    }
}
