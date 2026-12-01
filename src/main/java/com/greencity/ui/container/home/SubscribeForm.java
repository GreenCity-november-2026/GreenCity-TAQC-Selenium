package com.greencity.ui.container.home;

import com.greencity.ui.component.BaseComponent;
import com.greencity.ui.utils.QrCodeReader;
import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class SubscribeForm extends BaseComponent {
    private static final By SNACK_BAR = By.cssSelector("mat-snack-bar-container");
    private static final Keys CTRL_OR_COMMAND =
            System.getProperty("os.name").toLowerCase().contains("mac") ? Keys.COMMAND : Keys.CONTROL;

    @FindBy(css = "mat-snack-bar-container")
    private WebElement snackBar;

    @FindBy(css = ".form-input input[type='email']")
    private WebElement emailInput;

    @FindBy(css = ".form-input button")
    private WebElement subscribeButton;

    @FindBy(css = "#validation-error")
    private WebElement validationError;

    @FindBy(css = "#form-wrapper h2")
    private WebElement header;

    @FindBy(css = "#form-wrapper p")
    private WebElement description;

    @FindBy(css = "#qr-code-wrapper img")
    private WebElement qrCode;


    public SubscribeForm(WebDriver driver, WebElement rootElement) {
        super(driver, rootElement);
    }

    @Step("Enter email '{email}' into subscribe form")
    public SubscribeForm enterEmail(String email) {
        scrollToElementJs(emailInput);
        // OS windows ? Keys.CONTROL : Keys.COMMAND
        emailInput.sendKeys(Keys.chord(CTRL_OR_COMMAND, "a"), Keys.BACK_SPACE);
        emailInput.sendKeys(email);
        return this;
    }

    @Step("Subscribe with email '{email}'")
    public void subscribe(String email) {
        enterEmail(email);
        waitUntilElementClickable(subscribeButton);
        subscribeButton.click();
    }

    @Step("Get subscribe result message")
    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SNACK_BAR)).getText().trim();
    }


    @Step("Check if subscribe result message is displayed")
    public boolean isSuccessMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(SNACK_BAR)).isDisplayed();
        } catch (TimeoutException exception) {
            return false;
        }
    }

    @Step("Wait until snackbar disappears")
    public void waitUntilMessageDisappears() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(SNACK_BAR));
    }

    @Step("Get subscribe button text")
    public String getSubscribeButtonText() {
        waitUntilElementVisible(subscribeButton);
        return subscribeButton.getText().trim();
    }

    public String getValidationError() {
        try {
            waitUntilElementVisible(validationError);
            return validationError.getText().trim();
        } catch (TimeoutException exception) {
            return "";
        }
    }

    // The error is always in the DOM; Angular toggles the "hidden" / "visible" classes.
    public boolean isValidationErrorDisplayed() {
        String cssClass = validationError.getAttribute("class");
        return cssClass != null && cssClass.contains("visible") && validationError.isDisplayed();
    }

    @Step("Get text of header")
    public String getHeaderText() {
        return getText(header);
    }

    @Step("Get text of description")
    public String getDescriptionText() {
        return getText(description);
    }

    @Step("Get QR code content")
    public String getQrCodeContent() {
        scrollToElementJs(qrCode);
        return QrCodeReader.read(qrCode);
    }

    @Step("Get default text of placeholder")
    public String getPlaceholder() {
        scrollToElementJs(emailInput);
        return getTextDomAttribute(emailInput,"placeholder");
    }

    @Step("Get text of email input")
    public String getTextOfInput() {
        return getTextDomAttribute(emailInput,"value");
    }

    private String getText(WebElement element) {
        scrollToElementJs(element);
        return element.getText().trim();
    }

    private String getTextDomAttribute(WebElement element, String domProperty) {
        scrollToElementJs(element);
        if (element.getDomProperty(domProperty) != null) {
            return element.getDomProperty(domProperty).trim();
        } else {
            throw new IllegalStateException(
                    "DOM '" + domProperty + "' is null for element: " + element);
        }
    }
}