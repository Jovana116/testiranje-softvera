package tests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import pages.HomePage;
import pages.LoginPage;
import utils.TestReporter;

import static org.junit.Assert.assertTrue;

public class LoginTest {
	private WebDriver driver;

	@Rule
	public TestReporter testReporter = new TestReporter();

	@Before
	public void setUp() {
		
		System.setProperty("webdriver.gecko.driver", "C:/Drivers/geckodriver.exe");
		FirefoxOptions options = new FirefoxOptions();
		options.setBinary("C:/Program Files/Mozilla Firefox/firefox.exe");
		driver = new FirefoxDriver(options);
		
		driver.manage().deleteAllCookies();
		driver.manage().window().maximize();
		driver.get("https://practicesoftwaretesting.com/");
		
	}

	@Test
	public void loginTest() {
		HomePage home = new HomePage(driver);
		home.pause(2000);
		home.goToLogInPage();

		home.pause(2000);
		LoginPage loginPage = new LoginPage(driver);
		loginPage.loginAs(utils.TestData.registeredEmail, utils.TestData.registeredPassword);

		home.pause(3000);
		assertTrue("User should be logged in!", home.isUserLoggedIn());
	}

	@After
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
