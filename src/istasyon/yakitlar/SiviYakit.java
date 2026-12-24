package istasyon.yakitlar;

// Sıvı yakıtlar için ortak işlemleri tutar
public abstract class SiviYakit extends Yakit implements Comparable<Yakit> {
    // varsayılan kapasiteyle sıvı yakıt oluşturur
    protected SiviYakit(char kod, double fiyat, double stok) { super(kod, fiyat, stok); }

    // kapasite bilgisiyle sıvı yakıt oluşturur
    protected SiviYakit(char kod, double fiyat, double stok, double kapasite) { super(kod, fiyat, stok, kapasite); }

    // Sıvı yakıtın adını alt sınıf belirler
    @Override
    public abstract String urunAdi();

    // Dosyada kullanılacak türü alt sınıf belirler
    @Override
    public abstract String kayitTuru();

    // Depoda kalan boş alanı litre olarak verir
    public double bosKapasite() {
        return getDepoKapasitesi() - getStokLitresi();
    }

    // sıvı yakıt bilgisini gösterir
    @Override public String toString() { return super.toString() + " [sıvı yakıt]"; }
}
