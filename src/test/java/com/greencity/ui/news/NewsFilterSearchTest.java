package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsFilterSearchTest extends BaseTestRunner {
    private static final DateTimeFormatter NEWS_DATE = DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);
        // test
    @Test
    void guestFiltersByEducationThenEvents() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());

        int countBefore = list.getItemsCount();
        assertEquals(List.of("News", "Events", "Education", "Initiatives", "Ads"), list.getFilterBar().getTags().getTags());

        list.getFilterBar().getTags().select("Education");
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getItemsCount() != countBefore && cardsMatch(list, "Education"));

        list.getFilterBar().getTags().select("Events");
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                cardsMatch(list, "Education", "Events") && newestFirst(list));
    }

    private static boolean cardsMatch(NewsListPage list, String... tags) {
        List<NewsCard> cards = list.getCards();
        return !cards.isEmpty() && cards.stream().allMatch(card ->
                Arrays.stream(tags).anyMatch(tag ->
                        card.getTags().stream().anyMatch(value -> value.equalsIgnoreCase(tag))));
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
