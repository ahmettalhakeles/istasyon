package istasyon.dosyaokuyaz;

import istasyon.yakitlar.Benzin;
import istasyon.yakitlar.Dizel;
import istasyon.yakitlar.Lpg;
import istasyon.yakitlar.Yakit;
import istasyon.uyeislemleri.UyeHesabi;
import istasyon.uyeislemleri.YakitKarti;
import istasyon.satisislemleri.Depo;
import istasyon.satisislemleri.Satis;
import istasyon.hatalar.StokYetersiz;
import istasyon.hatalar.YetersizBakiye;
import java.io.*;
import java.util.*;

public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakıt İstasyonu";
    private static final String VERI_DOSYASI = "data/istasyon.txt";
    private static final String ORNEK_DOSYA = "src/istasyon/dosya/istasyon-ornek.txt";
    private static IstasyonMerkezi instance;

    private final Map<String, Yakit> yakitlar = new LinkedHashMap<>();
    private final Map<String, UyeHesabi> uyeler = new HashMap<>();
    private final Set<YakitKarti> kartlar = new HashSet<>();
    private final Depo<Satis> satisDeposu = new Depo<>();

    private IstasyonMerkezi() {
        dosyayiYukle();}

    // tek bir istasyon nesnesi olusturuyoruz
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) {
            instance = new IstasyonMerkezi();}
        return instance;}
    // dosyadaki bilgileri okuyoruz
    private void dosyayiYukle() {
        File veriDosyasi = new File(VERI_DOSYASI);

        if (!veriDosyasi.exists()) {
            ornekDosyadanKopyala(veriDosyasi);
        }
        try (Scanner okuyucu = new Scanner(veriDosyasi)) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();

                if (!satir.isBlank()) {
                    kaydiOku(satir.split("\\|", -1));
                }
            }
        } catch (FileNotFoundException hata) {
            throw new IllegalStateException("Veri dosyasi okunamadi", hata);}

        if (yakitlar.isEmpty()) {
            throw new IllegalStateException("Dosyada yakit kaydi yok");
        }
    }
    private void ornekDosyadanKopyala(File veriDosyasi) {
        File klasor = veriDosyasi.getParentFile();

        if (!klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Klasor olusturulamadi");
        }

        try (Scanner okuyucu = new Scanner(new File(ORNEK_DOSYA));
             BufferedWriter yazici = new BufferedWriter(new FileWriter(veriDosyasi))) {
            while (okuyucu.hasNextLine()) {
                yazici.write(okuyucu.nextLine());
                yazici.newLine();}
        } catch (IOException hata) {
            throw new IllegalStateException("Dosya kopyalanamadi", hata);
        }
    }
    // kaydin turune gore ilgili metodu cagiriyoruz
    private void kaydiOku(String[] alanlar) {
        if (alanlar[0].equals("YAKIT")) {
            yakitKaydiniOku(alanlar);
        } else if (alanlar[0].equals("UYE")) {
            uyeKaydiniOku(alanlar);
        } else if (alanlar[0].equals("SATIS")) {
            satisKaydiniOku(alanlar);
        } else {
            throw new IllegalArgumentException("Gecersiz kayit turu");
        }
    }
    private void yakitKaydiniOku(String[] alanlar) {
        if (alanlar.length != 5) {
            throw new IllegalArgumentException("Eksik yakit bilgisi");
        }
        String tur = alanlar[1];
        double fiyat = Double.parseDouble(alanlar[2]);
        double stok = Double.parseDouble(alanlar[3]);
        double kapasite = Double.parseDouble(alanlar[4]);
        yakitlar.put(tur, yakitOlustur(tur, fiyat, stok, kapasite));
    }
    // dosyadaki uye ve kart bilgilerini aliyoruz
    private void uyeKaydiniOku(String[] alanlar) {
        if (alanlar.length != 7) {
            throw new IllegalArgumentException("Eksik uye bilgisi");
        }
        String uyeNo = alanlar[1];
        String adSoyad = alanlar[2] + " " + alanlar[3];
        String telefon = alanlar[4];
        double bakiye = Double.parseDouble(alanlar[5]);
        String parola = alanlar[6];

        UyeHesabi uye = new UyeHesabi(uyeNo, adSoyad, telefon, parola);
        YakitKarti kart = new YakitKarti(uyeNo, bakiye);
        uyeler.put(uyeNo, uye);
        kartlar.add(kart);
    }
    // dosyada bulunan eski satislari okuyoruz
    private void satisKaydiniOku(String[] alanlar) {
        if (alanlar.length != 8) {
            throw new IllegalArgumentException("Eksik satis bilgisi");
        }
        String islemNo = alanlar[1];
        Date tarih = new Date(Long.parseLong(alanlar[2]));
        String plaka = alanlar[3];
        String tur = alanlar[4];
        double litre = Double.parseDouble(alanlar[5]);
        double fiyat = Double.parseDouble(alanlar[6]);
        String kartNo = alanlar[7];

        Satis satis = new Satis(islemNo, tarih, plaka, tur, litre, fiyat, kartNo);
        satisDeposu.ekle(satis);
    }

    private Yakit yakitOlustur(String tur, double fiyat, double stok, double kapasite) {
        switch (tur) {
            case "BENZIN":
                return new Benzin(fiyat, stok, kapasite);
            case "DIZEL":
                return new Dizel(fiyat, stok, kapasite);
            case "LPG":
                return new Lpg(fiyat, stok, kapasite);
            default:
                throw new IllegalArgumentException("Gecersiz yakit turu");
        }
    }

    // yakit uye ve satis bilgilerini dosyaya yaziyoruz
    private void kaydet() {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(VERI_DOSYASI))) {

            for (Yakit yakit : yakitlar.values()) {
                yazici.write("YAKIT|" + yakit.kayitTuru()
                        + "|" + yakit.getLitreFiyati()
                        + "|" + yakit.getStokLitresi()
                        + "|" + yakit.getDepoKapasitesi());

                yazici.newLine();
            }
            for (UyeHesabi uye : uyeler.values()) {
                YakitKarti kart = kartBul(uye.getKullaniciNo());
                String[] adSoyad = uye.getAdSoyad().split(" ", 2);
                yazici.write("UYE|" + uye.getKullaniciNo()
                        + "|" + alan(adSoyad[0])
                        + "|" + alan(adSoyad.length > 1 ? adSoyad[1] : "")
                        + "|" + alan(uye.getTelefon())
                        + "|" + kart.getBakiye()
                        + "|" + alan(uye.parolaGetir()));
                yazici.newLine();
            }
            for (Satis satis : satisDeposu.listele()) {
                yazici.write("SATIS|" + satis.getIslemNo()
                        + "|" + satis.getTarih().getTime()
                        + "|" + alan(satis.getPlaka())
                        + "|" + satis.getYakitTuru()
                        + "|" + satis.getLitre()
                        + "|" + satis.getLitreFiyati()
                        + "|" + satis.getKartNo());
                yazici.newLine();
            }
        } catch (IOException hata) {
            throw new IllegalStateException("Veriler kaydedilemedi", hata);
        }
    }
    // dosyanin kayit duzeninin bozulmasini engelliyoruz
    private String alan(String deger) {
        if (deger.contains("|") || deger.contains("\n") || deger.contains("\r")) {
            throw new IllegalArgumentException("Gecersiz karakter kullanildi");
        }
        return deger;
    }
    public String istasyonAdi() {
        return ISTASYON_ADI;
    }
    public YakitKarti kartBul(String kartNo) {
        for (YakitKarti kart : kartlar) {
            if (kart.getKartNo().equals(kartNo)) {
                return kart;
            }
        }
        return null;
    }
    // telefon ve sifre dogru mu kontrol ediyoruz
    public UyeHesabi uyeDogrula(String telefon, String parola) {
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
    // yeni uye ve ona ait kart olusturuyoruz
    public UyeHesabi yeniUyeOlustur(String ad, String soyad, String telefon, String parola) {
        ad = alan(ad.trim());
        soyad = alan(soyad.trim());
        telefon = alan(telefon.trim());
        parola = alan(parola);

        if (ad.isEmpty() || soyad.isEmpty() || telefon.isEmpty()) {
            throw new IllegalArgumentException("Bilgiler bos birakilamaz");
        }
        if (parola.length() < 4) {
            throw new IllegalArgumentException("Sifre en az 4 karakter olmali");
        }
        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(telefon)) {
                throw new IllegalArgumentException("Bu telefon numarasi zaten kayitli");
            }
        }
        String uyeNo = yeniUyeNumarasi();
        UyeHesabi uye = new UyeHesabi(uyeNo, ad + " " + soyad, telefon, parola);
        uyeler.put(uyeNo, uye);
        kartlar.add(new YakitKarti(uyeNo, 0));
        kaydet();
        return uye;
    }
    // her yeni uyeye farkli numara veriyoruz
    private String yeniUyeNumarasi() {
        long enBuyukNo = 1000;
        for (String uyeNo : uyeler.keySet()) {
            try {
                enBuyukNo = Math.max(enBuyukNo, Long.parseLong(uyeNo));
            } catch (NumberFormatException hata) {
                // sayi olmayan eski uye numaralarini atliyoruz
            }
        }
        return String.valueOf(enBuyukNo + 1);
    }
    public YakitKarti uyeKartiGetir(UyeHesabi uye) {
        if (uye == null) {
            return null;
        }
        return kartBul(uye.getKullaniciNo());
    }
    // kartin bakiyesini arttirip dosyaya kaydediyoruz
    public void bakiyeYukle(String kartNo, double tutar) {
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadi");
        }
        if (!Double.isFinite(tutar) || tutar <= 0 || tutar > 10000) {
            throw new IllegalArgumentException("Gecersiz yukleme tutari");
        }
        kart.bakiyeYukle(tutar);
        kaydet();
    }
    public Yakit yakitBul(String tur) {
        if (tur == null) {
            return null;
        }
        return yakitlar.get(tur.toUpperCase(Locale.ROOT));
    }
    public List<Yakit> yakitlariGetir() {
        return new ArrayList<>(yakitlar.values());
    }
    public List<Satis> satislariGetir() {
        return satisDeposu.listele();
    }
    public List<UyeHesabi> uyeHesaplariniGetir() {
        return new ArrayList<>(uyeler.values());
    }
    // satis yapmadan once kart ve stok kontrolu yapiyoruz
    public Satis satisBaslat(String kartNo, String plaka, String tur, double litre)
            throws StokYetersiz {

        YakitKarti kart = kartBul(kartNo);
        Yakit yakit = yakitBul(tur);

        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadi");
        }

        if (yakit == null) {
            throw new IllegalArgumentException("Yakit bulunamadi");
        }
        plaka = plakaKontrolEt(plaka);

        if (!Double.isFinite(litre) || litre <= 0 || litre > 45) {
            throw new IllegalArgumentException("En fazla 45 litre yakit alabilirsiniz");
        }

        if (yakit.getStokLitresi() < litre) {
            throw new StokYetersiz("Yeterli yakit yok");
        }
        double tutar = paraYuvarla(litre * yakit.getLitreFiyati());
        if (tutar <= 0) {
            throw new IllegalArgumentException("Gecersiz satis tutari");
        }
        if (kart.getBakiye() < tutar) {
            throw new YetersizBakiye("Kart bakiyesi yetersiz");
        }
        String fisNo = String.valueOf(satisDeposu.listele().size() + 1);

        Satis satis = new Satis(fisNo, new Date(), plaka,
                yakit.kayitTuru(), litre, yakit.getLitreFiyati(), kartNo);

        // bakiye ve stoktan alinan miktari dusuyoruz
        kart.odemeYap(tutar);
        yakit.stokDus(litre);
        satisDeposu.ekle(satis);
        kaydet();
        return satis;
    }
    public String plakaKontrolEt(String plaka) {
        if (plaka == null || plaka.isBlank()) {
            throw new IllegalArgumentException("Plaka bos olamaz");
        }
        return alan(plaka.trim().toUpperCase(Locale.forLanguageTag("tr-TR")));
    }
    // yakitin litre fiyatini degistiriyoruz
    public void fiyatGuncelle(String tur, double yeniFiyat) {
        Yakit yakit = yakitBul(tur);

        if (yakit == null) {
            throw new IllegalArgumentException("Yakit bulunamadi");
        }

        yakit.setLitreFiyati(yeniFiyat);
        kaydet();
    }
    // depoya yeni yakit ekliyoruz
    public void stokEkle(String tur, double litre) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakit bulunamadi");
        }
        yakit.stokEkle(litre);
        kaydet();
    }
    public static double paraYuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }
}