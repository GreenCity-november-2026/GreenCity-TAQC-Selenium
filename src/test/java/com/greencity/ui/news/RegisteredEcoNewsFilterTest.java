package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.utils.UiText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIf(
        value = "com.greencity.ui.news.RegisteredEcoNewsBase#registeredEnglishRun",
        disabledReason = "Requires -Pauthorized -Dui.language=En"
)
public class RegisteredEcoNewsFilterTest extends RegisteredEcoNewsBase {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("MMM d, uuuu", Locale.ENGLISH);

    private final UiText text = new UiText("En");

    @Test
    @Tag("P1")
    @DisplayName("TC-P1-NFL-03. Registered user filters by tags")
    void filtersByEducationAndEvents() {
        NewsListPage news = openNews();

        int before = news.getLoadedItemsCount();

        var tags = news.getFilterBar().getTags();

        String education = text.get("eco-news.tags.education");
        String events = text.get("eco-news.tags.events");

        assertEquals(
                List.of(
                        text.get("eco-news.tags.news"),
                        events,
                        education,
                        text.get("eco-news.tags.initiatives"),
                        text.get("eco-news.tags.ads")
                ),
                tags.getTags()
        );

        tags.select(education);

        int filtered = awaitTags(news, before, Set.of(education));

        tags.select(events);

        awaitTags(news, filtered, Set.of(education, events));

        List<LocalDate> dates = news.getCards().stream()
                .map(card -> LocalDate.parse(card.getDate(), DATE))
                .toList();

        assertFalse(dates.isEmpty(), "Missing filtered cards");

        assertEquals(
                dates.stream()
                        .sorted(Comparator.reverseOrder())
                        .toList(),
                dates,
                "Newest first"
        );
    }

    private int awaitTags(
            NewsListPage news,
            int previous,
            Set<String> expected
    ) {
        Integer result = waitForFeed("Selected tags and matching cards for " + expected)
                .until(d -> {
                    int count = news.getItemsCount();

                    if (count <= 0 || count == previous) {
                        return null;
                    }

                    Set<String> selected =
                            new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

                    selected.addAll(
                            news.getFilterBar().getTags().getSelectedTags()
                    );

                    if (!selected.equals(expected)) {
                        return null;
                    }

                    List<List<String>> cards = news.getCards().stream()
                            .map(NewsCard::getTags)
                            .toList();

                    boolean matches = !cards.isEmpty()
                            && cards.stream().allMatch(tags ->
                            tags.stream().anyMatch(selected::contains))
                            && expected.stream().allMatch(tag ->
                            cards.stream()
                                    .flatMap(List::stream)
                                    .anyMatch(tag::equalsIgnoreCase));

                    return matches ? count : null;
                });
        return Objects.requireNonNull(result);
    }
}