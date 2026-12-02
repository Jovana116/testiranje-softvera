package tests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import pages.CartPage;
import pages.HomePage;
import pages.ProductPage;
import utils.TestReporter;
import utils.ReportManager;

import static org.junit.Assert.assertEquals;

public class CartTest {
	private WebDriver driver;
	@Rule
	public TestReporter testReporter = new TestReporter();

	@Before
	public void setUp() {

		System.setProperty("webdriver.gecko.driver", "C:/Drivers/geckodriver.exe");
		FirefoxOptions options = new FirefoxOptions();
		options.setBinary("C:/Program Files/Mozilla Firefox/firefox.exe");
		driver = new FirefoxDriver(options);

		driver.manage().window().maximize();
		driver.get("https://practicesoftwaretesting.com/");
	}

	@Test
	public void addThreeProductsToCart() {
		final String testName = "addThreeProductsToCart";

		HomePage home = new HomePage(driver);
		home.openProductByIndex(0);
		new ProductPage(driver).addToCart();
		driver.navigate().back();
		home.waitForGrid();

		home.openProductByIndex(1);
		new ProductPage(driver).addToCart();
		driver.navigate().back();
		home.waitForGrid();

		home.openProductByIndex(2);
		new ProductPage(driver).addToCart();

		home.openCart();
		CartPage cart = new CartPage(driver);

		cart.printCartItems();

		int count = cart.getCartItemCount();
		assertEquals("Broj proizvoda u korpi nije tačan!", 3, count);

		double expected = cart.calculateExpectedTotal();
		double displayed = cart.getDisplayedTotal();

		ReportManager.logInfo(testName, "Expected total: $" + expected);
		ReportManager.logInfo(testName, "Displayed total: " + displayed);

		if (Math.abs(expected - displayed) < 0.01) {
			ReportManager.logTestResult(testName, "Cene se poklapaju! Ukupno: $" + displayed, true);
		} else {
			ReportManager.logTestResult(testName,
					"Cene se NE poklapaju! Expected: $" + expected + " | Displayed: $" + displayed, false);
		}

		assertEquals("Ukupna cena nije ispravna!", expected, displayed, 0.01);
	}

	@After
	public void tearDown() {
		if (driver != null)
			driver.quit();
	}

}
