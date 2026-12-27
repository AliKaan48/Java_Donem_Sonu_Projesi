package model;

/**
 * ZOR mod: Tüm barlar 40 başlar; negatif etkiler %20 artar.
 */
public class ZorMod extends ZorlukSeviyesi {

    /** Zor mod nesnesi oluşturur. */
    public ZorMod() {
        super("ZOR", "Tüm barlar 40 başlar, olumsuz etkiler %20 artar");
    }

    @Override
    public int baslangicDegeriGetir(int barNo) {
        return 40;
    }

    @Override
    public double negatifCarpanGetir() {
        return 1.2;
    }

    @Override
    public double puanCarpaniGetir() {
        return 2.0;
    }
}
