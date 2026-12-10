package com.greencity.ui.testrunners;

import com.greencity.ui.component.home.StatRow;
import com.greencity.ui.container.home.HomeStats;
import com.greencity.ui.page.homepage.HomePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GuestCommunityStatisticsTest extends BaseTestRunner {
    private static final String UBS_ROUTE = ".*#/ubs/?$";
    private static final String BAGS = "bags";
    private static final String CUPS = "cups";

    private static final String COMMUNITY_HEADING = "There are of us and today we";
    private static final String BAGS_COUNTER = "Did not take 0 bags";
    private static final String CUPS_COUNTER = "Did not throw away 0 cups";
    private static final String BAGS_LINK = "you can buy eco-bags here";
    private static final String CUPS_LINK = "places that make a discount on a drink in your cup";

    @Test
    @Tag("P1")
    @Tag("functional")
    @DisplayName("TC-P1-STAT-02. Community heading and counters")
    void communityHeadingCountersAndLinks() {
        //Preconditions: Role - Guest, #/greenCity, En selected
        homePage.getHeader().selectLanguage("En");
        assertTrue(homePage.isLoaded(), "Home page is not loaded");

        HomeStats statistics = homePage.getStats();
        statistics.scrollToElementJs(statistics.getRootElement());

        //Step 1 - Reade the community heading
        assertEquals(COMMUNITY_HEADING, statistics.getCaption(), "Community heading differs");

        //Step 2 - Read the bags and cups counters
        assertEquals(BAGS_COUNTER, statistics.getRow(BAGS).getTitle(), "Bags counter differs");
        assertEquals(CUPS_COUNTER, statistics.getRow(CUPS).getTitle(), "Cups counter differs");

        //Step 3 - Click "you can buy eco-bags here"
        StatRow bagsRow = statistics.getRow(BAGS);
        assertEquals(BAGS_LINK, bagsRow.getPlaceLinkText(), "Bag's link text differs");
        bagsRow.openPlaceLink();
        assertTrue(driver.getCurrentUrl().matches(UBS_ROUTE), "Bags link opened " +
                driver.getCurrentUrl() + ", instead of #/ubs");

        //Step 4 - Return home
        HomePage home = new HomePage(driver).open(testValueProvider.getBaseUIUrl());
        assertTrue(home.isLoaded(), "Home page is not loaded after returning");

        //Step 5 - Click the cup-discount places link
        StatRow cupsRow = home.getStats().getRow(CUPS);
        assertEquals(CUPS_LINK, cupsRow.getPlaceLinkText(), "Cup's link text differs");
        cupsRow.openPlaceLink();
        assertTrue(driver.getCurrentUrl().matches(UBS_ROUTE), "Cups link opened " +
                driver.getCurrentUrl() + ", instead of #/ubs");

        //Clear Postconditions - Return home
        home = new HomePage(driver).open(testValueProvider.getBaseUIUrl());
        assertTrue(home.isLoaded(), "Home page is not loaded after returning");
    }
}