package model;

/**
 * KOLAY mod: Ekonomik bar 80, diğerleri 50 başlar; negatif etkiler %20 azalır.
 */
public class KolayMod extends ZorlukSeviyesi {

    /** Kolay mod nesnesi oluşturur. */
    public KolayMod() {
        super("KOLAY", "Ekonomik bar 80 başlar, olumsuz etkiler %20 azalır");
    }

    @Override
    public int baslangicDegeriGetir(int barNo) {
        // barNo 1 ise Ekonomik bardır
        return (barNo == 1) ? 80 : 50;
    }

    @Override
    public double negatifCarpanGetir() {
        return 0.8;
    }

    @Override
    public double puanCarpaniGetir() {
        return 1.0;
    }
}
