package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ProductPage extends BasePage {

	@FindBy(css = "button[data-test='add-to-cart']")
	private List<WebElement> addToCartButtons;

	public ProductPage(WebDriver driver) {
		super(driver);
	}

	public void addToCart() {
		wait.until(d -> addToCartButtons != null && !addToCartButtons.isEmpty());
		WebElement btn = addToCartButtons.get(0);

		((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
		try {
			wait.until(ExpectedConditions.elementToBeClickable(btn)).click();
		} catch (ElementClickInterceptedException e) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
		}
		pause(800);
	}
}
