package istasyon.hatalar;

public class StokYetersiz extends Exception {
    private static final long serialVersionUID = 1L;

    // stok hatası oluşturur
    public StokYetersiz(String mesaj) {
        super(mesaj);
    }
}
