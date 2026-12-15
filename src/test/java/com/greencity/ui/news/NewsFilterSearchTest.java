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

    @Test
    void guestFiltersByEducationThenEvents() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());

        int countBefore = list.getItemsCount();
        assertEquals(List.of("News", "Events", "Education", "Initiatives", "Ads"), list.getFilterBar().getTags().getTags());

        list.getFilterBar().getTags().select("Education");
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getItemsCount() != countBefore
                        && selectedAre(list, "Education")
                        && cardsMatch(list, "Education"));

        int educationCount = list.getItemsCount();
        list.getFilterBar().getTags().select("Events");
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getItemsCount() != educationCount
                        && selectedAre(list, "Education", "Events")
                        && cardsMatch(list, "Education", "Events")
                        && hasCardWithout(list, "Events", "Education")
                        && newestFirst(list));
    }

    private static boolean selectedAre(NewsListPage list, String... tags) {
        List<String> selected = list.getFilterBar().getTags().getSelectedTags().stream()
                .map(String::toLowerCase)
                .filter(value -> !value.isBlank())
                .distinct()
                .toList();
        List<String> expected = Arrays.stream(tags).map(String::toLowerCase).distinct().toList();
        return selected.size() == expected.size() && selected.containsAll(expected);
    }

    private static boolean cardsMatch(NewsListPage list, String... tags) {
        List<NewsCard> cards = list.getCards();
        return !cards.isEmpty() && cards.stream().allMatch(card ->
                Arrays.stream(tags).anyMatch(tag -> hasTag(card, tag)));
    }

    private static boolean hasCardWithout(NewsListPage list, String tag, String excluded) {
        return list.getCards().stream().anyMatch(card -> hasTag(card, tag) && !hasTag(card, excluded));
    }

    private static boolean hasTag(NewsCard card, String tag) {
        return card.getTags().stream().anyMatch(value -> value.equalsIgnoreCase(tag));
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
