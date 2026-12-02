package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class MyProfilePage extends BasePage {

	@FindBy(css = "[data-test=\"first-name\"]")
	private WebElement firstNameField;

	@FindBy(css = "[data-test=\"last-name\"]")
	private WebElement lastNameField;

	@FindBy(css = "[data-test=\"email\"]")
	private WebElement emailField;

	@FindBy(css = "[data-test=\"phone\"]")
	private WebElement phoneField;

	@FindBy(css = "[data-test=\"street\"]")
	private WebElement streetField;

	@FindBy(css = "[data-test=\"city\"]")
	private WebElement cityField;

	@FindBy(css = "[data-test=\"state\"]")
	private WebElement stateField;

	@FindBy(css = "[data-test=\"postal_code\"]")
	private WebElement postalCodeField;

	@FindBy(css = "[data-test=\"country\"]")
	private WebElement countryField;

	public MyProfilePage(WebDriver driver) {
		super(driver);
	}

	private String getFieldValue(WebElement element) {
		String value = element.getAttribute("value");
		if (value != null && !value.isEmpty()) {
			return value.trim();
		}
		return element.getText().trim();
	}

	public String getFirstName() {
		return getFieldValue(firstNameField);
	}

	public String getLastName() {
		return getFieldValue(lastNameField);
	}

	public String getEmail() {
		return getFieldValue(emailField);
	}

	public String getPhone() {
		return getFieldValue(phoneField);
	}

	public String getStreet() {
		return getFieldValue(streetField);
	}

	public String getCity() {
		return getFieldValue(cityField);
	}

	public String getState() {
		return getFieldValue(stateField);
	}

	public String getPostalCode() {
		return getFieldValue(postalCodeField);
	}

	public String getCountry() {
		return getFieldValue(countryField);
	}
}
