package com.greencity.ui.testrunners;

import com.greencity.ui.component.home.StatRow;
import com.greencity.ui.container.home.HomeHero;
import com.greencity.ui.container.home.HomeStats;
import com.greencity.ui.container.home.SubscribeForm;
import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.utils.UiText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("localization")
public class HomePageLocalizationTest extends BaseTestRunner {

    @Test
    @DisplayName("Home hero copy follows the configured language")
    void heroCopyFollowsLanguage() {
        UiText text = new UiText(testValueProvider.getUiLanguage());
        HomeHero hero = homePage.getHero();

        assertAll("Hero copy",
                () -> assertEquals(text.get("homepage.header.caption"), hero.getTitle()),
                () -> assertEquals(text.get("homepage.header.content"), hero.getDescription()),
                () -> assertEquals(text.get("homepage.general.button-start-habit"), hero.getStartButtonText())
        );

        AuthModal signIn = hero.startHabitAsGuest().waitUntilSignInOpen();
        assertEquals(text.get("user.auth.sign-in.title"), signIn.getTitle());
    }

    @Test
    @DisplayName("Home statistics copy follows the configured language")
    void statisticsCopyFollowsLanguage() {
        UiText text = new UiText(testValueProvider.getUiLanguage());
        HomeStats stats = homePage.getStats();
        stats.scrollToElementJs(stats.getRootElement());

        String caption = stats.getCaption();
        assertAll("Statistics caption",
                () -> assertTrue(caption.contains(text.get("homepage.stats.caption-before")), caption),
                () -> assertTrue(caption.contains(text.get("homepage.stats.caption-after")), caption)
        );

        List<StatRow> rows = stats.getRows();
        assertEquals(2, rows.size(), "Expected the bags row and the cups row");
        StatRow bags = rows.get(0);
        StatRow cups = rows.get(1);

        assertAll("Statistics rows",
                () -> assertEquals(text.get("homepage.stats.bag-question"), bags.getQuestion()),
                () -> assertEquals(text.get("homepage.stats.bag-link"), bags.getPlaceLinkText()),
                () -> assertEquals(text.get("homepage.general.button-start-habit"), bags.getStartHabitButtonText()),
                () -> assertEquals(text.get("homepage.stats.cup-question"), cups.getQuestion()),
                () -> assertEquals(text.get("homepage.stats.cup-link"), cups.getPlaceLinkText()),
                () -> assertEquals(text.get("homepage.general.button-start-habit"), cups.getStartHabitButtonText())
        );
    }

    @Test
    @DisplayName("Home newsletter copy follows the configured language")
    void newsletterCopyFollowsLanguage() {
        UiText text = new UiText(testValueProvider.getUiLanguage());
        SubscribeForm form = homePage.getSubscribe();

        assertAll("Newsletter copy",
                () -> assertEquals(text.get("homepage.subscription.caption"), form.getHeaderText()),
                () -> assertEquals(text.get("homepage.subscription.content"), form.getDescriptionText()),
                () -> assertEquals(text.get("homepage.subscription.placeholder"), form.getPlaceholder()),
                () -> assertEquals(text.get("homepage.subscription.button-subscribe"), form.getSubscribeButtonText())
        );
    }

    @Test
    @DisplayName("Home 'Read all news' link follows the configured language")
    void readAllNewsLinkFollowsLanguage() {
        UiText text = new UiText(testValueProvider.getUiLanguage());
        assertEquals(text.get("homepage.eco-news.read-all"), homePage.getEcoNews().getReadAllNewsText());
    }
}
