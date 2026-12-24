package istasyon.dosyaokuyaz;

import istasyon.hatalar.StokYetersiz;
import istasyon.hatalar.YetersizBakiye;
import istasyon.yakitlar.Benzin;
import istasyon.satisislemleri.Depo;
import istasyon.satisislemleri.BakiyeYukleme;
import istasyon.satisislemleri.Islem;
import istasyon.yakitlar.Dizel;
import istasyon.yakitlar.Lpg;
import istasyon.satisislemleri.Satis;
import istasyon.uyeislemleri.UyeHesabi;
import istasyon.yakitlar.Yakit;
import istasyon.uyeislemleri.YakitKarti;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

// İstasyon verilerini ve satış işlemlerini yönetir
public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakıt İstasyonu";
    private static final String VERI_DOSYASI = "data" + File.separator + "istasyon.txt";
    private static final String ORNEK_DOSYA = "src" + File.separator
            + "istasyon0" + File.separator + "dosya" + File.separator
            + "istasyon-ornek.txt";
    private static final Map<Character, String> YAKIT_KODLARI;

    // Yakıt kodlarını uygulama başında hazırlar
    static {
        Map<Character, String> kodlar = new LinkedHashMap<>();
        kodlar.put('B', "BENZIN");
        kodlar.put('D', "DIZEL");
        kodlar.put('L', "LPG");
        YAKIT_KODLARI = Collections.unmodifiableMap(kodlar);
    }

    private static IstasyonMerkezi instance;

    private final Map<String, Yakit> yakitlar = new LinkedHashMap<>();
    private final Map<String, UyeHesabi> uyeler = new HashMap<>();
    private final Set<YakitKarti> kartlar = new HashSet<>();
    private final Depo<Islem> islemDeposu = new Depo<>();

    // Tek istasyon nesnesini oluşturup mevcut kayıtları yükler
    private IstasyonMerkezi() {
        dosyayiYukle();
    }

    // Uygulamadaki tek istasyon yöneticisini verir
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) {
            instance = new IstasyonMerkezi();
        }
        return instance;
    }

    // Veri dosyasını açar bulunmadığında örnek kayıtları başlangıç olarak kopyalar
    private void dosyayiYukle() {
        File veriDosyasi = new File(VERI_DOSYASI);
        if (!veriDosyasi.exists()) {
            ornekDosyadanKopyala(veriDosyasi);
        }

        try (Scanner okuyucu = new Scanner(veriDosyasi)) {
            int satirNo = 0;
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }

                try {
                    kaydiOku(satir.split("\\|", -1));
                } catch (RuntimeException hata) {
                    throw new IllegalStateException(
                            "istasyon.txt dosyasının " + satirNo + ". satırı hatalı: "
                                    + hata.getMessage(), hata);
                }
            }
        } catch (FileNotFoundException hata) {
            throw new IllegalStateException("Veri dosyası okunamadı.", hata);
        }

        if (yakitlar.isEmpty()) {
            throw new IllegalStateException("Dosyada yakıt kaydı yok.");
        }
    }

    // İlk çalıştırmada örnek veri dosyasını çalışma verisi olarak kopyalar
    private void ornekDosyadanKopyala(File veriDosyasi) {
        File klasor = veriDosyasi.getParentFile();
        if (klasor != null && !klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Veri klasörü oluşturulamadı.");
        }

        try (Scanner okuyucu = new Scanner(new File(ORNEK_DOSYA));
             BufferedWriter yazici = new BufferedWriter(new FileWriter(veriDosyasi))) {
            while (okuyucu.hasNextLine()) {
                yazici.write(okuyucu.nextLine());
                yazici.newLine();
            }
        } catch (IOException hata) {
            throw new IllegalStateException("Örnek veri dosyası kopyalanamadı: "
                    + hata.getMessage(), hata);
        }
    }

    // Tür etiketine göre bir veri satırını ilgili modele dönüştürür
    private void kaydiOku(String[] alanlar) {
        for (int i = 0; i < alanlar.length; i++) {
            if (alanlar[i] == null) {
                throw new IllegalArgumentException("Kayıt alanı null olamaz.");
            }
        }
        switch (alanlar[0]) {
            case "YAKIT" -> yakitKaydiniOku(alanlar);
            case "UYE" -> uyeKaydiniOku(alanlar);
            case "SATIS" -> satisKaydiniOku(alanlar);
            case "BAKIYE" -> bakiyeKaydiniOku(alanlar);
            default -> throw new IllegalArgumentException(
                    "Bilinmeyen kayıt türü: " + alanlar[0]);
        }
    }

    // Bir yakıt satırını doğrular ve yakıt haritasına ekler
    private void yakitKaydiniOku(String[] alanlar) {
        if (alanlar.length != 5) {
            throw new IllegalArgumentException("YAKIT kaydında 5 alan olmalı.");
        }

        String tur = alanlar[1];
        double fiyat = Double.parseDouble(alanlar[2]);
        double stok = Double.parseDouble(alanlar[3]);
        double kapasite = Double.parseDouble(alanlar[4]);
        yakitlar.put(tur, yakitOlustur(tur, fiyat, stok, kapasite));
    }

    // Üye satırından hesap ve kart oluşturur
    private void uyeKaydiniOku(String[] alanlar) {
        if (alanlar.length != 7) {
            throw new IllegalArgumentException("UYE kaydında 7 alan olmalı.");
        }

        String uyeNo = alanlar[1];
        String adSoyad = alanlar[2] + " " + alanlar[3];
        String telefon = alanlar[4];
        double bakiye = Double.parseDouble(alanlar[5]);
        String parola = alanlar[6];

        kartlar.add(new YakitKarti(uyeNo, bakiye));
        uyeler.put(uyeNo, new UyeHesabi(uyeNo, adSoyad, telefon, parola));
    }

    // Satış satırını işlem geçmişine ekler
    private void satisKaydiniOku(String[] alanlar) {
        if (alanlar.length != 8) {
            throw new IllegalArgumentException("SATIS kaydında 8 alan olmalı.");
        }

        String islemNo = alanlar[1];
        Date tarih = new Date(Long.parseLong(alanlar[2]));
        String plaka = alanlar[3];
        String yakitTuru = alanlar[4];
        double litre = Double.parseDouble(alanlar[5]);
        double litreFiyati = Double.parseDouble(alanlar[6]);
        String kartNo = alanlar[7];

        islemDeposu.ekle(new Satis(islemNo, tarih, plaka, yakitTuru,
                litre, litreFiyati, kartNo));
    }

    // Bakiye geçmişini yükler kart bakiyesini ikinci kez değiştirmez
    private void bakiyeKaydiniOku(String[] alanlar) {
        if (alanlar.length != 5) {
            throw new IllegalArgumentException("BAKIYE kaydında 5 alan olmalı.");
        }
        String islemNo = alanlar[1];
        Date tarih = new Date(Long.parseLong(alanlar[2]));
        double tutar = Double.parseDouble(alanlar[3]);
        String kartNo = alanlar[4];
        islemDeposu.ekle(new BakiyeYukleme(islemNo, tarih, tutar, kartNo));
    }

    // Kayıt türüne uygun somut yakıt nesnesini oluşturur
    private Yakit yakitOlustur(String tur, double fiyat, double stok, double kapasite) {
        return switch (tur) {
            case "BENZIN" -> new Benzin(fiyat, stok, kapasite);
            case "DIZEL" -> new Dizel(fiyat, stok, kapasite);
            case "LPG" -> new Lpg(fiyat, stok, kapasite);
            default -> throw new IllegalArgumentException("Bilinmeyen yakıt: " + tur);
        };
    }

    // Yakıt üye ve bütün işlem kayıtlarını veri dosyasına yazar
    private void kaydet() {
        File dosya = new File(VERI_DOSYASI);
        File klasor = dosya.getParentFile();
        if (!klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Veri klasörü oluşturulamadı");
        }
        File geciciDosya = null;
        try {
            geciciDosya = File.createTempFile("istasyon-", ".tmp", klasor);
            try (BufferedWriter yazici = new BufferedWriter(new FileWriter(geciciDosya))) {
                for (Yakit yakit : yakitlar.values()) {
                    yazici.write("YAKIT|" + yakit.kayitTuru() + "|" + yakit.getLitreFiyati()
                            + "|" + yakit.getStokLitresi() + "|" + yakit.getDepoKapasitesi());
                    yazici.newLine();
                }

                for (UyeHesabi uye : uyeler.values()) {
                    YakitKarti kart = kartBul(uye.getKullaniciNo());
                    String[] adSoyad = uye.getAdSoyad().split(" ", 2);
                    yazici.write("UYE|" + uye.getKullaniciNo() + "|" + alan(adSoyad[0])
                            + "|" + alan(adSoyad.length > 1 ? adSoyad[1] : "")
                            + "|" + alan(uye.getTelefon()) + "|" + kart.getBakiye()
                            + "|" + alan(uye.parolaGetir()));
                    yazici.newLine();
                }

                for (Islem islem : islemDeposu.listele()) {
                    if (islem instanceof Satis satis) {
                        yazici.write("SATIS|" + satis.getIslemNo() + "|" + satis.getTarih().getTime()
                                + "|" + alan(satis.getPlaka()) + "|" + satis.getYakitTuru()
                                + "|" + satis.getLitre() + "|" + satis.getLitreFiyati()
                                + "|" + satis.getKartNo());
                    } else if (islem instanceof BakiyeYukleme yukleme) {
                        yazici.write("BAKIYE|" + yukleme.getIslemNo() + "|"
                                + yukleme.getTarih().getTime() + "|" + yukleme.getTutar()
                                + "|" + alan(yukleme.getKartNo()));
                    }
                    yazici.newLine();
                }
            }
            try {
                java.nio.file.Files.move(geciciDosya.toPath(), dosya.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException hata) {
                java.nio.file.Files.move(geciciDosya.toPath(), dosya.toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException hata) {
            throw new IllegalStateException("Veriler kaydedilemedi", hata);
        } finally {
            if (geciciDosya != null && geciciDosya.exists()) geciciDosya.delete();
        }
    }

    // Ayraç veya satır sonu içeren değerlerin dosya satırını bozmasını önler
    private String alan(String deger) {
        if (deger.contains("|") || deger.contains("\n") || deger.contains("\r")) {
            throw new IllegalArgumentException("Alanlarda | işareti veya satır sonu kullanılamaz.");
        }
        return deger;
    }

    // İstasyonun görünen adını verir
    public String istasyonAdi() {
        return ISTASYON_ADI;
    }

    // Kart numarasına göre kartı bulur bulunamazsa null verir
    public synchronized YakitKarti kartBul(String kartNo) {
        if (kartNo == null) {
            return null;
        }
        for (YakitKarti kart : kartlar) {
            if (kart.getKartNo().equals(kartNo)) {
                return kart;
            }
        }
        return null;
    }

    // Telefon ve parola ile üyeyi doğrular
    public synchronized UyeHesabi uyeDogrula(String telefon, String parola) {
        if (telefon == null) {
            return null;
        }
        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(telefon.trim()) && uye.parolaDogruMu(parola)) {
                return uye;
            }
        }
        return null;
    }

    // Yeni üye ve kart oluşturup ilk verileri dosyaya kaydeder
    public synchronized UyeHesabi yeniUyeOlustur(String ad, String soyad, String telefon, String parola) {
        if (ad == null || soyad == null || telefon == null || parola == null
                || ad.isBlank() || soyad.isBlank() || telefon.isBlank() || parola.length() < 4) {
            throw new IllegalArgumentException("Üye bilgileri eksik veya şifre çok kısa");
        }
        String temizAd = alan(ad.trim());
        String temizSoyad = alan(soyad.trim());
        String temizTelefon = alan(telefon.trim());
        String temizParola = alan(parola);

        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(temizTelefon)) {
                throw new IllegalArgumentException("Bu telefon numarasıyla üyelik zaten var.");
            }
        }

        String uyeNo = yeniUyeNumarasi();
        UyeHesabi uye = new UyeHesabi(uyeNo, temizAd + " " + temizSoyad,
                temizTelefon, temizParola);
        YakitKarti kart = new YakitKarti(uyeNo, 0);
        uyeler.put(uyeNo, uye);
        kartlar.add(kart);
        try {
            kaydet();
        } catch (IllegalStateException hata) {
            uyeler.remove(uyeNo);
            kartlar.remove(kart);
            throw hata;
        }
        return uye;
    }

    // Mevcut kullanıcı numaralarından sonraki sıra numarasını üretir
    private String yeniUyeNumarasi() {
        long enBuyukNo = 1000;
        for (String uyeNo : uyeler.keySet()) {
            try {
                enBuyukNo = Math.max(enBuyukNo, Long.parseLong(uyeNo));
            } catch (NumberFormatException hata) {
                // Sayısal olmayan eski numara varsa yeni numara üretiminde atlanır
            }
        }
        return String.valueOf(enBuyukNo + 1);
    }

    // Üyenin yakıt kartını verir
    public YakitKarti uyeKartiGetir(UyeHesabi uye) {
        if (uye == null) {
            return null;
        }
        return kartBul(uye.getKullaniciNo());
    }

    // Kart bakiyesini artırır ve yüklemeyi işlem geçmişine kaydeder
    public synchronized void bakiyeYukle(String kartNo, double tutar) {
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadı.");
        }
        if (!Double.isFinite(tutar) || tutar <= 0 || tutar > 10000) {
            throw new IllegalArgumentException("Yükleme tutarı 0 ile 10000 arasında olmalı");
        }
        tutar = paraYuvarla(tutar);
        if (tutar <= 0) throw new IllegalArgumentException("Yükleme tutarı en az bir kuruş olmalı");
        String islemNo = String.valueOf(islemDeposu.listele().size() + 1);
        BakiyeYukleme yukleme = new BakiyeYukleme(islemNo, new Date(), tutar, kartNo);
        double eskiBakiye = kart.getBakiye();
        kart.bakiyeYukle(tutar);
        islemDeposu.ekle(yukleme);
        try {
            kaydet();
        } catch (IllegalStateException hata) {
            kart.setBakiye(eskiBakiye);
            islemDeposu.sonKaydiSil();
            throw hata;
        }
    }

    // Tür adına göre yakıtı bulur
    public synchronized Yakit yakitBul(String tur) {
        if (tur == null) {
            return null;
        }
        return yakitlar.get(tur.toUpperCase(Locale.ROOT));
    }

    // Yakıt kodunu dosya kayıt türüne çevirir
    public static String yakitTuruGetir(char kod) {
        return YAKIT_KODLARI.get(Character.toUpperCase(kod));
    }

    // Dosya kayıt türünün tek harfli yakıt kodunu verir
    public static char yakitKoduGetir(String tur) {
        if (tur == null) {
            throw new IllegalArgumentException("Yakıt türü boş olamaz.");
        }
        for (Map.Entry<Character, String> kayit : YAKIT_KODLARI.entrySet()) {
            if (kayit.getValue().equalsIgnoreCase(tur.trim())) {
                return kayit.getKey();
            }
        }
        throw new IllegalArgumentException("Bilinmeyen yakıt türü: " + tur);
    }

    // Yakıt kayıtlarının değiştirilemeyen bir kopyasını verir
    public synchronized List<Yakit> yakitlariGetir() {
        return new ArrayList<>(yakitlar.values());
    }

    // Satış işlem geçmişinin kopyasını verir
    public synchronized List<Satis> satislariGetir() {
        List<Satis> satislar = new ArrayList<>();
        for (Islem islem : islemDeposu.listele()) {
            if (islem instanceof Satis satis) {
                satislar.add(satis);
            }
        }
        return satislar;
    }

    // Belirtilen karta ait satışları verir
    public List<Satis> satislariGetir(String kartNo) {
        List<Satis> satislar = new ArrayList<>();
        for (Satis satis : satislariGetir()) {
            if (kartNo != null && satis.getKartNo().equals(kartNo)) {
                satislar.add(satis);
            }
        }
        return satislar;
    }

    // Satış ve bakiye yükleme kayıtlarını işlem listesi olarak verir
    // Satış ve bakiye yükleme kayıtlarının kopyasını verir
    public synchronized List<Islem> islemleriGetir() {
        return islemDeposu.listele();
    }

    // Üye hesaplarının listesini verir
    public synchronized List<UyeHesabi> uyeHesaplariniGetir() {
        return new ArrayList<>(uyeler.values());
    }

    // Kart yakıt ve stok koşulları uygunsa yeni yakıt satışı yapar
    public synchronized Satis satisBaslat(String kartNo, String plaka, String tur, double litre)
            throws StokYetersiz {
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadı.");
        }

        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }

        String gecerliPlaka = plakaKontrolEt(plaka);
        if (!Double.isFinite(litre) || litre <= 0 || litre > 45) {
            throw new IllegalArgumentException("Alınacak yakıt 0 ile 45 litre arasında olmalı.");
        }
        if (yakit.getStokLitresi() < litre) {
            throw new StokYetersiz("İstasyonda yeterli yakıt yok.");
        }

        double tutar = paraYuvarla(litre * yakit.getLitreFiyati());
        if (kart.getBakiye() < tutar) {
            throw new YetersizBakiye("Kart bakiyesi yetersiz.");
        }

        String fisNo = String.valueOf(islemDeposu.listele().size() + 1);
        Satis satis = new Satis(fisNo, new Date(),
                gecerliPlaka, tur.toUpperCase(Locale.ROOT), litre,
                yakit.getLitreFiyati(), kartNo);
        double eskiBakiye = kart.getBakiye();
        double eskiStok = yakit.getStokLitresi();
        kart.odemeYap(tutar);
        yakit.stokDus(litre);
        islemDeposu.ekle(satis);
        try {
            kaydet();
        } catch (IllegalStateException hata) {
            kart.setBakiye(eskiBakiye);
            yakit.setStokLitresi(eskiStok);
            islemDeposu.sonKaydiSil();
            throw hata;
        }
        return satis;
    }

    // Plakayı doğrular ve büyük harfli biçimde döndürür
    public String plakaKontrolEt(String plaka) {
        if (plaka == null || plaka.isBlank()) {
            throw new IllegalArgumentException("Plaka boş olamaz.");
        }
        return alan(plaka.trim()).toUpperCase(Locale.forLanguageTag("tr-TR"));
    }

    // Yakıt türü adına göre fiyatı günceller
    public synchronized void fiyatGuncelle(String tur, double yeniFiyat) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }
        fiyatGuncelle(yakit, yeniFiyat);
    }

    // Yakıt nesnesi üzerinden litre fiyatını günceller
    public synchronized void fiyatGuncelle(Yakit yakit, double yeniFiyat) {
        if (yakit == null || yakitlar.get(yakit.kayitTuru()) != yakit) {
            throw new IllegalArgumentException("Yakıt istasyonda kayıtlı değil.");
        }
        double eskiFiyat = yakit.getLitreFiyati();
        yakit.setLitreFiyati(yeniFiyat);
        yakitlar.replace(yakit.kayitTuru(), yakit);
        try {
            kaydet();
        } catch (IllegalStateException hata) {
            yakit.setLitreFiyati(eskiFiyat);
            throw hata;
        }
    }

    // Yakıt türü adına göre depoya stok ekler
    public synchronized void stokEkle(String tur, double litre) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }
        stokEkle(yakit, litre);
    }

    // Yakıt nesnesi üzerinden depoya miktar ekler
    public synchronized void stokEkle(Yakit yakit, double litre) {
        if (yakit == null || yakitlar.get(yakit.kayitTuru()) != yakit) {
            throw new IllegalArgumentException("Yakıt istasyonda kayıtlı değil.");
        }
        double eskiStok = yakit.getStokLitresi();
        yakit.stokEkle(litre);
        try {
            kaydet();
        } catch (IllegalStateException hata) {
            yakit.setStokLitresi(eskiStok);
            throw hata;
        }
    }

    // Satış ve rapor servisinin aynı paket içindeki yuvarlama yardımcısıdır
    static double paraYuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }
}
