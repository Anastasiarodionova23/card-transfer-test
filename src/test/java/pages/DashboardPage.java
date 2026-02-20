package pages;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class DashboardPage {
    private SelenideElement heading = $("[data-test-id=dashboard]");
    private ElementsCollection cards = $$(".list__item");
    private SelenideElement refreshButton = $("[data-test-id=action-refresh]");

    public DashboardPage() {
        heading.shouldBe(visible);
    }

    public int getCardBalance(String cardNumberLastDigits) {
        SelenideElement card = cards.findBy(text(cardNumberLastDigits));
        String cardText = card.getText();
        System.out.println("===== Текст карты =====");
        System.out.println(cardText);
        System.out.println("===================");

        String balancePart = cardText.split("баланс:")[1];
        String balanceText = balancePart.replaceAll("[^0-9]", "");

        System.out.println("Обработанный текст: " + balanceText + "'");
        return Integer.parseInt(balanceText);
    }

    public TransferPage selectCardToTopUp(String cardNumberLastDigits) {
        SelenideElement card = cards.findBy(text(cardNumberLastDigits));
        card.$(By.tagName("button")).click();
        return new TransferPage();
    }

    public DashboardPage refresh() {
        refreshButton.click();
        heading.shouldBe(visible);
        return this;
    }
}