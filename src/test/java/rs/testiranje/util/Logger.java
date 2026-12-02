package rs.testiranje.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Logger koji upisuje izvestaj o testiranju u fajl test-report.txt
 * (i istovremeno ga ispisuje na konzolu).
 */
public final class Logger {

    public enum Status {
        PROSAO("PROŠAO"), PAO("PAO"), PRESKOCEN("PRESKOČEN");

        private final String label;

        Status(String label) {
            this.label = label;
        }
    }

    private static final Path FILE = Paths.get("test-report.txt");
    private static final String DOUBLE_LINE = "=".repeat(78);
    private static final String LINE = "-".repeat(78);
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    /** Dodatne linije koje se ispisuju ispod rezultata trenutnog testa. */
    private static final List<String> pending = new ArrayList<>();
    private static int total, passed, failed, skipped;

    private Logger() {
    }

    /** Pravi novi (prazan) izvestaj sa zaglavljem. */
    public static synchronized void init(String siteUrl) {
        total = passed = failed = skipped = 0;
        pending.clear();
        write(false,
                DOUBLE_LINE,
                "IZVEŠTAJ O TESTIRANJU (Selenium + JUnit 5)",
                "Sajt   : " + siteUrl,
                "Početak: " + LocalDateTime.now().format(TS),
                DOUBLE_LINE,
                "");
    }

    /** Dodaje detalj koji ce biti ispisan ispod rezultata sledeceg zavrsenog testa. */
    public static synchronized void detail(String message) {
        pending.add(message);
    }

    /** Upisuje sekciju sa podacima o kompaniji. */
    public static synchronized void logCompanyInfo(Map<String, String> info) {
        List<String> out = new ArrayList<>();
        out.add(DOUBLE_LINE);
        out.add("PODACI O KOMPANIJI (prikupljeni sa web sajta)");
        out.add(DOUBLE_LINE);
        info.forEach((k, v) -> out.add(String.format("%-28s: %s", k, v)));
        out.add(DOUBLE_LINE);
        out.add("");
        write(true, out.toArray(new String[0]));
    }

    /** Upisuje rezultat jednog testa: naziv, opis i da li je prosao. */
    public static synchronized void logTest(String name, String description, Status status, String reason) {
        total++;
        switch (status) {
            case PROSAO -> passed++;
            case PAO -> failed++;
            default -> skipped++;
        }

        List<String> out = new ArrayList<>();
        out.add("Test     : " + name);
        out.add("Opis     : " + description);
        out.add("Rezultat : " + status.label);
        if (reason != null && !reason.isBlank()) {
            out.add("Razlog   : " + reason);
        }
        if (!pending.isEmpty()) {
            out.add("Detalji  :");
            for (String p : pending) {
                out.add("   " + p);
            }
            pending.clear();
        }
        out.add(LINE);
        write(true, out.toArray(new String[0]));
    }

    /** Upisuje zbirni rezultat na kraju izvestaja. */
    public static synchronized void summary() {
        write(true,
                "",
                DOUBLE_LINE,
                "REZIME",
                "Ukupno testova : " + total,
                "Prošlo         : " + passed,
                "Palo           : " + failed,
                "Preskočeno     : " + skipped,
                "Kraj           : " + LocalDateTime.now().format(TS),
                DOUBLE_LINE);
    }

    private static void write(boolean append, String... lines) {
        String text = String.join(System.lineSeparator(), lines) + System.lineSeparator();
        System.out.print(text);
        try {
            if (append) {
                Files.writeString(FILE, text, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } else {
                Files.writeString(FILE, text, StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE);
            }
        } catch (IOException e) {
            System.err.println("Ne mogu da upišem u " + FILE + ": " + e.getMessage());
        }
    }
}
