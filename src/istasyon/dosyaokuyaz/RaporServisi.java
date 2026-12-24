package istasyon.dosyaokuyaz;

import istasyon.dosya.TarihHesaplayici;
import istasyon.satisislemleri.BakiyeYukleme;
import istasyon.satisislemleri.Islem;
import istasyon.satisislemleri.Satis;
import istasyon.yakitlar.Yakit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Satış bakiye yükleme ve stok bilgilerini arka plan iş parçacıklarıyla raporlar
public class RaporServisi {
    private final List<Islem> islemler;
    private final List<Yakit> yakitlar;

    // Rapor için işlem ve yakıt görüntülerini kopyalayarak alır
    public RaporServisi(List<Islem> islemler, List<Yakit> yakitlar) {
        this.islemler = new ArrayList<>(islemler);
        this.yakitlar = new ArrayList<>(yakitlar);
    }

    // Tüm işlem geçmişi ile stok özetini verir
    public List<String> raporla() {
        return raporla(false, 1);
    }

    // Son yedi takvim günündeki işlemleri seçilen ölçüte göre listeler
    public List<String> sonYediGunRaporu(int siralama) {
        if (siralama < 1 || siralama > 3) {
            throw new IllegalArgumentException("Sıralama 1, 2 veya 3 olmalıdır.");
        }
        return raporla(true, siralama);
    }

    // Seçilen işlem kapsamı için iki rapor iş parçacığını başlatıp sonucunu birleştirir
    private List<String> raporla(boolean sonYediGun, int siralama) {
        List<String> raporSatirlari = new ArrayList<>();
        List<Throwable> hatalar = java.util.Collections.synchronizedList(new ArrayList<>());
        Thread islemThread = new IslemRaporu(sonYediGun, siralama, raporSatirlari);
        Thread stokThread = new Thread(new StokRaporu(raporSatirlari));
        islemThread.setUncaughtExceptionHandler((thread, hata) -> hatalar.add(hata));
        stokThread.setUncaughtExceptionHandler((thread, hata) -> hatalar.add(hata));

        islemThread.start();
        stokThread.start();

        try {
            islemThread.join();
            stokThread.join();
        } catch (InterruptedException hata) {
            islemThread.interrupt();
            stokThread.interrupt();
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Rapor hazırlanırken işlem kesildi.", hata);
        }

        if (!hatalar.isEmpty()) {
            throw new IllegalStateException("Rapor hazırlanamadı", hatalar.get(0));
        }
        synchronized (raporSatirlari) {
            raporSatirlari.sort(Comparator.comparingInt(
                    satir -> satir.startsWith("[STOK] ") ? 1 : 0));
            for (int i = 0; i < raporSatirlari.size(); i++) {
                if (raporSatirlari.get(i).startsWith("[STOK] ")) {
                    raporSatirlari.set(i, raporSatirlari.get(i).substring(7));
                }
            }
            return new ArrayList<>(raporSatirlari);
        }
    }

    // Ortak işlem listesini tarihe göre gruplar ve finans özetini üretir
    private class IslemRaporu extends Thread {
        private final boolean sonYediGun;
        private final int siralama;
        private final List<String> raporSatirlari;

        // Rapor kapsamını ve işlem sırasını belirler
        private IslemRaporu(boolean sonYediGun, int siralama, List<String> raporSatirlari) {
            this.raporSatirlari = raporSatirlari;
            this.sonYediGun = sonYediGun;
            this.siralama = siralama;
        }

        // İşlemleri ve finans toplamlarını ortak rapor listesine ekler
        @Override
        public void run() {
            short gunAraligi = 7;
            Date simdi = new Date();
            Date baslangic = sonYediGun ? TarihHesaplayici.gunBaslangici(simdi, 1 - gunAraligi) : null;
            Date bitis = sonYediGun ? TarihHesaplayici.gunBaslangici(simdi, 1) : null;
            Map<String, List<Islem>> gunlukIslemler = new TreeMap<>();
            Map<Character, Integer> yakitTuruSayilari = new HashMap<>();
            double[][] toplamlar = new double[2][3];
            double toplamLitre = 0;
            int satisSayisi = 0;
            int yuklemeSayisi = 0;

            for (Islem islem : islemler) {
                if (baslangic != null && (islem.getTarih().before(baslangic)
                        || !islem.getTarih().before(bitis))) {
                    continue;
                }
                String gun = TarihHesaplayici.gunAnahtari(islem.getTarih());
                gunlukIslemler.computeIfAbsent(gun, anahtar -> new ArrayList<>()).add(islem);

                if (islem instanceof Satis satis) {
                    char kod = IstasyonMerkezi.yakitKoduGetir(satis.getYakitTuru());
                    yakitTuruSayilari.put(kod, yakitTuruSayilari.getOrDefault(kod, 0) + 1);
                    toplamlar[0][0]++;
                    toplamlar[0][1] += satis.getTutar();
                    toplamlar[0][2] += satis.getLitre();
                    toplamLitre += satis.getLitre();
                    satisSayisi++;
                } else if (islem instanceof BakiyeYukleme yukleme) {
                    toplamlar[1][0]++;
                    toplamlar[1][1] += yukleme.getTutar();
                    yuklemeSayisi++;
                }
            }

            byte yakitTuruAdedi = (byte) Math.min(yakitTuruSayilari.size(), Byte.MAX_VALUE);
            long toplamSatisAdedi = satisSayisi;
            float ortalamaLitre = satisSayisi == 0 ? 0.0f : (float) (toplamLitre / satisSayisi);

            synchronized (raporSatirlari) {
                raporSatirlari.add(sonYediGun ? "--- SON 7 GÜN İŞLEM RAPORU ---" : "--- İŞLEM RAPORU ---");
                raporSatirlari.add("Satış sayısı: " + toplamSatisAdedi
                        + ", ciro: " + IstasyonMerkezi.paraYuvarla(toplamlar[0][1]) + " TL");
                raporSatirlari.add("Bakiye yüklemesi: " + yuklemeSayisi
                        + ", toplam " + IstasyonMerkezi.paraYuvarla(toplamlar[1][1]) + " TL");
                raporSatirlari.add("Ortalama satış miktarı: " + ortalamaLitre + " L"
                        + ", yakıt türü sayısı: " + yakitTuruAdedi);

                for (Map.Entry<Character, Integer> kayit : yakitTuruSayilari.entrySet()) {
                    raporSatirlari.add(IstasyonMerkezi.yakitTuruGetir(kayit.getKey())
                            + " satış adedi: " + kayit.getValue());
                }

                List<Islem> siraliIslemler = new ArrayList<>();
                for (Map.Entry<String, List<Islem>> gun : gunlukIslemler.entrySet()) {
                    raporSatirlari.add(gun.getKey() + " işlem sayısı " + gun.getValue().size());
                    siraliIslemler.addAll(gun.getValue());
                }
                siraliIslemler.sort(islemSiralamasi(siralama));
                int sayfaBoyutu = 10;
                for (int i = 0; i < siraliIslemler.size(); i++) {
                    if (i % sayfaBoyutu == 0) {
                        raporSatirlari.add("Kayıt grubu " + (i / sayfaBoyutu + 1));
                    }
                    raporSatirlari.add(siraliIslemler.get(i).toString());
                }

                String[][] etiketler = {
                        {"Satış adedi", "Satış cirosu", "Satılan litre"},
                        {"Yükleme adedi", "Yüklenen bakiye", ""}
                };
                for (int satir = 0; satir < toplamlar.length; satir++) {
                    for (int sutun = 0; sutun < toplamlar[satir].length; sutun++) {
                        if (etiketler[satir][sutun].isEmpty()) continue;
                        String deger = sutun == 0
                                ? String.valueOf((long) toplamlar[satir][sutun])
                                : String.valueOf(IstasyonMerkezi.paraYuvarla(toplamlar[satir][sutun]));
                        raporSatirlari.add(etiketler[satir][sutun] + " " + deger);
                    }
                }
            }
        }
    }

    // Yakıt stoklarını ortak rapor listesine ekler
    private class StokRaporu implements Runnable {
        private final List<String> raporSatirlari;

        // Stok satırlarını bu raporun listesine ekler
        private StokRaporu(List<String> raporSatirlari) {
            this.raporSatirlari = raporSatirlari;
        }

        // Yakıt stoklarını ortak rapor listesine ekler
        @Override
        public void run() {
            synchronized (raporSatirlari) {
                raporSatirlari.add("[STOK] --- STOK DURUMU ---");
                for (Yakit yakit : yakitlar) {
                    raporSatirlari.add("[STOK] " + yakit.urunAdi() + " kalan stok: "
                            + yakit.getStokLitresi() + " L");
                    if (yakit instanceof istasyon.yakitlar.SiviYakit sivi) {
                        raporSatirlari.add("[STOK] Boş kapasite: " + sivi.bosKapasite() + " L");
                    }
                }
            }
        }
    }

    // İşletmecinin seçtiği sıralama ölçütüne göre işlem Comparator ı üretir
    private Comparator<Islem> islemSiralamasi(int siralama) {
        return switch (siralama) {
            case 2 -> Comparator.comparingDouble(Islem::getTutar);
            case 3 -> Comparator.comparing(Islem::islemTuru);
            default -> Comparator.comparing(Islem::getTarih);
        };
    }
}
