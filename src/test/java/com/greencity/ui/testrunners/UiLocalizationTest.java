package com.greencity.ui.testrunners;

import com.greencity.ui.modal.auth.AuthModal;
import com.greencity.utils.UiText;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("localization")
public class UiLocalizationTest extends BaseTestRunner {

    @Test
    @DisplayName("Home, auth titles and footer follow the configured language")
    void visibleCopyMatchesLanguagePack() {
        UiText text = new UiText(testValueProvider.getUiLanguage());

        assertEquals(testValueProvider.getUiLanguage(), homePage.getHeader().getLanguage());
        assertEquals(text.get("homepage.header.caption"), homePage.getHero().getTitle());
        assertEquals(text.get("homepage.general.button-start-habit"), homePage.getHero().getStartButtonText());

        AuthModal signIn = homePage.getHeader().openSignIn();
        assertEquals(text.get("user.auth.sign-in.title"), signIn.getTitle());
        signIn.close();

        AuthModal signUp = homePage.getHeader().openSignUp();
        assertEquals(text.get("user.auth.sign-up.title-up"), signUp.getTitle());
        signUp.close();

        assertEquals(text.get("footer.follow-us"), homePage.getFooter().getFollowUsText());
        assertEquals(text.get("footer.eco-events"), homePage.getFooter().getEcoNewsLinkText());
    }
}
