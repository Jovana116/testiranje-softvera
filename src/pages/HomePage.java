package pages;

import java.util.List;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class HomePage extends BasePage {

	@FindBy(css = "[data-test=\"nav-sign-in\"]")
	private WebElement logInLink;

	@FindBy(css = "[data-test=\"nav-menu\"]")
	private WebElement navMenu;

	@FindBy(css = "[data-test=\"nav-my-account\"]")
	private WebElement myAccountLink;

	@FindBy(css = "[data-test=\"nav-profile\"]")
	private WebElement profileLink;
	@FindBy(css = "[data-test='product-link'], .card a[href*='/product'], .card .card-img-top")
	private List<WebElement> productClickables;

	@FindBy(css = ".fa-cart-shopping")
	private WebElement cartIcon;

	@FindBy(css = "div.container-fluid.text-center.bg-light.py-2")
	private WebElement footerCompanyInfo;

	public HomePage(WebDriver driver) {
		super(driver);
	}

	public void goToLogInPage() {
		wait.until(ExpectedConditions.elementToBeClickable(logInLink)).click();
	}

	public boolean isOnHomePage() {
		return driver.getCurrentUrl().contains("practicesoftwaretesting.com");
	}

	public boolean isUserLoggedIn() {
		try {
			return wait.until(ExpectedConditions.visibilityOf(navMenu)).isDisplayed();
		} catch (Exception e) {
			return false;
		}
	}

	public String getCompanyInfo() {
		wait.until(ExpectedConditions.visibilityOf(footerCompanyInfo));
		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});",
				footerCompanyInfo);
		return footerCompanyInfo.getText();
	}

	public void goToProfilePage() {
		wait.until(ExpectedConditions.elementToBeClickable(navMenu)).click();
		wait.until(ExpectedConditions.elementToBeClickable(myAccountLink)).click();
		wait.until(ExpectedConditions.elementToBeClickable(profileLink)).click();
	}

	public void waitForGrid() {
		wait.until(d -> productClickables != null && productClickables.size() > 0);
	}

	public void openProductByIndex(int index) {
		waitForGrid();
		if (index < 0 || index >= productClickables.size()) {
			throw new IllegalArgumentException("No product at index: " + index);
		}
		WebElement product = productClickables.get(index);

		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", product);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(product)).click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", product);
		}
		pause(1000);
	}

	public void openCart() {
		wait.until(ExpectedConditions.elementToBeClickable(cartIcon)).click();
		pause(1000);
	}
}
