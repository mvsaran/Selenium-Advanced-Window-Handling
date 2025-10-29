# 🌐 Selenium Advanced Window Handling

> **Master multiple window/tab handling in Selenium WebDriver with traditional loops and modern Java Streams**

[![Java](https://img.shields.io/badge/Java-11+-orange.svg)](https://www.oracle.com/java/)
[![Selenium](https://img.shields.io/badge/Selenium-4.x-green.svg)](https://www.selenium.dev/)
[![WebDriverManager](https://img.shields.io/badge/WebDriverManager-5.x-blue.svg)](https://github.com/bonigarcia/webdrivermanager)

---

## 📋 Table of Contents
- [Overview](#-overview)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Code Explanation](#-code-explanation)
  - [Approach 1: Traditional Loop](#approach-1-traditional-loop-method)
  - [Approach 2: Java Streams](#approach-2-java-streams-modern-approach)
- [Key Concepts](#-key-concepts)
- [Execution Flow](#-execution-flow)
- [Common Interview Questions](#-common-interview-questions)
- [Tech Stack](#-tech-stack)

---

## 🎯 Overview

This project demonstrates **advanced Selenium window handling techniques** for real-world automation scenarios where multiple browser windows/tabs are opened simultaneously. It showcases:

✅ Switching to a **specific window by title** among multiple open windows  
✅ Using **traditional loops** vs **Java 8 Streams** for cleaner code  
✅ Handling **dynamic social media links** that open in new tabs  
✅ Proper **driver cleanup** and window management

**Real-World Use Case:** Automating a job portal like Naukri.com where social media links open new tabs, and you need to verify content on a specific platform (e.g., LinkedIn) before returning to the main page.

---

## 📂 Project Structure

```
📦 SeleniumWindowHandling
 ┣ 📂 src/test/java/tests
 ┃ ┣ 📜 SwitchToSpecificWindow.java     ← Traditional approach
 ┃ ┗ 📜 SwitchToWindowStream.java       ← Streams approach
 ┣ 📜 pom.xml                            ← Maven dependencies
 ┗ 📜 README.md                          ← This file
```

---

## 🛠 Prerequisites

### Required Dependencies (Maven)
Add these to your `pom.xml`:

```xml
<dependencies>
    <!-- Selenium WebDriver -->
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-java</artifactId>
        <version>4.15.0</version>
    </dependency>
    
    <!-- WebDriverManager for automatic driver setup -->
    <dependency>
        <groupId>io.github.bonigarcia</groupId>
        <artifactId>webdrivermanager</artifactId>
        <version>5.6.2</version>
    </dependency>
</dependencies>
```

### System Requirements
- ☕ **Java 11+** installed
- 🌐 **Chrome Browser** latest version
- 📦 **Maven** for dependency management

---

## 💻 Code Explanation

## Approach 1: Traditional Loop Method

### 📄 **SwitchToSpecificWindow.java**

```java
package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import java.util.Set;

public class SwitchToSpecificWindow {
    static WebDriver driver;
    
    public static void main(String[] args) throws InterruptedException {
        // 1️⃣ DRIVER SETUP
        WebDriverManager.chromedriver().setup();  // Auto-downloads ChromeDriver
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        
        // 2️⃣ NAVIGATE TO TARGET WEBSITE
        driver.get("https://www.naukri.com/");
        
        // 3️⃣ CAPTURE PARENT WINDOW HANDLE
        String parentWindow = driver.getWindowHandle();
        System.out.println("🏠 Parent Window: " + parentWindow);
        
        // 4️⃣ SCROLL TO FOOTER (Social links are usually at bottom)
        ((JavascriptExecutor) driver).executeScript(
            "window.scrollTo(0, document.body.scrollHeight)"
        );
        
        // 5️⃣ CLICK MULTIPLE SOCIAL MEDIA LINKS (Opens new tabs)
        driver.findElement(By.xpath("//a[contains(@href,'facebook.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'twitter.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'linkedin.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'instagram.com')]")).click();
        
        Thread.sleep(3000); // Wait for all windows to load
        
        // 6️⃣ SWITCH TO SPECIFIC WINDOW (e.g., Facebook)
        switchToWindowByTitle("Facebook");
        
        // 7️⃣ VALIDATE WE'RE ON THE RIGHT PAGE
        String currentUrl = driver.getCurrentUrl();
        System.out.println("✅ Switched to: " + driver.getTitle());
        System.out.println("🔗 Current URL: " + currentUrl);
        
        // 8️⃣ RETURN TO PARENT WINDOW
        driver.switchTo().window(parentWindow);
        System.out.println("🔙 Back to Parent: " + driver.getTitle());
        
        // 9️⃣ CLEANUP
        driver.quit();
    }
    
    /**
     * 🔍 METHOD: Switch to window by partial title match
     * @param expectedTitle - Partial title to match (e.g., "Facebook")
     */
    public static void switchToWindowByTitle(String expectedTitle) {
        // Get all open window handles
        Set<String> windowHandles = driver.getWindowHandles();
        
        // Loop through each window
        for (String handle : windowHandles) {
            driver.switchTo().window(handle);  // Switch context
            
            // Check if title contains expected text
            if (driver.getTitle().contains(expectedTitle)) {
                System.out.println("🎯 Found matching window: " + driver.getTitle());
                return;  // Stop searching once found
            }
        }
        
        // If no match found
        System.out.println("❌ No window found with title containing: " + expectedTitle);
    }
}
```

### 🔍 **Line-by-Line Breakdown**

| Line | Code | Explanation |
|:----:|:-----|:------------|
| 10 | `WebDriverManager.chromedriver().setup()` | Automatically downloads compatible ChromeDriver |
| 11 | `new ChromeDriver()` | Initializes Chrome browser instance |
| 12 | `implicitlyWait(Duration.ofSeconds(10))` | Waits up to 10s for elements to appear |
| 13 | `maximize()` | Opens browser in full-screen mode |
| 16 | `driver.get("...")` | Navigates to Naukri.com homepage |
| 19 | `getWindowHandle()` | Stores the **unique ID** of current window |
| 22-24 | JavaScript Executor | Scrolls page to bottom where social links exist |
| 27-30 | `findElement(...).click()` | Clicks 4 social media links (opens 4 new tabs) |
| 32 | `Thread.sleep(3000)` | Waits for windows to fully load (Not recommended for production; use WebDriverWait) |
| 35 | `switchToWindowByTitle("Facebook")` | Custom method to find and switch to Facebook tab |
| 38-40 | Validation | Prints current page title and URL |
| 43 | `switchTo().window(parentWindow)` | Returns focus to original Naukri.com tab |
| 46 | `driver.quit()` | Closes all browser windows and ends session |

---

## Approach 2: Java Streams (Modern Approach)

### 📄 **SwitchToWindowStream.java**

```java
package tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import java.time.Duration;
import java.util.Set;

public class SwitchToWindowStream {
    static WebDriver driver;
    
    public static void main(String[] args) throws InterruptedException {
        // Setup and navigation (same as before)
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        
        driver.get("https://www.naukri.com/");
        String parentWindow = driver.getWindowHandle();
        
        // Scroll and click social links
        ((JavascriptExecutor) driver).executeScript(
            "window.scrollTo(0, document.body.scrollHeight)"
        );
        
        driver.findElement(By.xpath("//a[contains(@href,'facebook.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'twitter.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'linkedin.com')]")).click();
        driver.findElement(By.xpath("//a[contains(@href,'instagram.com')]")).click();
        
        Thread.sleep(3000);
        
        // 🚀 USE STREAM API TO FIND AND SWITCH
        switchToWindowByPartialTitle("LinkedIn");
        
        System.out.println("✅ Switched to: " + driver.getTitle());
        System.out.println("🔗 URL: " + driver.getCurrentUrl());
        
        driver.switchTo().window(parentWindow);
        driver.quit();
    }
    
    /**
     * 🌊 STREAM-BASED METHOD: Cleaner, functional approach
     * @param expectedTitle - Partial title to match
     */
    public static void switchToWindowByPartialTitle(String expectedTitle) {
        Set<String> allWindows = driver.getWindowHandles();
        
        allWindows.stream()
            // 🔍 FILTER: Check each window's title
            .filter(win -> {
                driver.switchTo().window(win);
                return driver.getTitle().contains(expectedTitle);
            })
            // 🎯 FIND FIRST: Stop at first match
            .findFirst()
            // ✅ IF PRESENT: Success message
            .ifPresentOrElse(
                win -> System.out.println("🎯 Found & switched to: " + driver.getTitle()),
                // ❌ IF EMPTY: No match found
                () -> System.out.println("❌ No window found with title: " + expectedTitle)
            );
    }
}
```

### 🌊 **Stream API Breakdown**

```java
allWindows.stream()                     // Convert Set to Stream
    .filter(win -> {                    // 🔍 Test each window
        driver.switchTo().window(win);  //    Switch context
        return driver.getTitle()         //    Check title match
               .contains(expectedTitle);
    })
    .findFirst()                        // 🎯 Get first match (Optional)
    .ifPresentOrElse(                   // ✅ Handle result
        win -> System.out.println(...), //    Success case
        () -> System.out.println(...)   //    Failure case
    );
```

**Advantages of Streams:**
- ✅ More **readable** and **declarative**
- ✅ **Immutable** and **side-effect** conscious
- ✅ Better for **functional programming** enthusiasts
- ✅ Eliminates need for explicit loops and return statements

---

## 🧠 Key Concepts

### 1️⃣ **Window Handle**
A **unique identifier** (alphanumeric string) assigned to each browser window/tab.

```java
String handle = driver.getWindowHandle();  // Current window
Set<String> handles = driver.getWindowHandles();  // All windows
```

### 2️⃣ **Switching Context**
Selenium operates on the **currently focused** window. Use `switchTo()` to change focus:

```java
driver.switchTo().window(targetHandle);
```

### 3️⃣ **Partial Title Matching**
Using `contains()` instead of `equals()` for flexible matching:

```java
driver.getTitle().contains("LinkedIn");  // Matches "LinkedIn | Jobs..."
```

### 4️⃣ **JavaScriptExecutor**
Execute JavaScript code directly in the browser:

```java
((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight)");
```

---

## 🔄 Execution Flow

```mermaid
graph TD
    A[Start Browser] --> B[Open Naukri.com]
    B --> C[Store Parent Handle]
    C --> D[Scroll to Footer]
    D --> E[Click 4 Social Links]
    E --> F[4 New Tabs Open]
    F --> G{Search for Target Window}
    G -->|Loop/Stream| H[Check Each Window Title]
    H -->|Match Found| I[Switch to Target]
    H -->|No Match| J[Print Error]
    I --> K[Validate URL/Title]
    K --> L[Switch Back to Parent]
    L --> M[Close Browser]
```

---

## ❓ Common Interview Questions

### Q1: What's the difference between `getWindowHandle()` and `getWindowHandles()`?
- **`getWindowHandle()`**: Returns handle of **current** window (String)
- **`getWindowHandles()`**: Returns handles of **all** windows (Set<String>)

### Q2: Why use a Set for window handles?
Because window handles are **unique** and **unordered**, making Set the perfect data structure.

### Q3: How to close only child windows?
```java
String parent = driver.getWindowHandle();
driver.getWindowHandles().forEach(handle -> {
    if (!handle.equals(parent)) {
        driver.switchTo().window(handle);
        driver.close();
    }
});
driver.switchTo().window(parent);
```

### Q4: Traditional Loop vs Streams - Which is better?
| Aspect | Loop | Stream |
|:-------|:-----|:-------|
| Readability | Good | Excellent |
| Performance | Slightly faster | Negligible difference |
| Debugging | Easier | Harder |
| Modern Code | No | Yes |

**Recommendation:** Use **Streams** for readability, **Loops** for debugging.

---

## 🧰 Tech Stack

| Technology | Version | Purpose |
|:-----------|:--------|:--------|
| ☕ Java | 11+ | Programming Language |
| 🌐 Selenium WebDriver | 4.15.0 | Browser Automation |
| ⚙️ WebDriverManager | 5.6.2 | Automatic Driver Management |
| 🔨 Maven | 3.x | Build & Dependency Tool |
| 🌐 ChromeDriver | Auto | Browser Driver (Managed by WDM) |

---

## 🚀 How to Run

### Step 1: Clone the Repository
```bash
git clone <your-repo-url>
cd SeleniumWindowHandling
```

### Step 2: Install Dependencies
```bash
mvn clean install
```

### Step 3: Run Traditional Approach
```bash
mvn exec:java -Dexec.mainClass="tests.SwitchToSpecificWindow"
```

### Step 4: Run Streams Approach
```bash
mvn exec:java -Dexec.mainClass="tests.SwitchToWindowStream"
```

---

## 📊 Expected Output

```
🏠 Parent Window: CDwindow-1234567890ABCDEF
🎯 Found matching window: Facebook – log in or sign up
✅ Switched to: Facebook – log in or sign up
🔗 Current URL: https://www.facebook.com/naukri.official
🔙 Back to Parent: Naukri.com - Jobs, Recruitment, Career...
```

---

## 🎓 Learning Outcomes

After completing this project, you will understand:

✅ How to handle multiple browser windows/tabs in Selenium  
✅ Difference between window handles and switching contexts  
✅ When to use traditional loops vs Java Streams  
✅ Real-world automation scenarios (social media validation)  
✅ Best practices for driver management and cleanup

---

## 🤝 Contributing

Found a bug or want to improve the code? Feel free to:
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/improvement`)
3. Commit changes (`git commit -am 'Add new feature'`)
4. Push to branch (`git push origin feature/improvement`)
5. Create a Pull Request

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## ✍️ Author

**Saran** — *AI-Augmented SDET Journey*

---

<div align="center">

**⭐ Star this repo if you found it helpful!**

Made with ❤️ and ☕ by automation enthusiasts

</div>
