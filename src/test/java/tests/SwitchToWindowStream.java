package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;
import java.util.Set;

public class SwitchToWindowStream {
    static WebDriver driver;

    public static void main(String[] args) throws InterruptedException {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get("https://www.naukri.com/");

        String parentWindow = driver.getWindowHandle();

        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
        driver.findElement(By.xpath("//a[contains(@href,'facebook.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'twitter.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'linkedin.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'instagram.com')]")).click();

        Thread.sleep(3000);

        // Use Stream to find and switch
        switchToWindowByPartialTitle("LinkedIn");

        System.out.println("✅ Switched to: " + driver.getTitle());
        System.out.println("🔗 URL: " + driver.getCurrentUrl());

        driver.switchTo().window(parentWindow);
        driver.quit();
    }

    public static void switchToWindowByPartialTitle(String expectedTitle) {
        Set<String> allWindows = driver.getWindowHandles();

        allWindows.stream()
                .filter(win -> {
                    driver.switchTo().window(win);
                    return driver.getTitle().contains(expectedTitle);
                })
                .findFirst()
                .ifPresentOrElse(
                        win -> System.out.println("🎯 Found & switched to window: " + driver.getTitle()),
                        () -> System.out.println("❌ No window found with title: " + expectedTitle)
                );
    }
}
