// Verantwortlich: Saifudin Mohammadi
package de.thi.dpe.team2.benachrichtigung;

import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.builder.RouteBuilder;
import org.eclipse.microprofile.config.inject.ConfigProperty;

/**
 * SIMULATION von Team 1 (Verwaltung und Erstattung) - klar gekennzeichnet und austauschbar (Teamauftrag 2, Kap. 7.1).
 * <p>
 * Der Prozess übergibt Bestellbeleg und Liefernachweis per Sende-Aufgabe in die Queue Team2_Team1_Liefernachweis
 * (Stiehl 07 Folie 37 "Fall 2"). Solange Team 1 die Queue noch nicht selbst liest, legt diese Route jede Nachricht
 * als JSON-Datei ab ("Team 1 hat es erhalten"). Sobald Team 1 übernimmt, wird nur diese Route abgeschaltet
 * (team2.team1-simulation.aktiv=false), am Prozess ändert sich nichts.
 * <p>
 * Queue-Name und Inhalt sind ein Vorschlag zur Abstimmung mit Team 1 (docs/schnittstellen/T2_Liefernachweis_Vorschlag.md).
 */
@ApplicationScoped
public class Team1SimulationRoute extends RouteBuilder {

    @ConfigProperty(name = "team2.team1.queue")
    String queue;
    @ConfigProperty(name = "team2.team1-simulation.aktiv")
    boolean aktiv;
    @ConfigProperty(name = "team2.team1-simulation.ordner")
    String ordner;

    @Override
    public void configure() {
        if (!aktiv) {
            return;
        }
        from("activemq:queue:" + queue).routeId("t2-team1-simulation")
                .log("SIMULATION Team 1: Liefernachweis aus " + queue + " erhalten: ${body}")
                .to("file:" + ordner + "?fileName=liefernachweis-${date:now:yyyyMMdd-HHmmss-SSS}.json")
                .log("SIMULATION Team 1: abgelegt in ${header.CamelFileNameProduced}");
    }
}
