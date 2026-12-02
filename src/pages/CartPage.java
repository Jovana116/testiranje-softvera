	package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.ReportManager;

import java.util.List;

public class CartPage extends BasePage {

    @FindBy(css = "[data-test='product-title']")
    private List<WebElement> productTitles;

    @FindBy(css = "[data-test='product-price']")
    private List<WebElement> productPrices;

    @FindBy(css = "[data-test='product-quantity']")
    private List<WebElement> productQuantities;

    @FindBy(css = "[data-test='cart-total']")
    private WebElement cartTotal;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public int getCartItemCount() {
        wait.until(ExpectedConditions.visibilityOfAllElements(productTitles));
        return productTitles.size();
    }

    public double getDisplayedTotal() {
        wait.until(ExpectedConditions.visibilityOf(cartTotal));
        String raw = cartTotal.getText().replace("$", "").trim();
        return Double.parseDouble(raw);
    }

    public double calculateExpectedTotal() {
        double sum = 0.0;
        for (int i = 0; i < productPrices.size(); i++) {
            String priceRaw = productPrices.get(i).getText().replace("$", "").trim();
            double price = Double.parseDouble(priceRaw);

            String qtyRaw = productQuantities.get(i).getAttribute("value");
            int qty = Integer.parseInt(qtyRaw);

            sum += price * qty;
        }
        return sum;
    }

    public void printCartItems() {
        String testName = "addThreeProductsToCart";

        for (int i = 0; i < productTitles.size(); i++) {
            String title = productTitles.get(i).getText();
            String price = productPrices.get(i).getText();
            String qty = productQuantities.get(i).getAttribute("value");

            ReportManager.logInfo(
                testName,
                "Item: " + title + " | Price: " + price + " | Qty: " + qty
            );
        }

        ReportManager.logInfo(
            testName,
            "Displayed total: $" + cartTotal.getText()
        );
    }
}
