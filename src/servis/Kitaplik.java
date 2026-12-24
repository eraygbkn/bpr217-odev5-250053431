package servis;

import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    public Kitap kitapBul(String kitapKodu) {
        for (Kitap kitap : kitaplar) {
            if (kitap.getKitapKodu().equals(kitapKodu)) {
                return kitap;
            }
        }
        return null;
    }

    public void kitapEkle(Kitap kitap) {
        if (kitap == null) {
            throw new IllegalArgumentException("Eklenecek kitap boş olamaz.");
        }
        if (kitapBul(kitap.getKitapKodu()) != null) {
            throw new IllegalArgumentException(
                    "Bu kodla kayıtlı bir kitap zaten var: " + kitap.getKitapKodu()
            );
        }
        kitaplar.add(kitap);
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();
        kitaplar.forEach(kitap -> {
            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }
        });
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);
        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı 0'dan büyük olmalıdır.");
        }
        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Durumu BITTI olan kitaba okuma oturumu eklenemez.");
        }

        int mevcutOkunan = toplamOkunanSayfa(kitapKodu);
        int yeniToplam = mevcutOkunan + okunanSayfa;
        if (yeniToplam > kitap.getSayfaSayisi()) {
            throw new IllegalArgumentException(
                    "Toplam okunan sayfa (" + yeniToplam + ") kitabın sayfa sayısını ("
                            + kitap.getSayfaSayisi() + ") aşamaz."
            );
        }

        OkumaOturumu yeniOturum = new OkumaOturumu(kitapKodu, tarih, okunanSayfa);
        oturumlar.add(yeniOturum);

        if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {
            kitap.durumGuncelle(OkumaDurumu.OKUNUYOR);
        }
        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.durumGuncelle(OkumaDurumu.BITTI);
        }
    }

    public int toplamOkunanSayfa(String kitapKodu) {
        int toplam = 0;
        for (OkumaOturumu oturum : oturumlar) {
            if (oturum.kitapKodu().equals(kitapKodu)) {
                toplam += oturum.okunanSayfa();
            }
        }
        return toplam;
    }

    public void kitapSil(String kitapKodu) {
        boolean kitapSilindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equals(kitapKodu));
        if (!kitapSilindi) {
            throw new IllegalArgumentException("Silinecek kitap bulunamadı: " + kitapKodu);
        }
        oturumlar.removeIf(oturum -> oturum.kitapKodu().equals(kitapKodu));
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new EnumMap<>(Tur.class);
        for (OkumaOturumu oturum : oturumlar) {
            Kitap kitap = kitapBul(oturum.kitapKodu());
            if (kitap != null) {
                sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum);
            }
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }
        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu);
        if (kitap == null) {
            throw new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu);
        }
        kitap.puanVer(puan);
    }

    public int toplamKitapSayisi() {
        return kitaplar.size();
    }

    public Map<OkumaDurumu, Integer> durumaGoreKitapSayilari() {
        Map<OkumaDurumu, Integer> sayilar = new EnumMap<>(OkumaDurumu.class);
        for (OkumaDurumu durum : OkumaDurumu.values()) {
            sayilar.put(durum, 0);
        }
        for (Kitap kitap : kitaplar) {
            sayilar.merge(kitap.getDurum(), 1, Integer::sum);
        }
        return sayilar;
    }

    public Kitap enCokSayfaOkunanKitap() {
        Map<String, Integer> kitapSayfalari = new HashMap<>();
        for (OkumaOturumu oturum : oturumlar) {
            kitapSayfalari.merge(oturum.kitapKodu(), oturum.okunanSayfa(), Integer::sum);
        }

        Kitap enCokOkunan = null;
        int enYuksekSayfa = 0;
        for (Map.Entry<String, Integer> kayit : kitapSayfalari.entrySet()) {
            Kitap kitap = kitapBul(kayit.getKey());
            if (kitap != null && kayit.getValue() > enYuksekSayfa) {
                enYuksekSayfa = kayit.getValue();
                enCokOkunan = kitap;
            }
        }
        return enCokOkunan;
    }

    public Double ortalamaPuan() {
        int toplamPuan = 0;
        int puanliKitapSayisi = 0;
        for (Kitap kitap : kitaplar) {
            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                toplamPuan += kitap.getPuan();
                puanliKitapSayisi++;
            }
        }
        if (puanliKitapSayisi == 0) {
            return null;
        }
        return (double) toplamPuan / puanliKitapSayisi;
    }
}
