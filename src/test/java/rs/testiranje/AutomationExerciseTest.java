package rs.testiranje;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import rs.testiranje.util.Description;
import rs.testiranje.util.Logger;
import rs.testiranje.util.ReportExtension;
import rs.testiranje.util.Site;
import rs.testiranje.util.Site.CartItem;
import rs.testiranje.util.Site.Product;
import rs.testiranje.util.TestUser;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Selenium + JUnit 5 testovi za https://automationexercise.com
 * Testovi se izvrsavaju redom (TC01..TC16) jer dele isti nalog i isti browser.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@ExtendWith(ReportExtension.class)
class AutomationExerciseTest {

    /** Maksimalno dozvoljeno prosecno vreme ucitavanja stranice (ms). */
    private static final long MAX_AVG_LOAD_MS = 15_000;

    /** Stranice za test performansi. */
    private static final List<String> PAGES = List.of(
            "/", "/products", "/login", "/view_cart", "/contact_us", "/test_cases", "/api_list");

    /** Kategorije (Women-Dress, Men-Tshirts, Kids-Dress) iz kojih dodajemo proizvode u korpu. */
    private static final int[] CATEGORY_IDS = {1, 3, 4};

    private WebDriver driver;
    private Site site;
    private final TestUser user = TestUser.random();
    private final List<Product> addedProducts = new ArrayList<>();

    @BeforeAll
    void setUp() {
        Logger.init(Site.BASE);
        Logger.detail("Test nalog: " + user.name() + " / " + user.email());

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--disable-notifications",
                "--disable-popup-blocking", "--remote-allow-origins=*");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new", "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        site = new Site(driver);
    }

    @AfterAll
    void tearDown() {
        Logger.summary();
        if (driver != null) {
            driver.quit();
        }
    }

    // =================================================================
    //  OBAVEZNI TESTOVI
    // =================================================================

    @Test
    @Order(1)
    @DisplayName("TC01 - Registracija naloga korisnika")
    @Description("Popunjava formu za registraciju (bez email potvrde) i proverava da je nalog kreiran i da je korisnik ulogovan.")
    void registracija() {
        site.startSignup(user.name(), user.email());
        site.fillAccountForm(user);

        assertTrue(site.text(By.cssSelector("h2[data-qa='account-created']")).equalsIgnoreCase("Account Created!"),
                "Poruka 'ACCOUNT CREATED!' nije prikazana");
        site.continueAfterAccountCreated();

        assertTrue(site.isLoggedIn(), "Korisnik nije ulogovan nakon registracije");
        assertEquals(user.name(), site.loggedInName(), "Ime u zaglavlju se razlikuje od unetog");
    }

    @Test
    @Order(2)
    @DisplayName("TC02 - Prijava korisnika")
    @Description("Odjavljuje korisnika pa se prijavljuje sa email-om i lozinkom iz registracije; test prolazi ako je prijava uspesna.")
    void prijava() {
        site.ensureLoggedOut();
        site.login(user.email(), user.password());

        assertTrue(site.isLoggedIn(), "Prijava nije uspela - nema teksta 'Logged in as'");
        assertEquals(user.name(), site.loggedInName(), "Prijavljen je pogresan korisnik");
    }

    @Test
    @Order(3)
    @DisplayName("TC03 - Podaci sa profila jednaki podacima iz registracije")
    @Description("Sajt nema posebnu stranicu profila, pa se podaci naloga (ime, kompanija, adresa, grad, drzava, zip, telefon) "
            + "citaju sa checkout stranice (adresa za dostavu i fakturisanje) i porede sa podacima unetim pri registraciji.")
    void podaciProfilaJednakiPodacimaIzRegistracije() {
        site.ensureLoggedIn(user);
        site.clearCart();
        site.addFirstProductFromCategory(CATEGORY_IDS[0]);
        site.openCheckout();

        Map<String, String> expected = new LinkedHashMap<>();
        expected.put("Titula i ime", user.title() + ". " + user.firstName() + " " + user.lastName());
        expected.put("Kompanija", user.company());
        expected.put("Adresa 1", user.address1());
        expected.put("Adresa 2", user.address2());
        expected.put("Grad", user.city());
        expected.put("Drzava/pokrajina", user.state());
        expected.put("Postanski broj", user.zipcode());
        expected.put("Zemlja", user.country());
        expected.put("Telefon", user.mobile());

        String delivery = site.checkoutAddress("address_delivery");
        String invoice = site.checkoutAddress("address_invoice");

        List<String> mismatches = new ArrayList<>();
        expected.forEach((field, value) -> {
            boolean okDelivery = delivery.contains(value);
            boolean okInvoice = invoice.contains(value);
            Logger.detail(String.format("%-18s očekivano='%s'  dostava=%s  fakturisanje=%s",
                    field, value, okDelivery ? "OK" : "GREŠKA", okInvoice ? "OK" : "GREŠKA"));
            if (!okDelivery || !okInvoice) {
                mismatches.add(field);
            }
        });

        boolean nameOk = user.name().equals(site.loggedInName());
        Logger.detail("Korisničko ime        očekivano='" + user.name() + "'  zaglavlje=" + (nameOk ? "OK" : "GREŠKA"));
        if (!nameOk) {
            mismatches.add("Korisnicko ime");
        }

        assertTrue(mismatches.isEmpty(), "Podaci se ne poklapaju za: " + mismatches);
    }

    @Test
    @Order(4)
    @DisplayName("TC04 - Dodavanje 3 proizvoda iz razlicitih kategorija u korpu")
    @Description("Dodaje po jedan proizvod iz tri razlicite kategorije i proverava da su svi prisutni u korpi.")
    void dodavanjeTriProizvodaUKorpu() {
        site.ensureLoggedIn(user);
        site.clearCart();
        addedProducts.clear();

        for (int id : CATEGORY_IDS) {
            Product p = site.addFirstProductFromCategory(id);
            addedProducts.add(p);
            Logger.detail(String.format("Dodato: [%s] %s (Rs. %d)", p.category(), p.name(), p.price()));
        }

        Set<String> categories = new LinkedHashSet<>();
        addedProducts.forEach(p -> categories.add(p.category()));
        assertEquals(3, categories.size(), "Proizvodi nisu iz 3 razlicite kategorije: " + categories);

        List<CartItem> cart = site.readCart();
        assertEquals(3, cart.size(), "U korpi nije tacno 3 proizvoda");
        for (Product p : addedProducts) {
            assertTrue(cart.stream().anyMatch(c -> c.name().equalsIgnoreCase(p.name())),
                    "Proizvod nije u korpi: " + p.name());
        }
    }

    @Test
    @Order(5)
    @DisplayName("TC05 - Provera ukupne cene proizvoda u korpi")
    @Description("Poredi zbir cena dodatih proizvoda (sa stranice kategorije) sa zbirom ukupnih cena u korpi, "
            + "i proverava da je u svakom redu cena x kolicina = ukupno.")
    void ukupnaCenaUKorpi() {
        assertFalse(addedProducts.isEmpty(), "Nema dodatih proizvoda (TC04 nije uspeo)");
        List<CartItem> cart = site.readCart();

        int expectedTotal = addedProducts.stream().mapToInt(Product::price).sum();
        int cartTotal = 0;
        for (CartItem item : cart) {
            assertEquals(item.unitPrice() * item.quantity(), item.total(),
                    "Pogresna ukupna cena reda za: " + item.name());
            Logger.detail(String.format("%s: %d x Rs.%d = Rs.%d",
                    item.name(), item.quantity(), item.unitPrice(), item.total()));
            cartTotal += item.total();
        }
        Logger.detail("Očekivani zbir: Rs." + expectedTotal + " | zbir u korpi: Rs." + cartTotal);

        assertEquals(expectedTotal, cartTotal, "Ukupna cena u korpi nije korektna");
    }

    @Test
    @Order(6)
    @DisplayName("TC06 - Performanse otvaranja stranica")
    @Description("Meri vreme otvaranja 7 razlicitih stranica i racuna prosek; prosek mora biti ispod 15000 ms.")
    void performanseOtvaranjaStranica() {
        Map<String, Long> times = new LinkedHashMap<>();
        for (String page : PAGES) {
            long ms = site.measureLoad(page);
            times.put(page, ms);
            Logger.detail(String.format("%-14s %6d ms", page, ms));
        }
        double avg = times.values().stream().mapToLong(Long::longValue).average().orElse(0);
        Logger.detail(String.format("Prosečno vreme otvaranja (%d stranica): %.0f ms", times.size(), avg));

        assertTrue(times.size() >= 5, "Potrebno je izmeriti bar 5 stranica");
        assertTrue(avg < MAX_AVG_LOAD_MS, String.format("Prosek %.0f ms prelazi limit od %d ms", avg, MAX_AVG_LOAD_MS));
    }

    @Test
    @Order(7)
    @DisplayName("TC07 - Prikupljanje podataka o kompaniji")
    @Description("Prikuplja podatke o kompaniji sa sajta (naslov, slogan, kategorije, brendovi, footer, kontakt) i upisuje ih u test-report.txt.")
    void podaciOKompaniji() {
        Map<String, String> info = site.collectCompanyInfo();
        Logger.logCompanyInfo(info);

        assertFalse(info.get("Naziv sajta (title)").isBlank(), "Naziv sajta nije pronadjen");
        long found = info.values().stream().filter(v -> !v.isBlank() && !"N/A".equals(v)).count();
        assertTrue(found >= 4, "Prikupljeno je premalo podataka o kompaniji: " + found);
    }

    // =================================================================
    //  DODATNI TESTOVI
    // =================================================================

    @Test
    @Order(8)
    @DisplayName("TC08 - Neuspesna prijava (pogresna lozinka)")
    @Description("Pokusava prijavu sa ispravnim email-om i pogresnom lozinkom; ocekuje poruku o gresci i da korisnik nije ulogovan.")
    void neuspesnaPrijava() {
        site.ensureLoggedOut();
        site.login(user.email(), "pogresnaLozinka!1");

        assertTrue(site.isVisible(By.xpath("//p[contains(text(),'incorrect')]")),
                "Poruka o pogresnom email-u/lozinki nije prikazana");
        assertFalse(site.isLoggedIn(), "Korisnik je ulogovan uprkos pogresnoj lozinci");
    }

    @Test
    @Order(9)
    @DisplayName("TC09 - Registracija sa vec postojecim email-om")
    @Description("Pokusava registraciju sa email-om koji vec postoji; ocekuje poruku 'Email Address already exist!'.")
    void registracijaSaPostojecimEmailom() {
        site.ensureLoggedOut();
        site.startSignup("Drugi Korisnik", user.email());

        assertTrue(site.isVisible(By.xpath("//p[contains(text(),'already exist')]")),
                "Poruka o vec postojecem email-u nije prikazana");
    }

    @Test
    @Order(10)
    @DisplayName("TC10 - Pretraga proizvoda")
    @Description("Pretrazuje proizvode po pojmu 'Jeans' i proverava da rezultati postoje i da sadrze trazeni pojam.")
    void pretragaProizvoda() {
        List<String> results = site.searchProducts("Jeans");
        Logger.detail("Pronađeno proizvoda: " + results.size() + " -> " + results);

        assertFalse(results.isEmpty(), "Pretraga nije vratila rezultate");
        assertTrue(results.stream().anyMatch(n -> n.toLowerCase().contains("jeans")),
                "Nijedan rezultat ne sadrzi trazeni pojam");
    }

    @Test
    @Order(11)
    @DisplayName("TC11 - Kolicina proizvoda u korpi")
    @Description("Sa stranice proizvoda dodaje proizvod u kolicini 4 i proverava kolicinu i ukupnu cenu u korpi.")
    void kolicinaProizvodaUKorpi() {
        site.ensureLoggedIn(user);
        site.clearCart();
        Product p = site.addFromDetails(1, 4);
        List<CartItem> cart = site.readCart();
        Logger.detail("Proizvod: " + p.name() + ", cena Rs." + p.price());

        assertEquals(1, cart.size(), "U korpi treba da bude tacno jedan red");
        assertEquals(4, cart.get(0).quantity(), "Kolicina u korpi nije 4");
        assertEquals(4 * p.price(), cart.get(0).total(), "Ukupna cena za kolicinu 4 nije korektna");
    }

    @Test
    @Order(12)
    @DisplayName("TC12 - Uklanjanje proizvoda iz korpe")
    @Description("Uklanja proizvod iz korpe i proverava da je korpa prazna.")
    void uklanjanjeProizvodaIzKorpe() {
        site.clearCart();

        assertTrue(site.readCart().isEmpty(), "Korpa nije prazna");
        assertTrue(site.isVisible(By.id("empty_cart")), "Poruka 'Cart is empty!' nije prikazana");
    }

    @Test
    @Order(13)
    @DisplayName("TC13 - Kontakt forma")
    @Description("Popunjava i salje formu 'Contact us'; ocekuje potvrdu u alert-u i poruku o uspesnom slanju.")
    void kontaktForma() {
        site.open("/contact_us");
        site.type(By.cssSelector("[data-qa='name']"), user.firstName() + " " + user.lastName());
        site.type(By.cssSelector("[data-qa='email']"), user.email());
        site.type(By.cssSelector("[data-qa='subject']"), "Test poruka");
        site.type(By.cssSelector("[data-qa='message']"), "Ovo je automatski test kontakt forme.");
        site.click(By.cssSelector("[data-qa='submit-button']"));
        site.acceptAlert();

        assertTrue(site.text(By.cssSelector("div.status.alert-success")).toLowerCase().contains("success"),
                "Poruka o uspesnom slanju nije prikazana");
    }

    @Test
    @Order(14)
    @DisplayName("TC14 - Pretplata na newsletter")
    @Description("Unosi email u polje za pretplatu u footer-u i proverava poruku o uspesnoj pretplati.")
    void pretplata() {
        site.open("/");
        site.type(By.id("susbscribe_email"), user.email());
        site.click(By.id("subscribe"));

        assertTrue(site.text(By.id("success-subscribe")).toLowerCase().contains("subscribed"),
                "Poruka o uspesnoj pretplati nije prikazana");
    }

    @Test
    @Order(15)
    @DisplayName("TC15 - Odjava korisnika")
    @Description("Prijavljuje korisnika, zatim ga odjavljuje i proverava da je preusmeren na stranicu za prijavu.")
    void odjava() {
        site.ensureLoggedIn(user);
        assertTrue(site.isLoggedIn(), "Korisnik nije ulogovan pre odjave");
        site.logout();

        assertTrue(site.currentUrl().contains("/login"), "Nije izvrsen prelazak na /login");
        assertFalse(site.isLoggedIn(), "Korisnik je i dalje ulogovan");
    }

    @Test
    @Order(16)
    @DisplayName("TC16 - Brisanje naloga")
    @Description("Prijavljuje korisnika i brise nalog; ocekuje poruku 'ACCOUNT DELETED!' i da prijava vise nije moguca.")
    void brisanjeNaloga() {
        site.ensureLoggedIn(user);
        site.deleteAccount();

        assertTrue(site.text(By.cssSelector("h2[data-qa='account-deleted']")).equalsIgnoreCase("Account Deleted!"),
                "Poruka 'ACCOUNT DELETED!' nije prikazana");
        site.continueAfterAccountCreated();

        site.login(user.email(), user.password());
        assertFalse(site.isLoggedIn(), "Prijava je moguca i nakon brisanja naloga");
    }
}
