// Verantwortlich: Saifudin Mohammadi
package de.thi.dpe.team2.benachrichtigung;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Map;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * Empfängerseite der Pflege-App (simuliert). Nach Stiehl 07 Folie 37 ("Fall 2") schickt der Prozess Nachrichten an ein
 * fremdes System per Sende-Aufgabe in eine Queue; das Integrationsframework (Camel) liest sie und leitet sie weiter.
 * Queue und Route liegen beim Empfänger (Stiehl 07 Folie 42: "dezentral bei den Empfängersystemen").
 * <p>
 * Ablauf: Sende-Aufgabe / Nachrichten-Endereignis (HTTP-Konnektor, ActiveMQ-REST-API) -> Queue Team2_PflegeApp
 * -> diese Route (JMS) -> Content-Based Router nach "art" -> BenachrichtigungsService -> App-Postfach (MySQL).
 * Fehler: 3 neue Versuche, danach landet die Nachricht in der Queue Team2_PflegeApp_Fehler (nichts geht verloren).
 */
@ApplicationScoped
public class PflegeAppRoute extends RouteBuilder {

    static final String ART_FREIGABE = "FREIGABEANFRAGE";
    static final String ART_LIEFERUNG = "LIEFERBESTAETIGUNG";
    static final String ART_ERGEBNIS = "ERGEBNIS";

    @ConfigProperty(name = "team2.pflegeapp.queue")
    String queue;

    @Inject
    BenachrichtigungsService service;

    @Inject
    ObjectMapper json;

    @Override
    public void configure() {
        errorHandler(deadLetterChannel("activemq:queue:" + queue + "_Fehler")
                .maximumRedeliveries(3).redeliveryDelay(2000).useOriginalMessage()
                .logExhausted(true));

        from("activemq:queue:" + queue).routeId("t2-pflegeapp")
                .log("Pflege-App: Nachricht aus " + queue + " gelesen: ${body}")
                .process(this::alsMap)
                .choice()
                    .when(simple("${header.art} == '" + ART_FREIGABE + "'"))
                        .process(e -> service.freigabeanfrageSenden(variablen(e), text(e, "prozessinstanzId")))
                    .when(simple("${header.art} == '" + ART_LIEFERUNG + "'"))
                        .process(e -> service.lieferbestaetigungAnfordern(variablen(e), text(e, "prozessinstanzId")))
                    .when(simple("${header.art} == '" + ART_ERGEBNIS + "'"))
                        .process(e -> service.ergebnisMitteilen(variablen(e), text(e, "elementId"),
                                text(e, "prozessinstanzId")))
                    .otherwise()
                        .throwException(IllegalArgumentException.class, "Unbekannte Nachrichtenart: ${header.art}")
                .end()
                .log("Pflege-App: ${header.art} für ${header.businessKey} im Postfach gespeichert");
    }

    /** JSON-Text aus der Queue -> Map; "art" und "businessKey" zusätzlich als Header für den Router und das Log. */
    private void alsMap(Exchange e) throws Exception {
        Map<String, Object> v = json.readValue(e.getMessage().getBody(String.class), new TypeReference<>() { });
        e.getMessage().setBody(v);
        e.getMessage().setHeader("art", v.get("art"));
        e.getMessage().setHeader("businessKey", v.get("businessKey"));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> variablen(Exchange e) {
        return e.getMessage().getBody(Map.class);
    }

    private static String text(Exchange e, String name) {
        Object o = variablen(e).get(name);
        return o == null ? null : o.toString();
    }
}
