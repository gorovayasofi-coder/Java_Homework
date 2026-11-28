
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class MtsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MtsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(180));
    }

    public void open() {
        driver.get("https://www.mts.by");

        List<WebElement> cookieButtons = driver.findElements(By.id("cookie-agree"));

        if (!cookieButtons.isEmpty() && cookieButtons.get(0).isDisplayed()) {
            cookieButtons.get(0).click();
        }
    }

    public String getPaymentBlockTitle() {
        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("section.pay h2")
                )
        );

        return title.getText().replaceAll("\\s+", " ").trim();
    }

    public List<WebElement> getPaymentLogos() {
        By logosLocator = By.cssSelector("section.pay .pay__partners img");

        wait.until(
                ExpectedConditions.presenceOfElementLocated(logosLocator)
        );

        return driver.findElements(logosLocator);
    }

    public WebElement getMoreInfoLink() {
        return driver.findElement(By.cssSelector("section.pay a"));
    }

    public void openPaymentOptions() {
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button.select__header")
                )
        ).click();
    }

    public void selectPaymentOption(String option) {
        if (getSelectedPaymentOption().equals(option)) {
            return;
        }

        openPaymentOptions();

        WebElement optionElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//p[contains(@class,'select__option') and normalize-space()='" + option + "']")
                )
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", optionElement
        );

        wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector("button.select__header .select__now"),
                        option
                )
        );

        wait.until(driver -> {
            List<WebElement> fields = driver.findElements(
                    By.cssSelector(getFieldIds(option))
            );

            for (WebElement field : fields) {
                if (field.isDisplayed()) {
                    return true;
                }
            }

            return false;
        });
    }

    public String getSelectedPaymentOption() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("button.select__header .select__now")
                )
        ).getText().trim();
    }

    private String getFieldIds(String option) {
        switch (option) {
            case "Услуги связи":
                return "#connection-phone, #connection-sum, #connection-email";
            case "Домашний интернет":
                return "#internet-phone, #internet-sum, #internet-email";
            case "Рассрочка":
                return "#score-instalment, #instalment-sum, #instalment-email";
            case "Задолженность":
                return "#score-arrears, #arrears-sum, #arrears-email";
            default:
                return "";
        }
    }

    public List<String> getVisibleFieldPlaceholders() {
        List<String> placeholders = new ArrayList<>();

        String option = getSelectedPaymentOption();

        List<WebElement> fields = driver.findElements(
                By.cssSelector(getFieldIds(option))
        );

        for (WebElement field : fields) {
            if (field.isDisplayed()) {
                String placeholder = field.getAttribute("placeholder");

                if (placeholder != null && !placeholder.isBlank()) {
                    placeholders.add(placeholder.trim());
                }
            }
        }

        return placeholders;
    }

    public WebElement getPhoneField() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("connection-phone")
                )
        );
    }

    public WebElement getSumField() {
        return driver.findElement(By.id("connection-sum"));
    }

    public void fillPaymentForm(String phone, String sum) {
        getPhoneField().sendKeys(phone);
        getSumField().sendKeys(sum);
    }

    public void clickCardButton() {
        WebElement cardButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("#pay-connection button[data-method='card']")
                )
        );

        cardButton.click();
    }

    public void switchToPaymentFrame() {
        wait.until(
                ExpectedConditions.frameToBeAvailableAndSwitchToIt(
                        By.cssSelector("iframe.payment-widget-iframe")
                )
        );
    }

    public WebElement getCardNumberField() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.id("cc-number")
                )
        );
    }

    public WebElement getExpirationField() {
        return driver.findElement(
                By.cssSelector("input[formcontrolname='expirationDate']")
        );
    }

    public WebElement getCvcField() {
        return driver.findElement(
                By.cssSelector("input[formcontrolname='cvc']")
        );
    }

    public WebElement getCardholderField() {
        return driver.findElement(
                By.cssSelector("input[formcontrolname='holder']")
        );
    }

    public String getPaymentAmount() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'100.00 BYN')]")
                )
        ).getText().trim();
    }

    public String getPaymentPhone() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//*[contains(text(),'375297777777')]")
                )
        ).getText().trim();
    }

    public WebElement getPayButton() {
        return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//button[contains(.,'Оплатить')]")
                )
        );
    }

    public List<WebElement> getPaymentSystemLogos() {
        List<WebElement> visibleLogos = new ArrayList<>();

        List<WebElement> logos = driver.findElements(
                By.cssSelector("img[src*='payment-icons/card-types']")
        );

        for (WebElement logo : logos) {
            if (logo.isDisplayed()) {
                visibleLogos.add(logo);
            }
        }

        return visibleLogos;
    }

    public WebDriver getDriver() {
        return driver;
    }
}
