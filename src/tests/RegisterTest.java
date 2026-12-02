package tests;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import pages.HomePage;
import pages.RegisterPage;
import pages.LoginPage;
import utils.TestReporter;

import static org.junit.Assert.assertTrue;

public class RegisterTest {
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
	public void testUserRegistration() {

		HomePage homePage = new HomePage(driver);
		homePage.pause(2000);
		homePage.goToLogInPage();

		homePage.pause(2000);
		LoginPage loginInPage = new LoginPage(driver);
		loginInPage.goToRegisterPage();

		homePage.pause(2000);
		RegisterPage registerPage = new RegisterPage(driver);

		String firstName = "Petar";
		String lastName = "Petrovic";
		String date = "2003-02-03";
		String street = "Hettinger Square";
		String postalCode = "11000";
		String houseNumber ="32";
		String city = "Belgrade";
		String state = "Serbia";
		String country = "Serbia";
		String phone = "0612345678";
		String email = "PetarPetrovic" + System.currentTimeMillis() + "@testmail.com";
		String password = "FtnCacak555!";
		registerPage.fillForm(firstName, lastName, date, street, postalCode, houseNumber, city, state, country, phone, email,
				password);
		registerPage.submitRegistration();
		registerPage.pause(4000);
		utils.TestData.firstName = firstName;
		utils.TestData.lastName = lastName;
		utils.TestData.street = street;
		utils.TestData.postalCode = postalCode;
		utils.TestData.houseNumber= houseNumber;
		utils.TestData.city = city;
		utils.TestData.state = state;
		utils.TestData.country = "RS";
		utils.TestData.phone = phone;
		utils.TestData.registeredEmail = email;
		utils.TestData.registeredPassword = password;

		homePage.pause(2000);
		LoginPage loginPage = new LoginPage(driver);
		loginPage.loginAs(email, "FtnCacak555!");

		homePage.pause(3000);
		assertTrue("User should be registered and logged in!", homePage.isUserLoggedIn());
	}

	@After
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
