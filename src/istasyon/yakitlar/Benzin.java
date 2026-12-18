package istasyon.yakitlar;

public class Benzin extends SiviYakit {

    // benzin oluşturur
    public Benzin(double fiyat, double stok) {
        super('B', fiyat, stok);
    }

    // kapasite bilgisiyle benzin oluşturur
    public Benzin(double fiyat, double stok, double kapasite) {
        super('B', fiyat, stok, kapasite);
    }

    // yakıt adını verir
    @Override
    public String urunAdi() {
        return "Benzin";
    }

    // kayıt türünü verir
    @Override
    public String kayitTuru() {
        return "BENZIN";
    }

    // benzin bilgisini gösterir
    @Override
    public String toString() {
        return super.toString() + " [kurşunsuz]";
    }
}