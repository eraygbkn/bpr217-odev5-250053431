package model;

public enum Tur {
    ROMAN("Roman"),
    BILIM("Bilim"),
    TARIH("Tarih"),
    KISISEL_GELISIM("Kişisel Gelişim"),
    DIGER("Diğer");

    private final String gorunenAd;

    Tur(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public static Tur fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Tür boş olamaz");
        }
        try {
            return valueOf(value.trim().toUpperCase(java.util.Locale.forLanguageTag("tr")));
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("Bilinmeyen tür: " + value);
        }
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
