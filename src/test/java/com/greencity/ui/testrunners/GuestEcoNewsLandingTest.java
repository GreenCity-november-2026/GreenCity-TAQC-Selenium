package com.greencity.ui.testrunners;

import com.greencity.ui.component.footer.FooterComponent;
import com.greencity.ui.component.header.HeaderComponent;
import com.greencity.ui.page.homepage.HomePage;
import com.greencity.ui.page.news.NewsListPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GuestEcoNewsLandingTest extends BaseTestRunner {
    private static final String NEWS_HASH = "#/greenCity/news";
    private static final String ECO_NEWS_H1 = "Eco news";

    @Test
    @Tag("P0")
    @Tag("smoke")
    @DisplayName("TC-P0-NEWS-01. Eco news landing")
    void ecoNewsOpensFromHeaderAndReadAllNews() {
        //Preconditions: Role - Guest, #/greenCity, En selected
        homePage.getHeader().selectLanguage("En");
        assertTrue(homePage.isLoaded(), "Home Page is not loaded");

        //Step 1 - Click header Eco news
        NewsListPage fromHeader = homePage.getHeader().openEcoNews();
        assertEcoNewsLanding(fromHeader, "Header Eco news");

        //Step 2 - Return home
        HomePage home = fromHeader.getHeader().openHome();
        assertTrue(home.isLoaded(), "Home page is not loaded after returning");

        //Step 3 - Click 'Read All news'
        NewsListPage fromReadAll = home.getEcoNews().readAllNews();
        assertEcoNewsLanding(fromReadAll, "Click 'Read all news' button doesn't open Eco news page");
    }

    private void assertEcoNewsLanding(NewsListPage newsPage, String entry) {
        assertTrue(newsPage.isLoaded(), entry + " Eco news page is not loaded");

        HeaderComponent header = newsPage.getHeader();
        FooterComponent footer = newsPage.getFooter();

        assertTrue(driver.getCurrentUrl().endsWith(NEWS_HASH),
                entry + ": expected URL ends with " + NEWS_HASH + ", but was " +
                driver.getCurrentUrl());
        assertEquals(ECO_NEWS_H1, newsPage.getPageTitle(), entry + ": H1 differs");
        assertTrue(header.isEcoNewsActive(), entry + ": Eco news nav item is not active");

        List<String> tags = newsPage.getFilterBar().getTags().getTags();
        assertFalse(tags.isEmpty(), entry + ": filters are not visible");
        assertTrue(newsPage.isItemCounterVisible(), entry + ": items-found counter is not visible");
        assertTrue(newsPage.getLoadedItemsCount() > 0, entry + ": items-found counter is 0");
        assertTrue(newsPage.isViewToggleVisible(), entry + ": gallery/list toggle is not visible");
        assertFalse(newsPage.getCards().isEmpty(), entry + ": no news cards are visible");
        assertTrue(newsPage.isGalleryView(), entry + ": gallery is not the default view");

        assertTrue(header.isLogoVisible(), entry + ": header logo is not visible");
        assertTrue(footer.isDisplayed(), entry + ": footer is not visible");
        assertFalse(footer.getNavLinks().isEmpty(), entry + ": footer navigation is empty");
    }
}