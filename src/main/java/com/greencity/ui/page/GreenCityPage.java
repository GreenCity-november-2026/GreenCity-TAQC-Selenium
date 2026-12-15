package com.greencity.ui.page;

import com.greencity.ui.component.OptionalFind;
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
     * Waits for the route and looks up a visible header and footer on every check.
     * After navigation Angular replaces those nodes, so elements captured when the
     * page object was created are not used for this check.
     */
    public boolean isLoaded() {
        wait.until(ExpectedConditions.urlMatches(getRoute()));
        wait.until(ignored -> OptionalFind.displayed(driver, HEADER) != null
                && OptionalFind.displayed(driver, FOOTER) != null);
        return true;
    }
}
