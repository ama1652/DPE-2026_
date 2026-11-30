// Verantwortlich: Saifudin Mohammadi
package de.thi.dpe.team2.benachrichtigung;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.jboss.logging.Logger;

/**
 * REST-Dienst für den Vorgangszustand. Die Service-Aufgabe "Klärungsfall übergeben" (Teilprozess Lieferprüfung)
 * ruft ihn direkt über den HTTP-Konnektor auf (Stiehl 07 Folie 36 "Fall 1": eigene Logik, eigene Daten).
 * <p>
 * Testen ohne Engine: POST http://localhost:8091/vorgang/klaerungsfall-uebergeben
 * mit {"businessKey":"PH-0001:TP-M","lieferbefund":"FALSCH","klaerungsergebnis":"NICHT_GEKLAERT"}.
 */
@Path("/vorgang")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class VorgangResource {

    private static final Logger LOG = Logger.getLogger(VorgangResource.class);

    @Inject
    BenachrichtigungsService service;

    @POST
    @Path("/klaerungsfall-uebergeben")
    public Map<String, Object> klaerungsfallUebergeben(Map<String, Object> variablen) {
        Map<String, Object> aus = service.klaerungsfallUebergeben(variablen);
        LOG.infof("klaerungsfall-uebergeben (%s): %s", variablen.get("businessKey"), aus);
        return aus;
    }
}
