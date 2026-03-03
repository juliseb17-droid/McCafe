import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Bestellung {
    public static class Position {
        public Prodikt prodikt;
        public String groesse;
        public boolean inHouse;
        public boolean gratis;

        public BigDecimal brutto() {
            if (gratis) {
                return BigDecimal.ZERO;
            }
            return prodikt.preisFuerGroesse(groesse);
        }

        public BigDecimal netto() {
            if (brutto().compareTo(BigDecimal.ZERO) == 0) {
                return BigDecimal.ZERO;
            }
            BigDecimal faktor = inHouse ? new BigDecimal("1.19") : new BigDecimal("1.07");
            return brutto().divide(faktor, 2, java.math.RoundingMode.HALF_UP);
        }

        public BigDecimal mwst() {
            return brutto().subtract(netto());
        }
    }

    public List<Position> positionen = new ArrayList<>();

    public void hinzufuegen(Prodikt p, String groesse, boolean inHouse) {
        Position pos = new Position();
        pos.prodikt = p;
        pos.groesse = groesse;
        pos.inHouse = inHouse;
        pos.gratis = false;
        positionen.add(pos);
    }

    public boolean stornieren(int index) {
        if (index < 0 || index >= positionen.size()) {
            return false;
        }
        positionen.remove(index);
        return true;
    }

    public List<Position> grosseGetraenkeSortiert() {
        List<Position> liste = new ArrayList<>();
        for (Position p : positionen) {
            if (p.prodikt.istGrossesGetraenk(p.groesse)) {
                liste.add(p);
            }
        }
        liste.sort(Comparator.comparing(Position::brutto));
        return liste;
    }
}
