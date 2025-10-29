package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import java.util.Set;

public class SwitchToSpecificWindow {
    static WebDriver driver;

    public static void main(String[] args) throws InterruptedException {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get("https://www.naukri.com/");

        String parentWindow = driver.getWindowHandle();

        // Suppose we clicked multiple links that open new windows
        // Example for demonstration — you can simulate 100 links by looping clicks
        // Scroll to footer and click on all social links
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
        driver.findElement(By.xpath("//a[contains(@href,'facebook.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'twitter.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'linkedin.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'instagram.com')]")).click();

        Thread.sleep(3000);

        // Example: switch to a specific window whose title contains "Facebook"
        switchToWindowByTitle("Facebook");

        // Validate we are on the right page
        String currentUrl = driver.getCurrentUrl();
        System.out.println("✅ Switched to: " + driver.getTitle());
        System.out.println("🔗 Current URL: " + currentUrl);

        // Switch back to parent
        driver.switchTo().window(parentWindow);
        driver.quit();
    }

    public static void switchToWindowByTitle(String expectedTitle) {
        Set<String> windowHandles = driver.getWindowHandles();

        for (String handle : windowHandles) {
            driver.switchTo().window(handle);
            if (driver.getTitle().contains(expectedTitle)) {
                System.out.println("🎯 Found matching window: " + driver.getTitle());
                return;
            }
        }
        System.out.println("❌ No window found with title containing: " + expectedTitle);
    }
}
