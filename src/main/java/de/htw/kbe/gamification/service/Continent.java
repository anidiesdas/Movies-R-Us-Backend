package de.htw.kbe.gamification.service;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;

/**
 * Kontinente mit ihren Ländern (ISO-3166-1-Codes), auch früheren wie der Sowjetunion ({@code SU}), die TMDB
 * bei alten Filmen nennt. Länder auf zwei Kontinenten zählen dort, wo ihre Hauptstadt liegt.
 */
enum Continent {
    /** Afrika. */
    AFRICA("AO BF BI BJ BW CD CF CG CI CM CV DJ DZ EG EH ER ET GA GH GM GN GQ GW KE KM LR LS LY MA MG ML MR MU MW "
            + "MZ NA NE NG RE RW SC SD SH SL SN SO SS ST SZ TD TG TN TZ UG YT ZA ZM ZW"),
    /** Asien. */
    ASIA("AE AF AM AZ BD BH BN BT CN GE HK ID IL IN IQ IR JO JP KG KH KP KR KW KZ LA LB LK MM MN MO MV MY NP OM PH "
            + "PK PS QA SA SG SY TH TJ TL TM TR TW UZ VN YE"),
    /** Europa. */
    EUROPE("AD AL AT AX BA BE BG BY CH CS CY CZ DE DK EE ES FI FO FR GB GG GI GR HR HU IE IM IS IT JE LI LT LU LV "
            + "MC MD ME MK MT NL NO PL PT RO RS RU SE SI SJ SK SM SU UA VA XC XG XK YU"),
    /** Nordamerika mit Mittelamerika und Karibik. */
    NORTH_AMERICA("AG AI AN AW BB BL BM BQ BS BZ CA CR CU CW DM DO GD GL GP GT HN HT JM KN KY LC MF MQ MS MX NI PA "
            + "PM PR SV SX TC TT US VC VG VI"),
    /** Südamerika. */
    SOUTH_AMERICA("AR BO BR CL CO EC FK GF GY PE PY SR UY VE"),
    /** Ozeanien. */
    OCEANIA("AS AU CK FJ FM GU KI MH MP NC NF NR NU NZ PF PG PN PW SB TK TO TV VU WF WS");

    private final Set<String> countries;

    Continent(String countries) {
        this.countries = Set.of(countries.split(" "));
    }

    /**
     * Kontinent eines Landes.
     *
     * @param country ISO-3166-1-Code
     * @return Kontinent, falls bekannt
     */
    static Optional<Continent> of(String country) {
        return Arrays.stream(values()).filter(continent -> continent.countries.contains(country)).findFirst();
    }
}
