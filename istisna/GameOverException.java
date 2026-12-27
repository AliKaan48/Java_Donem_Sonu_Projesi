package istisna;

/**
 * Herhangi bir metrik (bar) 0 veya altına düştüğünde fırlatılan özel istisna.
 * RuntimeException'dan türediği için "unchecked" bir istisnadır.
 */
public class GameOverException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    // Oyunu bitiren barın adı (Akademik, Ekonomik, Sosyal, Sağlık)
    private final String bitenBar;

    /** Mesaj ve biten bar adı ile istisna oluşturur. */
    public GameOverException(String mesaj, String bitenBar) {
        super(mesaj);
        this.bitenBar = bitenBar;
    }

    /** Sadece mesaj ile istisna oluşturur (constructor overloading). */
    public GameOverException(String mesaj) {
        this(mesaj, "Bilinmiyor");
    }

    /** Oyunu bitiren barın adını döndürür. */
    public String getBitenBar() {
        return bitenBar;
    }
}
