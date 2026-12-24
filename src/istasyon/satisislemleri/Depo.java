package istasyon.satisislemleri;

import java.util.ArrayList;
import java.util.List;

// İşlem kayıtlarını listede tutar
public class Depo<T extends Islem> {
    private final List<T> kayitlar = new ArrayList<>();

    // Geçerli işlemi listeye ekler
    public void ekle(T kayit) {
        if (kayit == null) throw new IllegalArgumentException("Kayıt boş olamaz");
        kayitlar.add(kayit);
    }

    // Kaydetme başarısızsa son işlemi kaldırır
    public void sonKaydiSil() {
        if (!kayitlar.isEmpty()) kayitlar.remove(kayitlar.size() - 1);
    }

    // Asıl listeyi korumak için bir kopya verir
    public List<T> listele() {
        return new ArrayList<>(kayitlar);
    }

    public static <E> void yazdir(List<E> liste) {
        for (E kayit : liste) System.out.println(kayit);
    }

    public static <E> int say(List<? extends E> liste) {
        return liste.size();
    }
}
