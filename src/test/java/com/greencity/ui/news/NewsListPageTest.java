package com.greencity.ui.news;

import com.greencity.ui.component.NewsCard;
import com.greencity.ui.page.news.NewsListPage;
import com.greencity.ui.testrunners.BaseTestRunner;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class NewsListPageTest extends BaseTestRunner {
    private static final String QUERY = "News for comment testing";
    // test 21
    @Test
    void guestSearchAndClearRestoresIt() {
        homePage.getHeader().selectLanguage("En");
        NewsListPage list = new NewsListPage(driver).open();
        assertTrue(list.isLoaded());
        int countBefore = list.getItemsCount();
        List<String> titlesBefore = titlesOf(list);
        list.getFilterBar().search(QUERY);
        assertTrue(QUERY.equals(list.getFilterBar().getSearchText()));

        // проблемка
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver -> {
            List<String> titles = titlesOf(list);
            return list.getItemsCount() < countBefore
                    && !titles.isEmpty()
                    && titles.stream().allMatch(title -> title.contains(QUERY));
        });
        list.getFilterBar().clearSearch();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(driver ->
                list.getItemsCount() == countBefore && titlesOf(list).equals(titlesBefore));
        assertTrue(list.getFilterBar().getSearchText().isEmpty());
    }
    private static List<String> titlesOf(NewsListPage list) {
        return list.getCards().stream().map(NewsCard::getTitle).toList();
    }
}
