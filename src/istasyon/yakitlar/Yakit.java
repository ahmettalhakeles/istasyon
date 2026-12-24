package istasyon.yakitlar;

import istasyon.hatalar.GecersizKayit;

// Yakıt türlerinin ortak bilgilerini tutar
public abstract class Yakit implements StokTakip, Comparable<Yakit> {
    private final char yakitKodu;
    private double litreFiyati;
    private double stokLitresi;
    private double depoKapasitesi;

    // varsayılan kapasiteyle yakıt oluşturur
    protected Yakit(char yakitKodu, double fiyat, double stok) {
        this(yakitKodu, fiyat, stok, Math.max(stok, 5000));
    }

    // kapasite bilgisiyle yakıt oluşturur
    protected Yakit(char yakitKodu, double fiyat, double stok, double kapasite) {
        if (yakitKodu < 'A' || yakitKodu > 'Z') {
            throw new GecersizKayit("Yakıt kodu büyük harf olmalıdır.");
        }

        this.yakitKodu = yakitKodu;
        setLitreFiyati(fiyat);
        setStokLitresi(stok);
        setDepoKapasitesi(kapasite);
    }

    // yakıt adını verir
    public abstract String urunAdi();

    // kayıt türünü verir
    public abstract String kayitTuru();

    // yakıt kodunu verir
    public char getYakitKodu() {
        return yakitKodu;
    }

    // depo kapasitesini verir
    public double getDepoKapasitesi() {
        return depoKapasitesi;
    }

    // depo kapasitesini ayarlar
    public final void setDepoKapasitesi(double kapasite) {
        setDepoKapasitesi(Double.valueOf(kapasite));
    }

    // Boş kapasite değeri kabul etmez
    public final void setDepoKapasitesi(Double kapasite) {
        if (kapasite == null) throw new GecersizKayit("Değer boş olamaz");
        if (!Double.isFinite(kapasite) || kapasite <= 0 || kapasite < stokLitresi) {
            throw new GecersizKayit("Depo kapasitesi pozitif olmalı ve stoktan az olamaz.");
        }
        depoKapasitesi = kapasite;
    }

    // litre fiyatını verir
    public double getLitreFiyati() {
        return litreFiyati;
    }

    // litre fiyatını ayarlar
    public final void setLitreFiyati(double fiyat) {
        setLitreFiyati(Double.valueOf(fiyat));
    }

    // Boş fiyat değerini reddeder
    public final void setLitreFiyati(Double fiyat) {
        if (fiyat == null) throw new GecersizKayit("Değer boş olamaz");
        if (!Double.isFinite(fiyat) || fiyat <= 0 || fiyat > 10000) {
            throw new GecersizKayit("Fiyat 0 ile 10000 TL arasında olmalı.");
        }
        litreFiyati = fiyat;
    }

    // stok miktarını verir
    @Override
    public double getStokLitresi() {
        return stokLitresi;
    }

    // stok miktarını ayarlar
    public final void setStokLitresi(double stok) {
        setStokLitresi(Double.valueOf(stok));
    }

    // Stok değerini kapasiteye göre kontrol eder
    public final void setStokLitresi(Double stok) {
        if (stok == null) throw new GecersizKayit("Değer boş olamaz");
        if (!Double.isFinite(stok) || stok < 0) {
            throw new GecersizKayit("Stok negatif veya geçersiz olamaz.");
        }
        if (stok > depoKapasitesi && depoKapasitesi > 0) {
            throw new GecersizKayit("Stok depo kapasitesini aşamaz.");
        }
        stokLitresi = stok;
    }

    // stoktan yakıt düşer
    @Override
    public void stokDus(double litre) {
        if (!Double.isFinite(litre) || litre <= 0 || litre > stokLitresi) {
            throw new GecersizKayit("Stoktan düşülecek miktar geçersiz.");
        }
        stokLitresi -= litre;
    }

    // stoğa yakıt ekler
    @Override
    public void stokEkle(double litre) {
        if (!Double.isFinite(litre) || litre <= 0) {
            throw new GecersizKayit("Eklenecek miktar pozitif olmalı.");
        }
        if (stokLitresi + litre > depoKapasitesi) {
            throw new GecersizKayit("Depo kapasitesi aşılıyor.");
        }
        stokLitresi += litre;
    }

    // yakıt bilgilerini gösterir
    @Override
    public String toString() {
        return urunAdi() + " (" + yakitKodu + ") - " + litreFiyati
                + " TL/L, stok " + stokLitresi + " L";
    }

    // yakıtları fiyatına göre sıralar
    @Override
    public int compareTo(Yakit diger) {
        int fiyatKarsilastirma = Double.compare(litreFiyati, diger.litreFiyati);
        if (fiyatKarsilastirma != 0) {
            return fiyatKarsilastirma;
        }
        return Character.compare(yakitKodu, diger.yakitKodu);
    }
}
