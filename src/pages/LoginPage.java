package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginPage extends BasePage {

	@FindBy(css = "[data-test=\"email\"]")
	private WebElement emailField;

	@FindBy(css = "[data-test=\"password\"]")
	private WebElement passwordField;

	@FindBy(css = "[data-test=\"login-submit\"]")
	private WebElement loginButton;

	@FindBy(css = "[data-test=\"register-link\"]")
	private WebElement registerLink;

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public void goToRegisterPage() {
		registerLink.click();
	}

	public boolean isRegisterLinkDisplayed() {
		return registerLink.isDisplayed();
	}

	public String getRegisterLinkText() {
		return registerLink.getText();
	}

	public void enterEmail(String email) {
		wait.until(ExpectedConditions.visibilityOf(emailField)).clear();
		emailField.sendKeys(email);
	}

	public void enterPassword(String password) {
		wait.until(ExpectedConditions.visibilityOf(passwordField)).clear();
		passwordField.sendKeys(password);
	}

	public void submitLogin() {
		wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
	}

	public void loginAs(String email, String password) {
		enterEmail(email);
		enterPassword(password);
		submitLogin();
	}
}
