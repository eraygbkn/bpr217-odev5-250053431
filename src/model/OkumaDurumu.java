package model;

public enum OkumaDurumu {
    OKUNACAK("Okunacak"),
    OKUNUYOR("Okunuyor"),
    BITTI("Bitti");

    private final String gorunenAd;

    OkumaDurumu(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    public String getGorunenAd() {
        return gorunenAd;
    }

    public static OkumaDurumu fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz");
        }
        try {
            return valueOf(value.trim().toUpperCase(java.util.Locale.forLanguageTag("tr")));
        } catch (IllegalArgumentException hata) {
            throw new IllegalArgumentException("Bilinmeyen okuma durumu: " + value);
        }
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
