package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.page.news.NewsListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.util.List;
import java.util.Locale;

@EnabledIf(
        value = "com.greencity.ui.news.RegisteredEcoNewsBase#registeredEnglishRun",
        disabledReason = "Requires -Pauthorized -Dui.language=En"
)
public class RegisteredEcoNewsSearchTest extends RegisteredEcoNewsBase {

    @Test
    @Tag("P1")
    @DisplayName("TC-P1-NFL-04. Registered user searches and clears")
    void searchesAndClears() {
        NewsListPage news = openNews();

        int before = news.getLoadedItemsCount();

        List<String> original = waitForFeed("Initial news titles")
                .until(d -> {
                    List<String> titles = titlesOf(news);

                    return !titles.isEmpty()
                            && titles.stream().noneMatch(String::isBlank)
                            ? titles : null;
                });

        String query = "News for comment testing";

        var bar = news.getFilterBar();

        bar.search(query);

        waitForFeed("Fewer results matching " + query)
                .until(d -> {
                    int count = news.getItemsCount();

                    if (count <= 0 || count >= before) {
                        return false;
                    }

                    List<String> titles = titlesOf(news);

                    return !titles.isEmpty()
                            && titles.stream().allMatch(title ->
                            title.toLowerCase(Locale.ROOT)
                                    .contains(query.toLowerCase(Locale.ROOT)));
                });

        bar.clearSearch();

        waitForFeed("Restore the original count and titles")
                .until(d ->
                        bar.getSearchText().isEmpty()
                                && news.getItemsCount() == before
                                && original.equals(titlesOf(news)));
    }

    private List<String> titlesOf(NewsListPage news) {
        return news.getCards().stream()
                .map(NewsCard::getTitle)
                .toList();
    }
}