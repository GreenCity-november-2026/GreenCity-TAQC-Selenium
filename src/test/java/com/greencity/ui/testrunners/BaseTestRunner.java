package com.greencity.ui.testrunners;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.ui.page.homepage.HomePage;
import com.greencity.utils.TestValueProvider;
import com.greencity.utils.UiText;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Step;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BaseTestRunner {
    protected WebDriver driver;
    protected static TestValueProvider testValueProvider;
    protected HomePage homePage;

    @BeforeAll
    static void beforeAll() {
        WebDriverManager.chromedriver().setup();
        testValueProvider = new TestValueProvider();
    }

    @BeforeEach
    void setUp() {
        initDriver();
        driver.get(testValueProvider.getBaseUIUrl());
        homePage = new HomePage(driver);
        String language = testValueProvider.getUiLanguage();
        homePage.getHeader().selectLanguage(language);
        if (testValueProvider.isAuthorizedUser()) {
            signInAsConfiguredUser();
            driver.get(testValueProvider.getBaseUIUrl());
            homePage = new HomePage(driver);
            homePage.getHeader().selectLanguage(language);
        }
        String heroTitle = new UiText(language).get("homepage.header.caption");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(d -> heroTitle.equals(homePage.getHero().getTitle()));
    }

    private void signInAsConfiguredUser() {
        String email = testValueProvider.getUserEmail();
        String password = testValueProvider.getUserPassword();
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("Authorized run needs user.email and user.password");
        }
        AuthModal modal = homePage.getHeader().openSignIn();
        modal.signIn(email, password);
        if (modal.isOpen()) {
            throw new IllegalStateException("Sign in failed: " + modal.getError());
        }
    }

    @Step("init ChromeDriver")
    public void initDriver() {
        ChromeOptions options = new ChromeOptions();
        if (runsHeadless()) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    private static boolean runsHeadless() {
        return Boolean.parseBoolean(System.getenv("CI"))
                || Boolean.parseBoolean(System.getProperty("headless"));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
