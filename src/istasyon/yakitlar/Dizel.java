package istasyon.yakitlar;

public class Dizel extends SiviYakit {

    // dizel oluşturur
    public Dizel(double fiyat, double stok) {
        super('D', fiyat, stok);
    }

    // kapasite bilgisiyle dizel oluşturur
    public Dizel(double fiyat, double stok, double kapasite) {
        super('D', fiyat, stok, kapasite);
    }

    // yakıt adını verir
    @Override
    public String urunAdi() {
        return "Dizel";
    }

    // kayıt türünü verir
    @Override
    public String kayitTuru() {
        return "DIZEL";
    }

    // dizel bilgisini gösterir
    @Override
    public String toString() {
        return super.toString() + " [motorin]";
    }
}