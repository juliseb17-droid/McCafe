import java.util.List;

public class Bonuskarte {
    public int stempel;

    public Bonuskarte(int start) {
        this.stempel = start;
    }

    public int anwenden(Bestellung bestellung) {
        List<Bestellung.Position> getraenke = bestellung.grosseGetraenkeSortiert();
        int gratis = 0;
        int gratisIndex = 0;

        for (int i = 0; i < getraenke.size(); i++) {
            if (stempel == 14) {
                stempel = 0;
            }
            stempel++;

            if ((stempel == 5 || stempel == 10 || stempel == 14) && gratisIndex < getraenke.size()) {
                getraenke.get(gratisIndex).gratis = true;
                gratisIndex++;
                gratis++;
            }
        }

        if (stempel == 14) {
            stempel = 0;
        }

        return gratis;
    }
}
