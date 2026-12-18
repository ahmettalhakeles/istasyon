package istasyon.hatalar;

public class GecersizKayit extends RuntimeException {
    private static final long serialVersionUID = 1L;

    // kayıt hatası oluşturur
    public GecersizKayit(String mesaj) {
        super(mesaj);
    }
}
