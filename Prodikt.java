import java.math.BigDecimal;

public class Prodikt {
    public String id;
    public String name;
    public String kategorie;
    public BigDecimal preisKlein;
    public BigDecimal preisMittel;
    public BigDecimal preisGross;

    public BigDecimal preisFuerGroesse(String groesse) {
        if ("klein".equals(groesse)) {
            return preisKlein;
        }
        if ("mittel".equals(groesse)) {
            return preisMittel;
        }
        return preisGross;
    }

    public boolean istGrossesGetraenk(String groesse) {
        return "gross".equals(groesse) && "Getraenk".equalsIgnoreCase(kategorie);
    }
}
