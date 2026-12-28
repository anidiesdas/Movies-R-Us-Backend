package de.htw.kbe.common.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import java.util.Optional;

/**
 * Alle eigenen Einstellungen unter {@code moviesrus.*} aus {@code application.properties}.
 *
 * <p>Klassen lassen sich diese Schnittstelle per Konstruktor übergeben, statt Hosts, Schlüssel
 * oder Grenzwerte selbst zu lesen. Werte kommen aus Umgebungsvariablen, siehe
 * {@code .env.example}.
 */
@ConfigMapping(prefix = "moviesrus")
public interface MoviesRusConfig {

    /**
     * Öffentliche Adresse des Frontends, z. B. für Links in Einladungen und für CORS.
     *
     * @return URL ohne Schrägstrich am Ende
     */
    String publicUrl();

    /**
     * Zeitzone für Tagesgrenzen, z. B. „heute“ beim Gesehen-Datum.
     *
     * @return IANA-Name der Zeitzone
     */
    @WithDefault("Europe/Berlin")
    String timeZone();

    /**
     * Einstellungen für Anmeldung und Konten.
     *
     * @return Kontoeinstellungen
     */
    Auth auth();

    /**
     * Einstellungen für TMDB.
     *
     * @return TMDB-Einstellungen
     */
    Tmdb tmdb();

    /**
     * Einstellungen für Gruppen.
     *
     * @return Gruppeneinstellungen
     */
    Group group();

    /**
     * Einstellungen für die eigene Filmliste.
     *
     * @return Einstellungen der Filmliste
     */
    Entry entry();

    /**
     * Erfahrungspunkte und Level.
     *
     * @return XP-Einstellungen
     */
    Xp xp();

    /**
     * Geschmacksprofil.
     *
     * @return Einstellungen
     */
    Taste taste();

    /**
     * Avatar.
     *
     * @return Einstellungen
     */
    Avatar avatar();

    /**
     * Einstellungen für den Kalenderabgleich.
     *
     * @return Kalendereinstellungen
     */
    Calendar calendar();

    /**
     * Optionales Modul {@code ai}.
     *
     * @return KI-Einstellungen
     */
    Ai ai();

    /**
     * Optionales Modul {@code notification}.
     *
     * @return Benachrichtigungseinstellungen
     */
    Notification notification();

    /**
     * Zugang zur Verwaltung von Meilensteinen und Cosmetics.
     *
     * @return Einstellungen
     */
    Admin admin();

    /** Anmeldung, Tokens und Sperren. */
    interface Auth {

        /**
         * Gültigkeit des Zugriffstokens.
         *
         * @return Minuten
         */
        @WithDefault("60")
        int accessTokenMinutes();

        /**
         * Gültigkeit des Refresh-Tokens.
         *
         * @return Tage
         */
        @WithDefault("14")
        int refreshTokenDays();

        /**
         * Kostenfaktor für BCrypt.
         *
         * @return Kostenfaktor
         */
        @WithDefault("12")
        int bcryptCost();

        /**
         * Fehlversuche bis zur Sperre.
         *
         * @return Anzahl
         */
        @WithDefault("5")
        int maxFailedLogins();

        /**
         * Dauer der Sperre nach zu vielen Fehlversuchen.
         *
         * @return Minuten
         */
        @WithDefault("15")
        int lockMinutes();

        /**
         * Kulanzzeit, in der ein gerade ersetztes Refresh-Token noch einmal ankommen darf (z. B. aus einem
         * zweiten Tab), ohne als gestohlen zu gelten.
         *
         * @return Sekunden
         */
        @WithDefault("30")
        int refreshReuseGraceSeconds();

        /**
         * Mindestalter bei der Registrierung, wie bei der Einwilligung nach Art. 8 DSGVO in Deutschland.
         *
         * @return Jahre
         */
        @WithDefault("16")
        int minAge();
    }

    /**
     * Zugang zur Verwaltung. Ohne E-Mail oder Hash ist die Anmeldung zur Verwaltung abgeschaltet.
     */
    interface Admin {

        /**
         * E-Mail-Adresse für die Anmeldung zur Verwaltung ({@code ADMIN_EMAIL}).
         *
         * @return E-Mail, falls gesetzt
         */
        Optional<String> email();

        /**
         * BCrypt-Hash des Passworts ({@code ADMIN_PASSWORD_HASH}); das Passwort selbst steht nirgends.
         *
         * @return Hash, falls gesetzt
         */
        Optional<String> passwordHash();
    }

    /** Zugang zu TMDB; die Basis-URL steht unter {@code quarkus.rest-client.tmdb.url}. */
    interface Tmdb {

        /**
         * Lesezugriffs-Token (v4), leer in Tests.
         *
         * @return Token, falls gesetzt
         */
        Optional<String> apiToken();

        /**
         * Land für Anbieter und Altersfreigaben.
         *
         * @return ISO-3166-1-Code, z. B. {@code DE}
         */
        @WithDefault("DE")
        String defaultRegion();

        /**
         * Basis-URL für Poster und Hintergrundbilder, ohne Größe.
         *
         * @return URL ohne Schrägstrich am Ende, z. B. {@code https://image.tmdb.org/t/p}
         */
        @WithDefault("https://image.tmdb.org/t/p")
        String imageBaseUrl();

        /**
         * Wie lange gespeicherte Filmdetails gelten, bevor sie neu geladen werden.
         *
         * @return Tage
         */
        @WithDefault("7")
        int detailsMaxAgeDays();
    }

    /** Gruppen und Einladungen. */
    interface Group {

        /**
         * Länge des Einladungscodes.
         *
         * @return Anzahl Zeichen
         */
        @WithDefault("8")
        int inviteCodeLength();
    }

    /** Eigene Filmliste. */
    interface Entry {

        /**
         * Einträge je Seite, wenn die Anfrage keine Größe nennt.
         *
         * @return Anzahl Einträge
         */
        @WithDefault("20")
        int pageSize();

        /**
         * Größte erlaubte Seite.
         *
         * @return Anzahl Einträge
         */
        @WithDefault("100")
        int maxPageSize();
    }

    /** Erfahrungspunkte je Aktion und Level. */
    interface Xp {

        /**
         * Punkte für einen Film, der als gesehen eingetragen wird.
         *
         * @return XP
         */
        @WithDefault("10")
        int entryWatched();


        /**
         * Punkte für die erste Bewertung eines Films.
         *
         * @return XP
         */
        @WithDefault("4")
        int entryRated();

        /**
         * Punkte für jedes erneute Sehen eines Films.
         *
         * @return XP
         */
        @WithDefault("3")
        int entryRewatched();

        /**
         * Punkte für den ersten gespeicherten Avatar (Schritt im Onboarding), einmalig.
         *
         * @return XP
         */
        @WithDefault("25")
        int avatarCreated();

        /**
         * Punkte für einen erreichten Meilenstein, der von Anfang an sichtbar ist. Level-Meilensteine bringen keine.
         *
         * @return XP
         */
        @WithDefault("25")
        int milestoneVisible();

        /**
         * Punkte für einen erreichten Meilenstein, der bis dahin versteckt war.
         *
         * @return XP
         */
        @WithDefault("50")
        int milestoneHidden();

        /**
         * Punkte für den Aufstieg von Level 1 auf Level 2.
         *
         * @return XP
         */
        @WithDefault("50")
        int levelBase();

        /**
         * Faktor, um den jeder weitere Aufstieg mehr XP kostet als der vorige.
         *
         * @return Faktor über 1
         */
        @WithDefault("1.03")
        double levelGrowth();

        /**
         * Höchstes Level.
         *
         * @return Level
         */
        @WithDefault("100")
        int maxLevel();
    }

    /** Geschmacksprofil aus der Filmliste. */
    interface Taste {

        /**
         * Nach so vielen Tagen zählt ein Signal nur noch halb.
         *
         * @return Tage
         */
        @WithDefault("180")
        int halfLifeDays();

        /**
         * Punkte einer Bewertung, die weder „mag“ noch „mag nicht“ bedeuten.
         *
         * @return Punkte
         */
        @WithDefault("5")
        double ratingNeutral();

        /**
         * Teiler für den Beitrag einer Bewertung: {@code (Punkte − neutral) / Teiler}, damit 10 Punkte
         * {@code +1} und 0 Punkte {@code −1} ergeben.
         *
         * @return Teiler
         */
        @WithDefault("5")
        double ratingDivisor();

        /**
         * Beitrag eines gesehenen Films ohne Bewertung.
         *
         * @return Beitrag
         */
        @WithDefault("0.3")
        double watchedUnrated();

        /**
         * Zusätzlicher Beitrag je erneutem Sehen.
         *
         * @return Beitrag
         */
        @WithDefault("0.25")
        double rewatchBonus();

        /**
         * Höchstens so viele erneute Male zählen.
         *
         * @return Anzahl
         */
        @WithDefault("4")
        int maxRewatches();

        /**
         * Beitrag eines Films auf der Watchlist.
         *
         * @return Beitrag
         */
        @WithDefault("0.5")
        double watchlist();

        /**
         * Höchstens so viele Stichwörter je Film zählen.
         *
         * @return Anzahl
         */
        @WithDefault("10")
        int keywordsPerMovie();

        /**
         * Höchstens so viele Hauptrollen je Film zählen.
         *
         * @return Anzahl
         */
        @WithDefault("3")
        int castPerMovie();
    }

    /** Avatar und gespeicherte Outfits. */
    interface Avatar {

        /**
         * Höchstzahl gespeicherter Avatare je Person.
         *
         * @return Anzahl
         */
        @WithDefault("20")
        int maxAvatars();
    }

    /** Zugangsdaten für Google Calendar und Microsoft Graph. */
    interface Calendar {

        /**
         * Zugang zu Google Calendar.
         *
         * @return OAuth-Client
         */
        OauthClient google();

        /**
         * Zugang zu Microsoft Graph.
         *
         * @return OAuth-Client
         */
        OauthClient microsoft();

        /**
         * Schlüssel für AES-GCM, mit dem Kalender-Tokens verschlüsselt gespeichert werden.
         *
         * @return Schlüssel in Base64, falls gesetzt
         */
        Optional<String> tokenEncryptionKey();
    }

    /** OAuth-Zugangsdaten eines Kalenderdienstes. */
    interface OauthClient {

        /**
         * Client-ID.
         *
         * @return Client-ID, falls gesetzt
         */
        Optional<String> clientId();

        /**
         * Client-Secret.
         *
         * @return Client-Secret, falls gesetzt
         */
        Optional<String> clientSecret();
    }

    /** KI-Funktionen mit Gemini. */
    interface Ai {

        /**
         * Ob das Modul aktiv ist.
         *
         * @return {@code true}, wenn aktiv
         */
        @WithDefault("false")
        boolean enabled();

        /**
         * Schlüssel für die Gemini-API.
         *
         * @return Schlüssel, falls gesetzt
         */
        Optional<String> geminiApiKey();
    }

    /** Benachrichtigungen. */
    interface Notification {

        /**
         * Ob das Modul aktiv ist.
         *
         * @return {@code true}, wenn aktiv
         */
        @WithDefault("false")
        boolean enabled();
    }
}
