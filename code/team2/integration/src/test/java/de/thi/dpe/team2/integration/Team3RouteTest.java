// Verantwortlich: Amar
package de.thi.dpe.team2.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class Team3RouteTest {

    @Test
    void klaerungsergebnisWirdZuMessageBody() throws Exception {
        String body = LieferantRoute.nachricht(Team3Route.ERGEBNIS,
                "{\"businessKey\":\"PH-0001:TP-M\",\"klaerungsergebnis\":\"NACHLIEFERUNG_BESTAETIGT\"}");
        assertEquals("{\"messageName\":\"Team3_Klaerungsergebnis_Team2\",\"businessKey\":\"PH-0001:TP-M\","
                + "\"processVariables\":{\"klaerungsergebnis\":{\"value\":\"NACHLIEFERUNG_BESTAETIGT\",\"type\":\"String\"}},"
                + "\"resultEnabled\":true}", body);
    }
}
