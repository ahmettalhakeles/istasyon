package istasyon.yakitlar;

public interface StokTakip {

    // mevcut stok miktarını verir
    double getStokLitresi();

    // stoktan miktar düşer
    void stokDus(double litre);

    // stoğa miktar ekler
    void stokEkle(double litre);
}