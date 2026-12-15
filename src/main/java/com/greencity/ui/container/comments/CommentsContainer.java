package com.greencity.ui.container.comments;

import com.greencity.ui.component.BaseComponent;
import com.greencity.ui.component.OptionalFind;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class CommentsContainer extends BaseComponent {
    private final By totalCount = By.cssSelector("app-comments-container #total-count");

    public CommentsContainer(WebDriver driver) {
        super(driver, driver.findElement(By.tagName("body")));
    }

    public int getCount() {
        return OptionalFind.firstInt(OptionalFind.text(driver, totalCount));
    }

    public boolean hasRenderedCount() {
        WebElement count = OptionalFind.displayed(driver, totalCount);
        if (count == null) {
            return false;
        }
        String text = count.getText();
        return text != null && text.chars().anyMatch(Character::isDigit);
    }
}
