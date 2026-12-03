# FinanceTracker

Desktop aplikacija za praćenje ličnih finansija (Java Swing + MongoDB), projekat iz predmeta Programiranje u Javi.

## Setup
1. Instalirati JDK 17 ili noviji, IntelliJ IDEA i MongoDB Community Server.
2. Pokrenuti MongoDB na `mongodb://localhost:27017`.
3. U IntelliJ-u (Settings > Editor > GUI Designer: "Binary class files"; Settings > Maven > Runner: ne delegirati build na Maven). **File > Open** i odabrati folder projekta (`pom.xml`). Maven sam preuzima `mongodb-driver-sync 4.11.0`.
4. U Settings provjeriti: GUI Designer generiše "Binary class files", a Maven build nije delegiran na Maven (forma se prevodi IntelliJ builderom).
5. Pokrenuti klasu `financeapp.Main`.

Baza `financeTrackerDB` i kolekcija `transactions` kreiraju se automatski pri prvom unosu.

## Funkcije i korištenje
- **Dodaj**: odabrati vrstu i kategoriju, upisati iznos i opis.
- **Ažuriraj**: kliknuti red u tabeli, izmijeniti polja, kliknuti Ažuriraj. Zapis se mijenja po MongoDB ID-u.
- **Briši**: odabrati red, kliknuti Briši i potvrditi.
- **Export**: odabrati lokaciju; snima se TXT s ukupnim prihodom, rashodom, stanjem i rashodima po kategorijama.
- Kategorije: Plata, Hrana, Racuni, Zabava, Prijevoz, Ostalo.

## Struktura
| Klasa | Uloga |
|---|---|
| Main | pokretanje prozora |
| FinanceTrackerForm (.java + .form) | interfejs (IntelliJ GUI Designer) i događaji |
| Transaction | model i pretvaranje u/iz dokumenta |
| TransactionManager | dodavanje, čitanje, izmjena, brisanje, zbirovi |
| MongoDBConnection | jedna zajednička veza s bazom |
| ReportExporter | izrada TXT izvještaja |
