# Testiranje softvera – automationexercise.com

Automatizovano testiranje sajta [https://automationexercise.com](https://automationexercise.com)
pomoću **Selenium 4** i **JUnit 5** (Maven, Chrome).

## Pokretanje

Potrebno: JDK 17+, Maven 3.9+ i instaliran Google Chrome
(Selenium Manager sam preuzima odgovarajući chromedriver).

```bash
mvn test                      # sa vidljivim browserom
mvn test -Dheadless=true      # bez prozora browsera
```

Posle izvršavanja u korenu projekta nastaje **`test-report.txt`** – izveštaj o testiranju
(podaci o kompaniji + naziv, opis i rezultat svakog testa + rezime). Izveštaj se piše
preko klase `Logger`.

## Struktura

```
pom.xml
src/test/java/rs/testiranje/
 ├─ AutomationExerciseTest.java      testovi TC01–TC16
 └─ util/
     ├─ Site.java                    akcije na sajtu (registracija, prijava, korpa, ...)
     ├─ TestUser.java                generisani podaci test naloga (jedinstven email)
     ├─ Logger.java                  upis izveštaja u test-report.txt
     ├─ ReportExtension.java         JUnit 5 TestWatcher -> Logger posle svakog testa
     └─ Description.java             anotacija sa opisom testa
```

## Testovi

| Test | Opis |
|------|------|
| TC01 | Registracija naloga (sajt ne traži email potvrdu) |
| TC02 | Prijava korisnika |
| TC03 | Podaci na nalogu (checkout adresa) jednaki podacima iz registracije |
| TC04 | Dodavanje 3 proizvoda iz različitih kategorija u korpu |
| TC05 | Provera ukupne cene proizvoda u korpi |
| TC06 | Performanse otvaranja 7 stranica + prosek |
| TC07 | Prikupljanje podataka o kompaniji i upis u izveštaj |
| TC08 | *(dodatni)* Neuspešna prijava – pogrešna lozinka |
| TC09 | *(dodatni)* Registracija sa već postojećim email-om |
| TC10 | *(dodatni)* Pretraga proizvoda |
| TC11 | *(dodatni)* Količina proizvoda u korpi (qty = 4) |
| TC12 | *(dodatni)* Uklanjanje proizvoda iz korpe |
| TC13 | *(dodatni)* Kontakt forma |
| TC14 | *(dodatni)* Pretplata na newsletter |
| TC15 | *(dodatni)* Odjava korisnika |
| TC16 | *(dodatni)* Brisanje naloga |

## Napomene

- Sajt nema posebnu stranicu profila; podaci naloga (ime, kompanija, adresa, grad, država,
  poštanski broj, telefon) vide se na *checkout* stranici, pa TC03 poredi podatke odatle.
- Testovi se izvršavaju redom jer dele isti nalog i browser. Nalog se na kraju briše (TC16).
- Sajt prikazuje Google reklame koje mogu da prekriju elemente; zato se klikovi rade preko
  JavaScript-a i reklame se uklanjaju iz DOM-a.
