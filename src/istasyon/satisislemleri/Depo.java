package istasyon.satisislemleri;
import java.util.ArrayList;
import java.util.List;

public class Depo<T extends Islem> {
    private final List<T> kayitlar=new ArrayList<>();

    // kaydı depoya ekler
    public void ekle(T kayit){kayitlar.add(kayit);}

    // kayıtların listesini verir
    public List<T> listele(){return new ArrayList<>(kayitlar);}

    // listedekileri yazdırır
    public static <E> void yazdir(List<E> liste){for(E e:liste)System.out.println(e);}

    // listedeki kayıt sayısını verir
    public static <E> int say(List<? extends E> liste){return liste.size();}
}
