package tests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.TestReporter;
import utils.ReportManager;

import java.time.Duration;

public class PerformanceTest {
	private WebDriver driver;
	private WebDriverWait wait;

	@Rule
	public TestReporter testReporter = new TestReporter();

	@Before
	public void setUp() {
		
		System.setProperty("webdriver.gecko.driver", "C:/Drivers/geckodriver.exe");
		FirefoxOptions options = new FirefoxOptions();
		options.setBinary("C:/Program Files/Mozilla Firefox/firefox.exe");
		driver = new FirefoxDriver(options);
		
		driver.manage().window().maximize();
		wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		
	}

	@Test
	public void measurePageLoadTimes() {
		final String testName = "measurePageLoadTimes";

		String baseUrl = "https://practicesoftwaretesting.com/";

		String[][] pages = { { baseUrl, "[data-test='nav-sign-in']" },
				{ baseUrl + "auth/login", "[data-test='email']" },
				{ baseUrl + "auth/register", "[data-test='first-name']" },
				{ baseUrl + "contact", "[data-test='nav-contact']" },
				{ baseUrl + "category/hand-tools", "[data-test='page-title']" } };

		double totalTime = 0;

		for (String[] page : pages) {
			String url = page[0];
			By locator = By.cssSelector(page[1]);

			long start = System.currentTimeMillis();
			driver.get(url);

			wait.until(ExpectedConditions.visibilityOfElementLocated(locator));

			long end = System.currentTimeMillis();

			double loadTime = (end - start) / 1000.0;
			totalTime += loadTime;

			ReportManager.logInfo(testName, "Page " + url + " loaded in " + loadTime + "s");
		}

		double average = totalTime / pages.length;
		String avgFormatted = String.format("%.3f", average);
		ReportManager.logInfo(testName, "Average load time across " + pages.length + " pages: " + avgFormatted + "s");
	}

	@After
	public void tearDown() {
		if (driver != null)
			driver.quit();
	}
}
