
package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import pages.MtsPage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MtsPaymentTest {

    private WebDriver driver;
    private MtsPage mtsPage;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        mtsPage = new MtsPage(driver);
        mtsPage.open();
    }

    @Test
    public void checkPaymentBlockTitle() {
        String actualTitle = mtsPage.getPaymentBlockTitle();
        String expectedTitle = "ОНЛАЙН ПОПОЛНЕНИЕ БЕЗ КОМИССИИ";

        assertEquals(expectedTitle, actualTitle);
    }

    @Test
    public void checkPaymentLogos() {
        List<WebElement> logos = mtsPage.getPaymentLogos();

        assertEquals(4, logos.size());

        for (WebElement logo : logos) {
            assertTrue(logo.isDisplayed());
        }
    }

    @Test
    public void checkMoreInfoLink() {
        WebElement link = mtsPage.getMoreInfoLink();

        assertTrue(link.isDisplayed());
        assertEquals("Подробнее о сервисе", link.getText().trim());
        assertTrue(link.getAttribute("href").contains(
                "/help/poryadok-oplaty-i-bezopasnost-internet-platezhey/"
        ));
    }

    @Test
    public void checkFieldsForAllPaymentOptions() {
        checkPlaceholders("Услуги связи",
                "Номер телефона", "Сумма", "E-mail для отправки чека");

        checkPlaceholders("Домашний интернет",
                "Номер абонента", "Сумма", "E-mail для отправки чека");

        checkPlaceholders("Рассрочка",
                "Номер счета на 44", "Сумма", "E-mail для отправки чека");

        checkPlaceholders("Задолженность",
                "Номер счета на 2073", "Сумма", "E-mail для отправки чека");
    }

    private void checkPlaceholders(String option, String... expectedPlaceholders) {
        mtsPage.selectPaymentOption(option);

        assertEquals(option, mtsPage.getSelectedPaymentOption());

        List<String> actualPlaceholders = mtsPage.getVisibleFieldPlaceholders();

        System.out.println("Тип оплаты: " + option + " — найденные поля: " + actualPlaceholders);

        for (String placeholder : expectedPlaceholders) {
            assertTrue(
                    actualPlaceholders.contains(placeholder),
                    "Не найдено поле с подписью: " + placeholder
            );
        }
    }

    @Test
    public void checkMobileServicesPaymentForm() {
        mtsPage.fillPaymentForm("297777777", "100");
        mtsPage.clickCardButton();
        mtsPage.switchToPaymentFrame();

        assertTrue(mtsPage.getPaymentAmount().contains("100.00 BYN"));
        assertTrue(mtsPage.getPaymentPhone().contains("375297777777"));
        assertTrue(mtsPage.getPayButton().getText().contains("100.00 BYN"));

        WebElement cardNumber = mtsPage.getCardNumberField();
        WebElement expiration = mtsPage.getExpirationField();
        WebElement cvc = mtsPage.getCvcField();
        WebElement cardholder = mtsPage.getCardholderField();

        assertTrue(cardNumber.isDisplayed());
        assertTrue(expiration.isDisplayed());
        assertTrue(cvc.isDisplayed());
        assertTrue(cardholder.isDisplayed());

        assertTrue(cardNumber.getAttribute("value").isEmpty());
        assertTrue(expiration.getAttribute("value").isEmpty());
        assertTrue(cvc.getAttribute("value").isEmpty());
        assertTrue(cardholder.getAttribute("value").isEmpty());

        assertEquals("ММ / ГГ", expiration.getAttribute("placeholder"));

        List<WebElement> paymentLogos = mtsPage.getPaymentSystemLogos();

        assertTrue(paymentLogos.size() >= 3);

        for (WebElement logo : paymentLogos) {
            assertTrue(logo.isDisplayed());
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
