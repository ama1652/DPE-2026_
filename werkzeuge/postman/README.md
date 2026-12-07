# Postman-Collection Team 2

> Verantwortlich: Amar

`Team2.postman_collection.json` simuliert die Nachrichten der fremden Systeme (Lieferant, Pflege-App), so wie Prof. Stiehl Postman einsetzt:

| Wie | Folie |
|---|---|
| Prozess starten / Nachricht korrelieren: `POST /engine-rest/message` | Deck 08a, Folie 6 |
| Nachricht eines Backend-Systems per Postman in die JMS-Queue schreiben (ActiveMQ-REST-API, Basic Auth) | Projektvorgaben Pflichtpunkt 4, Deck 09 Folie 19–21 |
| Camel liest die Queue und leitet an den wartenden Prozess weiter | Projektvorgaben Pflichtpunkt 5, Deck 10 Folie 38 |

## Einrichten (einmal, 2 Minuten)

1. Postman öffnen → **Import** → Datei `werkzeuge/postman/Team2.postman_collection.json`.
2. Die Variablen stehen in der Collection (Reiter **Variables**): `engine`, `activemq`, `activemqUser` / `activemqPasswort` (lokal `admin` / `admin`), `businessKey` (`PH-0001:TP-M`).

Laufen müssen: CIB seven (Modelle deployt, z. B. `python3 werkzeuge/pfade/pfad.py einrichten`), MySQL, ActiveMQ, `prozesslogik`, `benachrichtigung` und `integration` (Camel).

## Happy Path (ca. 5 Minuten)

Bestand vorher auf 30 setzen (dann wird bestellt).

| # | Anfrage | Was passiert |
|---|---|---|
| 1 | `1 … / Bestand manuell gemeldet (Start)` | Prozess läuft bis „Bestellung übermitteln“: Bestellung per HTTP-Konnektor in die Queue (T2-14), Camel legt sie als XML bei LF-0001 ab (T2-15). Wartet auf „Bestellantwort empfangen“ |
| 2 | `3 … / Bestellantwort BESTAETIGT` (oder die XML-Variante) | Queue → Camel → `POST /message` (T2-16). Wartet auf „Versandmeldung empfangen“ |
| 3 | `3 … / Versandmeldung` | Wartet auf „Lieferbestätigung empfangen“ |
| 4 | `4 … / Lieferbestätigung RICHTIG` | Ende „Nachversorgung abgeschlossen“ |
| 5 | `5 … / Incidents` | `[]` |

**Ersatz-Pfad:** Bei Schritt 2 `Bestellantwort NICHT_VERFUEGBAR` → das Ersatzprodukt braucht die Zustimmung der Pflegeperson → `Kundenentscheidung FREIGEBEN` → zweite Bestellung (`TP-M-PLUS`, `bestellversuch` 2) → weiter mit Schritt 2.

**Nur Camel testen (ohne Prozess):** Ordner `2 …`: LF-0001 → XML-Datei, LF-0002 → JSON-Datei, unbekannt → `abgelehnt`.

## Team 3 (T2-17, ca. 5 Minuten je Weg)

Team 3 simulieren wir selbst (Stiehl: erst die eigenen Prozesse durchlaufen lassen). Aufträge an Team 3 legt der Stub als Datei in `camel-daten/team3-simulation/` ab, die Antwort schickst du mit Postman.

| Weg | Anfragen der Reihe nach | Erwartet |
|---|---|---|
| Klärung | `1 / Start` → `3 / Bestellantwort BESTAETIGT` → `3 / Versandmeldung` → `4 / Lieferbestätigung FALSCH` → `6 / Klärungsergebnis NACHLIEFERUNG_BESTAETIGT` (oder `NICHT_GEKLAERT`) | Datei `Team2_Team3_Klaerungsauftrag-….json`, Ende „Nachversorgung abgeschlossen“ (bzw. „Lieferung ungeklärt“) |
| Nachfassen | `1 / Start` → `7 / Wartende Frist suchen` → `7 / Frist jetzt ablaufen lassen` → weiter wie im Happy Path ab `3 / Bestellantwort` | Datei `Team2_Team3_Nachfassauftrag-….json`, Instanz wartet wieder auf „Bestellantwort empfangen“ |

Ordner 7 klappt bei jeder Frist (Kundenentscheidung, Bestellantwort, Versandmeldung, Lieferbestätigung, Klärung). Lokal sollte nur eine Instanz laufen.

## Wenn etwas nicht klappt

| Was du siehst | Ursache |
|---|---|
| Queue-Anfrage HTTP 401 | Benutzer/Passwort von ActiveMQ falsch (Variablen `activemqUser`, `activemqPasswort`) |
| Queue-Anfrage HTTP 200, aber der Prozess läuft nicht weiter | Keine Instanz wartet gerade auf diese Nachricht (z. B. Reihenfolge vertauscht). Camel legt die Nachricht in `camel-daten/fehler/` ab, im Log von `integration` steht `HTTP 400` |
| Engine-Anfrage HTTP 400 `Cannot correlate message` | Gleiche Ursache, direkt von der Engine gemeldet |
