package com.greencity.ui.page;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public abstract class GreenCityPage extends BasePage {
    protected static final String GREEN_CITY_ROUTE = "#/greenCity";
    private static final By HEADER = By.xpath("//app-header");
    private static final By FOOTER = By.xpath("//footer");

    public GreenCityPage(WebDriver driver) {
        super(driver);
    }

    protected abstract String getRoute();

    /**
     * Чекає маршрут сторінки і видимі хедер та футер.
     * Пошук іде за локатором, бо після переходу Angular замінює ці вузли,
     * і вже знайдений елемент стає stale.
     */
    public boolean isLoaded() {
        wait.until(ExpectedConditions.urlMatches(getRoute()));
        wait.until(ExpectedConditions.visibilityOfElementLocated(HEADER));
        wait.until(ExpectedConditions.visibilityOfElementLocated(FOOTER));
        return header.isDisplayed() && footer.isDisplayed();
    }
}
