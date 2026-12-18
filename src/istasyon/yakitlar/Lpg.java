package istasyon.yakitlar;

public class Lpg extends Yakit {

    // lpg oluşturur
    public Lpg(double fiyat, double stok) {
        super('L', fiyat, stok);
    }

    // kapasite bilgisiyle lpg oluşturur
    public Lpg(double fiyat, double stok, double kapasite) {
        super('L', fiyat, stok, kapasite);
    }

    // yakıt adını verir
    @Override
    public String urunAdi() {
        return "LPG";
    }

    // kayıt türünü verir
    @Override
    public String kayitTuru() {
        return "LPG";
    }

    // lpg bilgisini gösterir
    @Override
    public String toString() {
        return super.toString() + " [otogaz]";
    }
}