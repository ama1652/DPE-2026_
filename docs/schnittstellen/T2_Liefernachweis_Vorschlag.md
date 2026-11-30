# Schnittstelle Liefernachweis Team 2 → Team 1 (Vorlage D)

> **Status:** **Vorschlag zur Abstimmung im Integrationskreis.** Nicht einseitig festgelegt. Team 1 muss zustimmen.
> Bis dahin simuliert Team 2 den Empfang (Teamauftrag 2, Kap. 7.1).
>
> Verantwortlich: Saifudin Mohammadi (Team 2). Stand: 30.11.2026.

| Punkt | Vorschlag |
|---|---|
| Name und Version | `T2_Liefernachweis` · Version 0.1 (Vorschlag) |
| Fachlicher Zweck | Team 2 übergibt nach bestätigter Lieferung Bestellbeleg und Liefernachweis mit Pflegehaushalt, Bestellung und Ergebnis an Team 1 (Teamauftrag 2, Kap. 7; Integrationspaket 7.1). Team 1 kann damit z. B. eine Erstattung vorbereiten. |
| Verantwortlich / Nutzer | Team 2 sendet, Team 1 empfängt |
| Auslöser | Hauptprozess `T2_Materialversorgung`, Aufgabe „Liefernachweis übergeben“ (nach „Bestand und Verbrauch fortschreiben“) |
| Technik | Sende-Aufgabe → HTTP-Konnektor → ActiveMQ-Queue **`Team2_Team1_Liefernachweis`** (Stiehl 07 Folie 37 „Fall 2“, 09 Folien 19–21). Team 1 liest die Queue selbst (Route beim Empfänger, 07 Folie 42). |
| Rückantwort | keine (Fall 2). Eine Quittung „Dokument eingegangen“ wäre möglich (Modellerklärung S9), offen. |

## Nachricht (JSON, Ereignisrahmen Integrationspaket 6.5)

```json
{
  "ereignistyp": "Rechnung oder Nachweis uebergeben",
  "quelle": "Team 2 Materialversorgung",
  "schemaVersion": "0.1-Vorschlag",
  "businessKey": "PH-0001:TP-M",
  "prozessinstanzId": "…",
  "elementId": "SA_Nachweis",
  "pflegehaushaltId": "PH-0001",
  "vorgangId": "…",
  "ereignisId": "UUID",
  "zeitpunkt": "2026-12-14T10:00:00.000Z",
  "korrelationsId": "PH-0001:TP-M",
  "nutzdaten": {
    "bestellvorschlag": "{\"produktId\":\"TP-M\",\"stueck\":90,\"preisGesamt\":74.70,…}",
    "bestellung": "…",
    "lieferung": "…",
    "lieferpruefungErgebnis": "Lieferung bestätigt",
    "istBestand": 120
  }
}
```

## Fehler und Wiederholungen

| Fall | Verhalten |
|---|---|
| Queue/ActiveMQ nicht erreichbar | Engine wiederholt das Senden dreimal (`R3/PT10S`), danach Incident im Cockpit |
| Team 1 verarbeitet nicht | bleibt in der Queue liegen, geht nicht verloren |

## Simulation (bis Team 1 übernimmt)

`code/team2/benachrichtigung` → `Team1SimulationRoute` legt jede Nachricht als Datei in `camel-daten/team1-simulation/` ab. Abschalten mit `TEAM1_SIMULATION=false`, am Prozess ändert sich nichts.

## Offen für den Integrationskreis

- Queue-Name, Ereignistyp und Feldnamen bestätigen oder anpassen
- Gemeinsame Kennungen (`pflegehaushaltId`, `vorgangId`) mit Team 1 abgleichen
- Quittung von Team 1 ja/nein
