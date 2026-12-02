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
import pages.MyProfilePage;
import utils.TestData;
import utils.TestReporter;

import static org.junit.Assert.assertEquals;

public class MyProfileTest {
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
	public void verifyProfileData() {

		HomePage homePage = new HomePage(driver);
		homePage.pause(2000);

		homePage.goToLogInPage();
		homePage.pause(2000);

		LoginPage loginPage = new LoginPage(driver);
		loginPage.loginAs(TestData.registeredEmail, TestData.registeredPassword);
		homePage.pause(2000);

		homePage.goToProfilePage();
		homePage.pause(2000);

		MyProfilePage profilePage = new MyProfilePage(driver);
		assertEquals(TestData.firstName, profilePage.getFirstName());
		homePage.pause(500);

		assertEquals(TestData.lastName, profilePage.getLastName());
		homePage.pause(500);

		assertEquals(TestData.registeredEmail, profilePage.getEmail());
		homePage.pause(500);

		assertEquals(TestData.phone, profilePage.getPhone());
		homePage.pause(500);

		assertEquals(TestData.street, profilePage.getStreet());
		homePage.pause(500);

		assertEquals(TestData.city, profilePage.getCity());
		homePage.pause(500);

		assertEquals(TestData.state, profilePage.getState());
		homePage.pause(500);

		assertEquals(TestData.postalCode, profilePage.getPostalCode());
		homePage.pause(500);

		assertEquals(TestData.country, profilePage.getCountry());
		homePage.pause(1000);
	}

	@After
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
