import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import static org.junit.jupiter.api.Assertions.*;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;

class GeneratedSeleniumFunctionalTest {

    private static final String BASE_URL = "http://localhost:54156";

    static void captureScreenshot(WebDriver driver) {
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment("Screenshot on failure", "image/png",
                    new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception ignored) {
        }
    }

    private WebDriver initDriver() throws Exception {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless", "--disable-gpu", "--no-sandbox", "--remote-allow-origins=*");
        String remoteUrl = System.getenv("SELENIUM_REMOTE_URL");
        if (remoteUrl != null && !remoteUrl.isEmpty()) {
            URL url = URI.create(remoteUrl).toURL();
            return new RemoteWebDriver(url, options);
        } else {
            return new ChromeDriver(options);
        }
    }

    @Test
    @Description("Verify that the welcome page loads with correct title and heading")
    @Severity(SeverityLevel.NORMAL)
    void testWelcomePageTitleAndHeading() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Navigate to welcome.xhtml");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            Allure.step("Assert page title");
            assertEquals("JSF 2.2 Compatibility Test", driver.getTitle());

            Allure.step("Assert heading text");
            WebElement heading = driver.findElement(By.tagName("h1"));
            assertEquals("JSF 2.2 Compatibility Test", heading.getText());
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Verify that the hello form, its input field and button are present")
    @Severity(SeverityLevel.NORMAL)
    void testFormPresenceAndElements() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Open welcome page");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            Allure.step("Locate form by id");
            WebElement form = driver.findElement(By.id("helloForm"));
            assertNotNull(form);

            Allure.step("Locate name input field");
            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            assertNotNull(nameInput);
            assertEquals("Enter Name:", driver.findElement(By.xpath("//label[@for='helloForm:name']")).getText());

            Allure.step("Locate Say Hello button");
            WebElement button = driver.findElement(By.id("helloForm:sayHello"));
            assertNotNull(button);
            assertEquals("Say Hello", button.getAttribute("value"));
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Positive test: submit a valid name and verify greeting message contains the name")
    @Severity(SeverityLevel.CRITICAL)
    void testSayHelloPositive() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Open welcome page");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            Allure.step("Enter name 'Alice'");
            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            nameInput.clear();
            nameInput.sendKeys("Alice");

            Allure.step("Click Say Hello button");
            driver.findElement(By.id("helloForm:sayHello")).click();

            Allure.step("Verify message contains entered name");
            WebElement message = driver.findElement(By.id("helloForm:message"));
            String msgText = message.getText();
            assertTrue(msgText.contains("Alice"), "Message should contain the entered name");
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Negative test: submit empty name and verify that no greeting message is shown")
    @Severity(SeverityLevel.NORMAL)
    void testSayHelloEmptyNameNegative() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Open welcome page");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            Allure.step("Ensure name field is empty");
            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            nameInput.clear();

            Allure.step("Click Say Hello button");
            driver.findElement(By.id("helloForm:sayHello")).click();

            Allure.step("Verify message is empty or does not contain greeting");
            WebElement message = driver.findElement(By.id("helloForm:message"));
            String msgText = message.getText();
            assertTrue(msgText == null || msgText.trim().isEmpty(),
                    "Message should be empty when name is not provided");
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Verify that the URL does not change after form submission (post‑back stays on same page)")
    @Severity(SeverityLevel.NORMAL)
    void testUrlRemainsSameAfterSubmission() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Navigate to welcome page");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");
            String urlBefore = driver.getCurrentUrl();

            Allure.step("Submit form with a name");
            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            nameInput.clear();
            nameInput.sendKeys("Bob");
            driver.findElement(By.id("helloForm:sayHello")).click();

            Allure.step("Capture URL after submission");
            String urlAfter = driver.getCurrentUrl();

            Allure.step("Assert URLs are identical");
            assertEquals(urlBefore, urlAfter, "URL should remain the same after post‑back");
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Submit the form multiple times and verify the message updates accordingly")
    @Severity(SeverityLevel.NORMAL)
    void testMultipleSubmissionsChangeMessage() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Open welcome page");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            WebElement button = driver.findElement(By.id("helloForm:sayHello"));
            WebElement message = driver.findElement(By.id("helloForm:message"));

            Allure.step("First submission with 'Charlie'");
            nameInput.clear();
            nameInput.sendKeys("Charlie");
            button.click();
            String firstMsg = message.getText();
            assertTrue(firstMsg.contains("Charlie"));

            Allure.step("Second submission with 'Dana'");
            nameInput.clear();
            nameInput.sendKeys("Dana");
            button.click();
            String secondMsg = message.getText();
            assertTrue(secondMsg.contains("Dana"));
            assertNotEquals(firstMsg, secondMsg, "Message should change after second submission");
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Ensure the page loads without any visible error elements")
    @Severity(SeverityLevel.NORMAL)
    void testPageLoadsWithoutVisibleErrors() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Navigate to welcome.xhtml");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");

            Allure.step("Check that no element with class 'error' is present");
            assertTrue(driver.findElements(By.className("error")).isEmpty(),
                    "Error elements should not be present on a clean page");
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Navigate back after a submission and verify the page state resets")
    @Severity(SeverityLevel.NORMAL)
    void testNavigateBackResetsFormState() throws Exception {
        WebDriver driver = initDriver();
        try {
            Allure.step("Open welcome page and submit a name");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");
            WebElement nameInput = driver.findElement(By.id("helloForm:name"));
            nameInput.clear();
            nameInput.sendKeys("Eve");
            driver.findElement(By.id("helloForm:sayHello")).click();

            Allure.step("Navigate back in browser history");
            driver.navigate().back();

            Allure.step("Verify that the name field is empty after navigating back");
            WebElement nameAfterBack = driver.findElement(By.id("helloForm:name"));
            assertEquals("", nameAfterBack.getAttribute("value"));
        } catch (Exception | AssertionError e) {
            captureScreenshot(driver);
            throw e;
        } finally {
            driver.quit();
        }
    }

    @Test
    @Description("Validate that driver creation respects SELENIUM_REMOTE_URL when set")
    @Severity(SeverityLevel.NORMAL)
    void testRemoteWebDriverSupport() throws Exception {
        WebDriver driver = null;
        try {
            Allure.step("Create driver (remote or local based on env)");
            driver = initDriver();
            assertNotNull(driver, "WebDriver instance should be created");

            Allure.step("Open welcome page to ensure driver works");
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            driver.get(BASE_URL + "/welcome.xhtml");
            assertEquals("JSF 2.2 Compatibility Test", driver.getTitle());
        } catch (Exception | AssertionError e) {
            if (driver != null) {
                captureScreenshot(driver);
            }
            throw e;
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }
}