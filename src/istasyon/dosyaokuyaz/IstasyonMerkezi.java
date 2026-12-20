package istasyon.dosyaokuyaz;
import istasyon.yakitlar.Benzin;
import istasyon.yakitlar.Dizel;
import istasyon.yakitlar.Lpg;
import istasyon.yakitlar.Yakit;
import java.io.*;
import java.util.*;

public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakıt İstasyonu";
    private static final String VERI_DOSYASI = "data/istasyon.txt";
    private static final String ORNEK_DOSYA = "src/istasyon/dosya/istasyon-ornek.txt";
    private static IstasyonMerkezi instance;
    private final Map<String, Yakit> yakitlar = new LinkedHashMap<>();

    private IstasyonMerkezi() {
        dosyayiYukle();
    }
    // tek bir istasyon nesnesi olusturuyoruz
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) {
            instance = new IstasyonMerkezi();}
        return instance;
    }
    // dosyadan yakit bilgilerini okuyoruz
    private void dosyayiYukle() {
        File veriDosyasi = new File(VERI_DOSYASI);
        if (!veriDosyasi.exists()) {
            ornekDosyadanKopyala(veriDosyasi);
        }
        try (Scanner okuyucu = new Scanner(veriDosyasi)) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                if (!satir.isBlank()) {
                    kaydiOku(satir.split("\\|", -1));}
            }
        }
        catch (FileNotFoundException hata) {
            throw new IllegalStateException("Veri dosyasi okunamadi", hata);}
        if (yakitlar.isEmpty()) {
            throw new IllegalStateException("Dosyada yakit kaydi yok");}
    }
    // dosya yoksa ornek dosyadan kopyaliyoruz
    private void ornekDosyadanKopyala(File veriDosyasi) {
        File klasor = veriDosyasi.getParentFile();

        if (!klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Klasor olusturulamadi");}
        try (Scanner okuyucu = new Scanner(new File(ORNEK_DOSYA));
             BufferedWriter yazici = new BufferedWriter(new FileWriter(veriDosyasi))) {

            while (okuyucu.hasNextLine()) {
                yazici.write(okuyucu.nextLine());
                yazici.newLine();}}
        catch (IOException hata) {
            throw new IllegalStateException("Dosya kopyalanamadi", hata);
        }
    }
    private void kaydiOku(String[] alanlar) {
        if (alanlar[0].equals("YAKIT")) {
            yakitKaydiniOku(alanlar);}
        else {
            throw new IllegalArgumentException("Gecersiz kayit turu");}
    }
    // yakit bilgilerini ayri ayri aliyoruz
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
    private Yakit yakitOlustur(String tur, double fiyat, double stok, double kapasite) {
        switch (tur) {
            case "BENZIN":
                return new Benzin(fiyat, stok, kapasite);
            case "DIZEL":
                return new Dizel(fiyat, stok, kapasite);
            case "LPG":
                return new Lpg(fiyat, stok, kapasite);
            default:
                throw new IllegalArgumentException("Gecersiz yakit turu");}
    }
    // yakit bilgilerini dosyaya yaziyoruz
    private void kaydet() {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(VERI_DOSYASI))) {
            for (Yakit yakit : yakitlar.values()) {
                yazici.write("YAKIT|" + yakit.kayitTuru()
                        + "|" + yakit.getLitreFiyati()
                        + "|" + yakit.getStokLitresi()
                        + "|" + yakit.getDepoKapasitesi());
                yazici.newLine();
            }
        }
        catch (IOException hata) {
            throw new IllegalStateException("Veriler kaydedilemedi", hata);}
    }
}