package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class RegisterPage extends BasePage {

	@FindBy(css = "[data-test=\"first-name\"]")
	private WebElement firstName;

	@FindBy(css = "[data-test=\"last-name\"]")
	private WebElement lastName;

	@FindBy(css = "[data-test=\"dob\"]")
	private WebElement dob;

	@FindBy(css = "[data-test=\"street\"]")
	private WebElement street;

	@FindBy(css = "[data-test=\"postal_code\"]")
	private WebElement postalCode;
	
	@FindBy(css = "[data-test=\"house_number\"]")
	private WebElement houseNumber1;
	
	@FindBy(css = "[data-test=\"city\"]")
	private WebElement city;

	@FindBy(css = "[data-test=\"state\"]")
	private WebElement state;

	@FindBy(css = "[data-test=\"country\"]")
	private WebElement country;

	@FindBy(css = "[data-test=\"phone\"]")
	private WebElement phone;

	@FindBy(css = "[data-test=\"email\"]")
	private WebElement email;

	@FindBy(css = "[data-test=\"password\"]")
	private WebElement password;

	@FindBy(css = "[data-test=\"register-submit\"]")
	private WebElement registerButton;

	public RegisterPage(WebDriver driver) {
		super(driver);
	}

	public void fillForm(String fName, String lName, String date, String streetTxt, String postal, String houseNumber, String cityTxt,
			String stateTxt, String countryTxt, String phoneTxt, String emailTxt, String passTxt) {

		wait.until(ExpectedConditions.visibilityOf(firstName)).sendKeys(fName);
		lastName.sendKeys(lName);
		dob.sendKeys(date);
		street.sendKeys(streetTxt);
		postalCode.sendKeys(postal);
		houseNumber1.sendKeys(houseNumber);
		city.sendKeys(cityTxt);
		state.sendKeys(stateTxt);
		country.sendKeys(countryTxt);
		phone.sendKeys(phoneTxt);
		email.sendKeys(emailTxt);
		password.sendKeys(passTxt);
	}

	public void submitRegistration() {
		wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();
	}
}
