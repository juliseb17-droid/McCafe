import java.math.BigDecimal;

public class Endbetrag {
    public BigDecimal netto = BigDecimal.ZERO;
    public BigDecimal mwst = BigDecimal.ZERO;
    public BigDecimal brutto = BigDecimal.ZERO;

    public static Endbetrag ausBestellung(Bestellung b) {
        Endbetrag e = new Endbetrag();
        for (Bestellung.Position p : b.positionen) {
            e.netto = e.netto.add(p.netto());
            e.mwst = e.mwst.add(p.mwst());
            e.brutto = e.brutto.add(p.brutto());
        }
        return e;
    }
}
