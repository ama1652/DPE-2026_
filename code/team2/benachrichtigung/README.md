# Team 2 – Pflege-App-Simulation: Benachrichtigungen (Story T2-11, Umbau T2-28)

> Verantwortlich: Saifudin Mohammadi.
>
> **Status:** Umbau von External Task auf Queue + Camel (T2-28). Gebaut, noch nicht gegen eine laufende Engine und ActiveMQ getestet.

## Weg einer Nachricht (Stiehl 07 Folie 37 „Fall 2“, 09 Folien 19–21 und 44–46)

Sende-Aufgabe bzw. Nachrichten-Endereignis im BPMN → **HTTP-Konnektor** POST an die ActiveMQ-REST-API → Queue **`Team2_PflegeApp`** → **Camel-Route** `PflegeAppRoute` (JMS) → Content-Based Router nach `art` → `BenachrichtigungsService` → simuliertes **Postfach der Pflege-App** (Tabelle `t2_app_postfach`, `simulation = true`).

Die Route liegt beim Empfänger (Stiehl 07 Folie 42: Queues und Routen dezentral bei den Empfängersystemen). Die Pflege-App ist ein fremdes System, deshalb Sende-Aufgabe + Queue statt direktem REST-Aufruf.

| `art` | Im Modell | Nachricht |
|---|---|---|
| `FREIGABEANFRAGE` | Kundenentscheidung → „Freigabeanfrage senden“ | Handlung, Grund, Folgen, Gültigkeit, Antwortmöglichkeiten |
| `LIEFERBESTAETIGUNG` | Lieferprüfung → „Lieferbestätigung anfordern“ | Bitte um Bestätigung: richtig, teilweise, falsch, nicht geliefert |
| `ERGEBNIS` | Hauptprozess → „Ergebnis mitteilen“ **und alle 5 Abbruch-Enden** | Ergebnis, Grund und bei Abbruch das **Reichweitenrisiko** („Vorrat reicht noch ca. X Tage“) |

Bei `ERGEBNIS` wird zusätzlich der **Vorgangszustand** fortgeschrieben (Tabelle `t2_vorgang_status`). Welches Ende erreicht wurde, steht in `elementId` (`End_Aufgeschoben` → „Bestellung aufgeschoben“ usw.).

**Fehler:**
- ActiveMQ nicht erreichbar → die Engine wiederholt das Senden dreimal (`R3/PT10S`), danach Incident im Cockpit.
- Verarbeitung in der Route schlägt fehl → 3 neue Versuche, danach liegt die Nachricht in **`Team2_PflegeApp_Fehler`**.

## Aufbau (Panache im Repository-Stil)
| Klasse | Aufgabe |
|---|---|
| `PflegeAppRoute` | Camel: Queue lesen, JSON → Map, Router nach `art`, Fehler-Queue |
| `VorgangResource` | REST `POST /vorgang/klaerungsfall-uebergeben` für die Service-Aufgabe „Klärungsfall übergeben“ (Lieferprüfung, HTTP-Konnektor): Zustand „Übergeben“ mit Grund |
| `Team1SimulationRoute` | **Simulation Team 1:** liest `Team2_Team1_Liefernachweis` und legt jede Nachricht als Datei in `camel-daten/team1-simulation/` ab (abschaltbar mit `TEAM1_SIMULATION=false`) |
| `BenachrichtigungsService` | Texte bauen, Postfach speichern, Vorgangszustand fortschreiben (`@Transactional`) |
| `AppNachricht` + `AppPostfachRepository` | simuliertes App-Postfach |
| `VorgangStatus` + `VorgangStatusRepository` | gemeinsamer Vorgangszustand (Integrationspaket 6.3) |

**Zugangsdaten ActiveMQ:** nur über Umgebungsvariablen `ACTIVEMQ_USER` / `ACTIVEMQ_PASSWORD` – hier für Camel und dort, wo CIB seven läuft (für den Konnektor im BPMN).

## Starten
```bash
export DB_URL=jdbc:mysql://localhost:3306/team2 DB_USER=team2 DB_PASSWORD=<lokal>
export ACTIVEMQ_USER=admin ACTIVEMQ_PASSWORD=<lokal>
cd code/team2/benachrichtigung
mvn quarkus:dev
```
Zugangsdaten nur über Umgebungsvariablen, nie ins Repo.

## Offen / abstimmen
- **Mohammed (T2-02):** Modul in die gemeinsame Struktur (`worker`) übernehmen.
- **Erion (T2-03):** Tabellen `t2_app_postfach` und `t2_vorgang_status` mit dem gemeinsamen Datenmodell abgleichen.
- **Mohammed (T2-07):** Für das Reichweitenrisiko braucht der Worker `istBestand` und `verbrauchProTag` als Prozessvariablen. Die setzt „Verbrauch und Reichweite berechnen“ ohnehin für die DMN.
- Client: `org.camunda.bpm:camunda-external-task-client` 7.22 spricht die REST-API von CIB seven. Falls CIB seven einen eigenen Client vorschreibt, nur die Abhängigkeit tauschen.
