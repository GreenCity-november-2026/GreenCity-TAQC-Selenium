package com.greencity.ui.news;

import com.greencity.ui.component.OptionalFind;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsGalleryListTest extends BaseTestRunner {

    private static final DateTimeFormatter NEWS_DATE = DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);
    private static final By LIST_CONTROL = By.cssSelector("app-change-view-button span[aria-label='list view']");

    @Test
    void guestSwitchesGalleryAndList() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());
        assertTrue(list.isGalleryView());
        assertTrue(newestFirst(list));

        int count = list.getItemsCount();
        list.showList();
        assertTrue(OptionalFind.hasClass(OptionalFind.displayed(driver, LIST_CONTROL), "btn-bars-active"));
        assertEquals(count, list.getItemsCount());

        list.showGallery();
        assertTrue(list.isGalleryView());
    }

    @Test
    void registeredUserSwitchesGalleryAndList() {
        homePage.getHeader().selectLanguage("En");
        homePage.getHeader().openSignIn().signIn(
                testValueProvider.getUserEmail(),
                testValueProvider.getUserPassword());

        NewsListPage list = new NewsListPage(driver).open();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getFilterBar().isCreateAvailable());
        assertTrue(list.isGalleryView());
        assertTrue(newestFirst(list));

        int count = list.getItemsCount();
        list.showList();
        assertTrue(OptionalFind.hasClass(OptionalFind.displayed(driver, LIST_CONTROL), "btn-bars-active"));
        assertEquals(count, list.getItemsCount());

        list.showGallery();
        assertTrue(list.isGalleryView());
    }

    private static boolean newestFirst(NewsListPage list) {
        try {
            List<LocalDate> dates = list.getCards().stream()
                    .map(card -> LocalDate.parse(card.getDate(), NEWS_DATE))
                    .toList();
            for (int i = 1; i < dates.size(); i++) {
                if (dates.get(i).isAfter(dates.get(i - 1))) {
                    return false;
                }
            }
            return !dates.isEmpty();
        } catch (DateTimeParseException ex) {
            return false;
        }
    }
}
