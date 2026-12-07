// Verantwortlich: Amar
package de.thi.dpe.team2.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LieferantRouteTest {

    @Test
    void bestellantwortWirdZuMessageBody() throws Exception {
        String body = LieferantRoute.nachricht("Lieferant_Bestellantwort_Team2",
                "{\"businessKey\":\"PH-0001:TP-M\",\"bestellantwortStatus\":\"BESTAETIGT\",\"packungen\":3}");
        assertEquals("{\"messageName\":\"Lieferant_Bestellantwort_Team2\",\"businessKey\":\"PH-0001:TP-M\","
                + "\"processVariables\":{\"bestellantwortStatus\":{\"value\":\"BESTAETIGT\",\"type\":\"String\"},"
                + "\"packungen\":{\"value\":3,\"type\":\"Long\"},"
                + "\"bestellung\":{\"value\":\"{\\\"bestellantwortStatus\\\":\\\"BESTAETIGT\\\",\\\"packungen\\\":3}\",\"type\":\"String\"}},"
                + "\"resultEnabled\":true}", body);
    }

    @Test
    void xmlVonLf0001() throws Exception {
        String json = XmlJson.xmlZuJson("<bestellantwort><businessKey>PH-0001:TP-M</businessKey>"
                + "<bestellantwortStatus>NICHT_VERFUEGBAR</bestellantwortStatus></bestellantwort>");
        assertEquals("{\"messageName\":\"Lieferant_Bestellantwort_Team2\",\"businessKey\":\"PH-0001:TP-M\","
                + "\"processVariables\":{\"bestellantwortStatus\":{\"value\":\"NICHT_VERFUEGBAR\",\"type\":\"String\"},"
                + "\"bestellung\":{\"value\":\"{\\\"bestellantwortStatus\\\":\\\"NICHT_VERFUEGBAR\\\"}\",\"type\":\"String\"}},"
                + "\"resultEnabled\":true}", LieferantRoute.nachricht("Lieferant_Bestellantwort_Team2", json));
    }

    @Test
    void versandmeldungSetztLieferung() throws Exception {
        String body = LieferantRoute.nachricht("Lieferant_Versandmeldung_Team2",
                "{\"businessKey\":\"PH-0001:TP-M\",\"sendungsnummer\":\"S-4711\"}");
        assertEquals("{\"messageName\":\"Lieferant_Versandmeldung_Team2\",\"businessKey\":\"PH-0001:TP-M\","
                + "\"processVariables\":{\"sendungsnummer\":{\"value\":\"S-4711\",\"type\":\"String\"},"
                + "\"lieferung\":{\"value\":\"{\\\"sendungsnummer\\\":\\\"S-4711\\\"}\",\"type\":\"String\"}},"
                + "\"resultEnabled\":true}", body);
    }

    @Test
    void ohneBusinessKeyFehler() {
        assertThrows(IllegalArgumentException.class,
                () -> LieferantRoute.nachricht("Lieferant_Versandmeldung_Team2", "{\"lieferdatum\":\"2026-12-05\"}"));
    }
}
