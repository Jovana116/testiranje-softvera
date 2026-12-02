package rs.testiranje.util;

/** Podaci test korisnika. Email je jedinstven pri svakom pokretanju. */
public record TestUser(
        String title,
        String name,
        String email,
        String password,
        String day,
        String month,
        String year,
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String state,
        String city,
        String zipcode,
        String mobile) {

    public static TestUser random() {
        String suffix = String.valueOf(System.currentTimeMillis() % 10_000_000L);
        return new TestUser(
                "Mrs",
                "JovanaQA" + suffix,
                "jovana.qa." + suffix + "@example.com",
                "Test@12345",
                "15",
                "May",
                "1999",
                "Jovana",
                "Petrovic",
                "Test Firma doo",
                "Bulevar Oslobodjenja 10",
                "Stan 5",
                "Canada",
                "Ontario",
                "Toronto",
                "M5V2T6",
                "0641234567");
    }
}
