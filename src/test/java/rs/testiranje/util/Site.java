package rs.testiranje.util;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Pomocna klasa sa svim akcijama na sajtu https://automationexercise.com */
public class Site {

    public static final String BASE = "https://automationexercise.com";

    /** Proizvod dodat u korpu (kategorija, naziv i cena u Rs.). */
    public record Product(String category, String name, int price) {
    }

    /** Jedan red u korpi. */
    public record CartItem(String name, int unitPrice, int quantity, int total) {
    }

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final JavascriptExecutor js;

    public Site(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

    // ------------------------------------------------------------------ osnovno

    public void open(String path) {
        driver.get(BASE + path);
        removeAds();
    }

    /** Sajt ima Google reklame koje mogu da prekriju elemente; uklanjamo ih iz DOM-a. */
    public void removeAds() {
        try {
            js.executeScript("document.querySelectorAll("
                    + "'ins.adsbygoogle, iframe[id^=aswift], iframe[id^=google_ads], #google_vignette, .google-auto-placed'"
                    + ").forEach(e => e.remove());");
        } catch (WebDriverException ignored) {
            // reklame nisu bitne za test
        }
    }

    public WebElement find(By by) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public boolean isVisible(By by) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(by));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void click(By by) {
        WebElement element = find(by);
        removeAds();
        jsClick(element);
    }

    private void jsClick(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
    }

    public void type(By by, String text) {
        WebElement element = waitVisible(by);
        element.clear();
        element.sendKeys(text);
    }

    public String text(By by) {
        return normalize(waitVisible(by).getText());
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    /** Vreme (ms) potrebno da se stranica potpuno ucita. */
    public long measureLoad(String path) {
        long start = System.nanoTime();
        driver.get(BASE + path);
        long ms = (System.nanoTime() - start) / 1_000_000;
        removeAds();
        return ms;
    }

    private static String content(WebElement element) {
        return normalize(element.getAttribute("textContent"));
    }

    private static String normalize(String s) {
        return s == null ? "" : s.replaceAll("\\s+", " ").trim();
    }

    public static int parsePrice(String text) {
        return Integer.parseInt(text.replaceAll("[^0-9]", ""));
    }

    // ------------------------------------------------------- registracija / prijava

    public void startSignup(String name, String email) {
        open("/login");
        type(By.cssSelector("[data-qa='signup-name']"), name);
        type(By.cssSelector("[data-qa='signup-email']"), email);
        click(By.cssSelector("[data-qa='signup-button']"));
    }

    public void fillAccountForm(TestUser u) {
        wait.until(ExpectedConditions.urlContains("/signup"));
        removeAds();
        click(By.id("Mr".equals(u.title()) ? "id_gender1" : "id_gender2"));
        type(By.id("password"), u.password());
        new Select(find(By.id("days"))).selectByValue(u.day());
        new Select(find(By.id("months"))).selectByVisibleText(u.month());
        new Select(find(By.id("years"))).selectByValue(u.year());
        type(By.id("first_name"), u.firstName());
        type(By.id("last_name"), u.lastName());
        type(By.id("company"), u.company());
        type(By.id("address1"), u.address1());
        type(By.id("address2"), u.address2());
        new Select(find(By.id("country"))).selectByVisibleText(u.country());
        type(By.id("state"), u.state());
        type(By.id("city"), u.city());
        type(By.id("zipcode"), u.zipcode());
        type(By.id("mobile_number"), u.mobile());
        click(By.cssSelector("[data-qa='create-account']"));
    }

    public void continueAfterAccountCreated() {
        click(By.cssSelector("a[data-qa='continue-button']"));
    }

    public void login(String email, String password) {
        open("/login");
        type(By.cssSelector("[data-qa='login-email']"), email);
        type(By.cssSelector("[data-qa='login-password']"), password);
        click(By.cssSelector("[data-qa='login-button']"));
    }

    public boolean isLoggedIn() {
        return !driver.findElements(By.xpath("//a[contains(.,'Logged in as')]")).isEmpty();
    }

    public String loggedInName() {
        return content(find(By.xpath("//a[contains(.,'Logged in as')]/b")));
    }

    public void logout() {
        click(By.cssSelector("a[href='/logout']"));
        wait.until(ExpectedConditions.urlContains("/login"));
    }

    public void ensureLoggedOut() {
        open("/");
        if (isLoggedIn()) {
            logout();
        }
    }

    public void ensureLoggedIn(TestUser u) {
        open("/");
        if (!isLoggedIn()) {
            login(u.email(), u.password());
        }
    }

    public void deleteAccount() {
        click(By.cssSelector("a[href='/delete_account']"));
    }

    // ------------------------------------------------------------------- korpa

    /** Dodaje prvi proizvod iz kategorije (/category_products/{id}) u korpu. */
    public Product addFirstProductFromCategory(int categoryId) {
        open("/category_products/" + categoryId);
        String category = content(find(By.cssSelector(".features_items h2.title")));
        WebElement card = find(By.cssSelector(".features_items .product-image-wrapper"));
        String name = content(card.findElement(By.cssSelector(".productinfo p")));
        int price = parsePrice(content(card.findElement(By.cssSelector(".productinfo h2"))));
        removeAds();
        jsClick(card.findElement(By.cssSelector(".productinfo a.add-to-cart")));
        dismissCartModal();
        return new Product(category, name, price);
    }

    /** Otvara stranicu proizvoda, zadaje kolicinu i dodaje ga u korpu. */
    public Product addFromDetails(int productId, int quantity) {
        open("/product_details/" + productId);
        String name = content(find(By.cssSelector(".product-information h2")));
        int price = parsePrice(content(find(By.cssSelector(".product-information span span"))));
        WebElement qty = waitVisible(By.id("quantity"));
        qty.clear();
        qty.sendKeys(String.valueOf(quantity));
        click(By.cssSelector("button.cart"));
        dismissCartModal();
        return new Product("Detalji proizvoda", name, price);
    }

    private void dismissCartModal() {
        waitVisible(By.id("cartModal"));
        click(By.cssSelector("#cartModal button.close-modal"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("cartModal")));
    }

    public List<CartItem> readCart() {
        open("/view_cart");
        List<CartItem> items = new ArrayList<>();
        for (WebElement row : driver.findElements(By.cssSelector("#cart_info_table tbody tr"))) {
            String name = content(row.findElement(By.cssSelector("td.cart_description h4 a")));
            int unit = parsePrice(content(row.findElement(By.cssSelector("td.cart_price p"))));
            int qty = Integer.parseInt(content(row.findElement(By.cssSelector("td.cart_quantity button"))));
            int total = parsePrice(content(row.findElement(By.cssSelector("td.cart_total p.cart_total_price"))));
            items.add(new CartItem(name, unit, qty, total));
        }
        return items;
    }

    public void removeFirstCartItem() {
        List<WebElement> delete = driver.findElements(By.cssSelector("a.cart_quantity_delete"));
        int before = delete.size();
        jsClick(delete.get(0));
        wait.until(d -> d.findElements(By.cssSelector("a.cart_quantity_delete")).size() < before);
    }

    public void clearCart() {
        open("/view_cart");
        for (int i = 0; i < 30 && !driver.findElements(By.cssSelector("a.cart_quantity_delete")).isEmpty(); i++) {
            removeFirstCartItem();
        }
    }

    // -------------------------------------------------------------- checkout/profil

    /** Idemo na checkout, gde sajt prikazuje podatke naloga (adresa za dostavu i fakturisanje). */
    public void openCheckout() {
        open("/view_cart");
        click(By.cssSelector("a.check_out"));
        wait.until(ExpectedConditions.urlContains("/checkout"));
        removeAds();
    }

    /** @param id "address_delivery" ili "address_invoice" */
    public String checkoutAddress(String id) {
        return content(find(By.id(id)));
    }

    // ----------------------------------------------------------------- pretraga

    public List<String> searchProducts(String term) {
        open("/products");
        type(By.id("search_product"), term);
        click(By.id("submit_search"));
        wait.until(ExpectedConditions.urlContains("search="));
        List<String> names = new ArrayList<>();
        for (WebElement p : driver.findElements(By.cssSelector(".features_items .productinfo p"))) {
            names.add(content(p));
        }
        return names;
    }

    // ------------------------------------------------------------ podaci o kompaniji

    public Map<String, String> collectCompanyInfo() {
        Map<String, String> info = new LinkedHashMap<>();

        open("/");
        info.put("Naziv sajta (title)", driver.getTitle());
        info.put("Adresa sajta", BASE);
        info.put("Naslov na početnoj strani", firstContent("#slider h1"));
        info.put("Opis / slogan", firstContent("#slider h2"));
        info.put("Kategorije proizvoda", allContent(".category-products .panel-title a", ", "));
        info.put("Brendovi (broj proizvoda)", allContent(".brands-name li a", "; "));
        info.put("Autorska prava (footer)", firstContent(".footer-bottom p"));

        open("/products");
        info.put("Broj proizvoda na sajtu",
                String.valueOf(driver.findElements(By.cssSelector(".features_items .product-image-wrapper")).size()));

        open("/contact_us");
        info.put("Kontakt sekcija", firstContent(".contact-info"));
        String body = String.valueOf(js.executeScript("return document.body.textContent;"));
        Matcher m = Pattern.compile("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+").matcher(body);
        List<String> emails = new ArrayList<>();
        while (m.find()) {
            if (!emails.contains(m.group())) {
                emails.add(m.group());
            }
        }
        info.put("Kontakt email adrese", emails.isEmpty() ? "N/A" : String.join(", ", emails));
        return info;
    }

    private String firstContent(String css) {
        List<WebElement> els = driver.findElements(By.cssSelector(css));
        return els.isEmpty() ? "N/A" : content(els.get(0));
    }

    private String allContent(String css, String separator) {
        List<String> parts = new ArrayList<>();
        for (WebElement e : driver.findElements(By.cssSelector(css))) {
            String t = content(e);
            if (!t.isEmpty()) {
                parts.add(t);
            }
        }
        return parts.isEmpty() ? "N/A" : String.join(separator, parts);
    }
}
