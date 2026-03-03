import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Testklasse {
    private static final String PIN = "1234";

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            Filliale filliale = new Filliale("McCafé Innenstadt");
            Mitarbeiter mitarbeiter = new Mitarbeiter("Max");
            Spezialitaet spezialitaet = new Spezialitaet("Hausröstung");

            Map<String, Prodikt> preise = ladePreisliste("preisliste.csv");
            Bestellung bestellung = new Bestellung();

            int startStempel = frageStartStempel(sc);
            Bonuskarte bonuskarte = new Bonuskarte(startStempel);

            boolean läuft = true;
            while (läuft) {
                menue();
                String wahl = sc.nextLine().trim();

                if ("1".equals(wahl)) {
                    artikelHinzufuegen(sc, preise, bestellung);
                } else if ("2".equals(wahl)) {
                    storno(sc, bestellung);
                } else if ("3".equals(wahl)) {
                    zeigeBestellung(bestellung);
                } else if ("4".equals(wahl)) {
                    if (bestellung.positionen.isEmpty()) {
                        System.out.println("Bestellung ist leer.");
                        continue;
                    }
                    int gratis = bonuskarte.anwenden(bestellung);
                    Endbetrag ende = Endbetrag.ausBestellung(bestellung);
                    String bon = baueBon(bestellung, filliale, mitarbeiter, spezialitaet, startStempel, bonuskarte.stempel, gratis, ende);
                    System.out.println("\n" + bon);
                    Path pfad = speichereBon(bon);
                    System.out.println("Bon gespeichert unter: " + pfad.toAbsolutePath());
                    läuft = false;
                } else if ("0".equals(wahl)) {
                    läuft = false;
                } else {
                    System.out.println("Ungültig.");
                }
            }
        } catch (Exception e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }

    private static Map<String, Prodikt> ladePreisliste(String datei) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(datei));
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV leer");
        }
        if (!lines.get(0).trim().equals("ID;Name;Kategorie;PreisKlein;PreisMittel;PreisGross")) {
            throw new IllegalArgumentException("Falscher Header");
        }

        Map<String, Prodikt> map = new HashMap<>();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split(";");
            if (p.length != 6) {
                continue;
            }
            Prodikt pr = new Prodikt();
            pr.id = p[0].trim();
            pr.name = p[1].trim();
            pr.kategorie = p[2].trim();
            pr.preisKlein = new BigDecimal(p[3].trim().replace(',', '.'));
            pr.preisMittel = new BigDecimal(p[4].trim().replace(',', '.'));
            pr.preisGross = new BigDecimal(p[5].trim().replace(',', '.'));
            map.put(pr.id, pr);
        }
        return map;
    }

    private static int frageStartStempel(Scanner sc) {
        while (true) {
            System.out.print("Startstempel (0-14): ");
            try {
                int v = Integer.parseInt(sc.nextLine().trim());
                if (v >= 0 && v <= 14) {
                    return v;
                }
            } catch (NumberFormatException ignored) {}
            System.out.println("Bitte 0 bis 14 eingeben.");
        }
    }

    private static void menue() {
        System.out.println("\n1) Artikel hinzufügen");
        System.out.println("2) Storno");
        System.out.println("3) Bestellung anzeigen");
        System.out.println("4) Bezahlen");
        System.out.println("0) Ende");
        System.out.print("Auswahl: ");
    }

    private static void artikelHinzufuegen(Scanner sc, Map<String, Prodikt> preise, Bestellung b) {
        System.out.print("Produkt-ID: ");
        String id = sc.nextLine().trim();
        Prodikt p = preise.get(id);
        if (p == null) {
            System.out.println("Nicht gefunden.");
            return;
        }

        System.out.print("Groesse (klein/mittel/gross): ");
        String g = sc.nextLine().trim().toLowerCase();
        if (!g.equals("klein") && !g.equals("mittel") && !g.equals("gross")) {
            System.out.println("Ungültige Größe.");
            return;
        }

        System.out.print("InHouse (j/n): ");
        boolean inHouse = sc.nextLine().trim().equalsIgnoreCase("j");

        b.hinzufuegen(p, g, inHouse);
        System.out.println("Hinzugefügt: " + p.name);
    }

    private static void storno(Scanner sc, Bestellung b) {
        if (b.positionen.isEmpty()) {
            System.out.println("Keine Positionen.");
            return;
        }
        System.out.print("PIN: ");
        if (!PIN.equals(sc.nextLine().trim())) {
            System.out.println("Falsche PIN.");
            return;
        }
        zeigeBestellung(b);
        System.out.print("Position für Storno: ");
        try {
            int pos = Integer.parseInt(sc.nextLine().trim()) - 1;
            if (b.stornieren(pos)) {
                System.out.println("Storniert.");
            } else {
                System.out.println("Ungültige Position.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Ungültig.");
        }
    }

    private static void zeigeBestellung(Bestellung b) {
        if (b.positionen.isEmpty()) {
            System.out.println("Bestellung ist leer.");
            return;
        }
        System.out.println("\nBestellung:");
        for (int i = 0; i < b.positionen.size(); i++) {
            Bestellung.Position p = b.positionen.get(i);
            System.out.printf("%02d) %s | %s | %s | %.2f EUR%n", i + 1, p.prodikt.name, p.groesse, p.inHouse ? "InHouse" : "ToGo", p.brutto());
        }
    }

    private static String baueBon(Bestellung b, Filliale f, Mitarbeiter m, Spezialitaet s,
                                  int start, int ende, int gratis, Endbetrag betrag) {
        StringBuilder sb = new StringBuilder();
        sb.append("======= McCafé Bon =======\n");
        sb.append("Zeit: ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"))).append("\n");
        sb.append("Filliale: ").append(f.name).append("\n");
        sb.append("Mitarbeiter: ").append(m.name).append("\n");
        sb.append("Spezialität: ").append(s.text).append("\n\n");

        for (int i = 0; i < b.positionen.size(); i++) {
            Bestellung.Position p = b.positionen.get(i);
            sb.append(String.format("%02d. %-20s %-6s %-8s %6.2f EUR%s\n",
                    i + 1,
                    p.prodikt.name,
                    p.groesse,
                    p.inHouse ? "InHouse" : "ToGo",
                    p.brutto(),
                    p.gratis ? " [GRATIS]" : ""));
        }

        sb.append("\nBonuskarte Start: ").append(start)
          .append(", Gratis: ").append(gratis)
          .append(", Ende: ").append(ende).append("\n");
        sb.append(String.format("Netto: %.2f EUR\n", betrag.netto));
        sb.append(String.format("MwSt: %.2f EUR\n", betrag.mwst));
        sb.append(String.format("Endbetrag: %.2f EUR\n", betrag.brutto));
        sb.append("==========================\n");
        return sb.toString();
    }

    private static Path speichereBon(String text) throws IOException {
        Path dir = Path.of("bons");
        Files.createDirectories(dir);
        String name = "bon_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        Path p = dir.resolve(name);
        Files.writeString(p, text);
        return p;
    }
}
