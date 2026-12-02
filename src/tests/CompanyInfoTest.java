package tests;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import pages.HomePage;
import utils.ReportManager;

import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.logging.Logger;

public class CompanyInfoTest {

	private WebDriver driver;
	private static final Logger logger = Logger.getLogger(CompanyInfoTest.class.getName());
	private static final String REPORT_FILE = "test-report.txt";

	@Before
	public void setUp() {

		System.setProperty("webdriver.gecko.driver", "C:/Drivers/geckodriver.exe");
		FirefoxOptions options = new FirefoxOptions();
		options.setBinary("C:/Program Files/Mozilla Firefox/firefox.exe");
		driver = new FirefoxDriver(options);

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.manage().window().maximize();
		driver.get("https://practicesoftwaretesting.com/");
	}

	@Test
	public void testCompanyInfoFooter() {
		String testName = "CompanyInfoTest";

		ReportManager.logTestResult(testName, "Test started", true);

		try {
			HomePage homePage = new HomePage(driver);
			String companyInfo = homePage.getCompanyInfo();

			Assert.assertTrue("Company info footer not found!", companyInfo.contains("DEMO application"));

			logger.info("Company Info: " + companyInfo);

			try (FileWriter writer = new FileWriter(REPORT_FILE, true)) {
				writer.write("Test Name: " + testName + "\n");
				writer.write("Result: PASSED\n");
				writer.write("Company Info:\n" + companyInfo + "\n");
				writer.write("-------------------------------------------------\n");
			}

			ReportManager.logTestResult(testName, "Company info retrieved and report saved", true);

		} catch (Exception e) {
			ReportManager.logTestResult(testName, "Test failed: " + e.getMessage(), false);

			try (FileWriter writer = new FileWriter(REPORT_FILE, true)) {
				writer.write("Test Name: " + testName + "\n");
				writer.write("Result: FAILED\n");
				writer.write("Error: " + e.getMessage() + "\n");
				writer.write("-------------------------------------------------\n");
			} catch (IOException io) {
				logger.severe("Could not write to report file: " + io.getMessage());
			}

			Assert.fail("Test failed due to exception: " + e.getMessage());
		}
	}

	@After
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}

}
