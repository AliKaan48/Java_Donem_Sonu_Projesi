package model;

/**
 * NORMAL mod: Tüm barlar 50 başlar; etkiler standart uygulanır.
 */
public class NormalMod extends ZorlukSeviyesi {

    /** Normal mod nesnesi oluşturur. */
    public NormalMod() {
        super("NORMAL", "Tüm barlar 50 başlar, etkiler standarttır");
    }

    @Override
    public int baslangicDegeriGetir(int barNo) {
        return 50;
    }

    @Override
    public double negatifCarpanGetir() {
        return 1.0;
    }

    @Override
    public double puanCarpaniGetir() {
        return 1.5;
    }
}
