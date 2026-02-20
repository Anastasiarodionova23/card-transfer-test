package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.*;
import pages.*;
import data.DataHelper;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CardTransferTest {
    LoginPage loginPage;
    DashboardPage dashboardPage;
    DataHelper.AuthInfo authInfo = DataHelper.getAuthInfo();
    DataHelper.VerificationCode verificationCode = DataHelper.getVerificationCode();
    DataHelper.CardInfo firstCard = DataHelper.getFirstCard();
    DataHelper.CardInfo secondCard = DataHelper.getSecondCard();

    @BeforeAll
    static void setUpAll() {
        SelenideLogger.addListener("allure", new AllureSelenide());
        Configuration.browser = "chrome";
        Configuration.headless = false;
        Configuration.browserSize = "1920x1080";
    }

    @BeforeEach
    void setUp() {
        // Открываем страницу логина
        loginPage = open("http://localhost:8080", LoginPage.class);
        // Логинимся
        var verificationPage = loginPage.validLogin(authInfo.getLogin(), authInfo.getPassword());
        // Проходим верификацию
        dashboardPage = verificationPage.validVerify(verificationCode.getCode());
    }

    @AfterEach
    void tearDown() {
        // Закрываем браузер после каждого теста
        com.codeborne.selenide.Selenide.closeWebDriver();
    }

    @Test
    @DisplayName("Должен переводить средства между своими картами")
    void shouldTransferMoneyBetweenOwnCards() {
        // Получаем начальные балансы
        int firstCardBalance = dashboardPage.getCardBalance(firstCard.getLastDigits());
        int secondCardBalance = dashboardPage.getCardBalance(secondCard.getLastDigits());

        // Сумма перевода
        int transferAmount = 1000;

        // Выбираем первую карту для пополнения
        var transferPage = dashboardPage.selectCardToTopUp(firstCard.getLastDigits());

        // Выполняем перевод со второй карты на первую
        dashboardPage = transferPage.transfer(secondCard.getCardNumber(), transferAmount);

        // Проверяем новые балансы
        int newFirstCardBalance = dashboardPage.getCardBalance(firstCard.getLastDigits());
        int newSecondCardBalance = dashboardPage.getCardBalance(secondCard.getLastDigits());

        // Проверяем, что балансы изменились правильно
        assertEquals(firstCardBalance + transferAmount, newFirstCardBalance);
        assertEquals(secondCardBalance - transferAmount, newSecondCardBalance);
    }

    @Test
    @DisplayName("Должен показывать ошибку при попытке перевода больше доступного баланса")
    void shouldShowErrorWhenTransferAmountExceedsBalance() {
        // Получаем баланс второй карты
        int secondCardBalance = dashboardPage.getCardBalance(secondCard.getLastDigits());

        // Пытаемся перевести сумму больше баланса
        int transferAmount = secondCardBalance + 1000;

        // Выбираем первую карту для пополнения
        var transferPage = dashboardPage.selectCardToTopUp(firstCard.getLastDigits());

        // Пытаемся выполнить перевод
        transferPage.transfer(secondCard.getCardNumber(), transferAmount);

        // Проверяем, что остались на странице перевода (появилось сообщение об ошибке)
        // TODO: Добавить проверку сообщения об ошибке
    }

    @Test
    @DisplayName("Должен отменять перевод")
    void shouldCancelTransfer() {
        // Получаем начальный баланс первой карты
        int firstCardBalance = dashboardPage.getCardBalance(firstCard.getLastDigits());

        // Выбираем первую карту для пополнения
        var transferPage = dashboardPage.selectCardToTopUp(firstCard.getLastDigits());

        // Отменяем перевод
        dashboardPage = transferPage.cancel();

        // Проверяем, что баланс не изменился
        int balanceAfterCancel = dashboardPage.getCardBalance(firstCard.getLastDigits());
        assertEquals(firstCardBalance, balanceAfterCancel);
    }
}