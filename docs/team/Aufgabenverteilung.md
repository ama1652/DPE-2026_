# Team 2 – Aufgabenverteilung (Vorlage A „Teamrollen“)

> **Stand:** 01.12.2026 (Sprint 2 verteilt) · **Nächster Meilenstein:** 14.12.2026 (Happy Path Ende zu Ende)

## Warum so verteilt (Vorgaben von Stiehl)
- **Prüfungsamt:** Jedes Teammitglied verantwortet einen **eigenen, substanziellen Code-Anteil**. Der **gesamte Code** wird aufgeteilt. Wer welchen Code verantwortet, steht **als Kommentar im Code** (Projektvorgaben A).
- **Abnahme:** Jede Person muss **alle** Teile erklären können, auch die der anderen. Projekt und mündliche Abnahme zählen je etwa 50 %.
- **Pflicht-Technik:** BPMN, Persistenz (JPA/MySQL), Services (REST/SOAP, Quarkus), Messaging (ActiveMQ/JMS), Integration mit Transformation (Camel, CBR, XML↔JSON), Eventing (Esper). Gefordert ist ein **vertikaler Durchstich**.
- **Empfohlene Rollen** (Handbuch 9.1, Integrationspaket 3.3): Prozess und Fachlichkeit · Technische Umsetzung · Integration · Test und Dokumentation.
- **Team 2 stellt laut Teamauftrag 2.2 gemeinsame Funktionen für alle Teams bereit:** Kundenfreigabe, Benachrichtigung, Berechtigungsgrenzen.

## Bisher erledigt (Sprint 1 und Umbau)
| Person | Erledigt |
|---|---|
| Saifudin | Repo und Projektstruktur, komplettes BPMN-Modell (5 Dateien) erstellt und alle Verbesserungen nach Stiehls Feedback umgesetzt (3 Runden), DMN überarbeitet (erste Fassung Mohammed), Testdaten, Schnittstelle Kundenentscheidung, Prozesslogik und Benachrichtigung, Endzustand- und DMN-Test, Deploy auf CIB seven, Startanleitung; **Umbau auf Stiehls Muster** (T2-28: PR #38, #39, #41), Liefernachweis an Team 1 (T2-29, PR #40), echter Lauf auf CIB seven + ActiveMQ + DB (30.11.) |
| Amar | Bestellung in die Queue (T2-14, PR #35, auf Konnektor umgestellt PR #42), Camel CBR + XML↔JSON (T2-15, PR #36), Pfad-Prüfung `pfad.py`, Layout-Skript, Abgleich der 11 Punkte, Hinweis auf Stiehls Muster (30.11.) |
| Erion | Persistenz (T2-03) und Bestandsmeldung `POST /bestand` (T2-04, PR #37), Verbesserungen nach Stiehls 11 Punkten mit erarbeitet und abgeglichen |
| Mohammed | erste Fassung der DMN, Abgleich der 11 Punkte |

## Verteilung Sprint 2
Die Stories mit Akzeptanzkriterien stehen im **[Backlog](Backlog.md)** und als GitHub Issues (Meilenstein „Sprint 2“).

| Person | Rolle | Code-Paket (eigener Anteil) | Stories Sprint 2 | Punkte S1+S2 |
|---|---|---|---|---|
| **Saifudin** | Prozess und Fachlichkeit, Integrationskreis | BPMN und DMN (Generator), Prozesslogik (REST), Benachrichtigung (Camel-Route Pflege-App, Team-1-Simulation), Tests | T2-22, 28, 29, 30, 31, 32 | 38 |
| **Amar** | Integration | Camel, ActiveMQ, Lieferant-Simulation (Rückweg JMS → Camel → Prozess), Team-3-Stub, Fehlerbehandlung | T2-16, 17, 25 (+ 28 Bestellung) | 28 |
| **Erion** | Technische Umsetzung | Persistenz, REST, Pflege-App-Antworten über Queue + Camel, bedingter Start, Datenmodell | T2-05, 12, 35, 36, 37 | 23 |
| **Mohammed** | Eventing | Modul `eventing` (Esper), Fristen-DMN, Startskript | T2-18, 33, 34 | 11 |

**BPMN – wer steht wo:** Modell erstellt und alle Verbesserungen umgesetzt: Saifudin. Mitgewirkt: Erion (Verbesserungen nach Stiehls 11 Punkten mit erarbeitet und abgeglichen), Amar (Abgleich der 11 Punkte, Pfad-Prüfung, Bestellung per Konnektor), Mohammed (Abgleich der 11 Punkte). Ab Sprint 2 setzen Amar (Bestellung, Lieferant, Team 3) und Erion (bedingter Start, App-Antworten) ihre Teile im Modell selbst um, über den Generator.

**Sicherung Esper:** erste Regel bis 07.12. im Repo, sonst geht T2-18 zurück an Amar (Pflichtpunkt).

**Vertretungen:** Amar ↔ Erion (beide arbeiten an den Nachrichten zur Engine), Saifudin: Vertretung offen.

## Gemeinsame Aufgaben (alle)
- **Code-Kommentar** in jeder Datei: `// Verantwortlich: <Name>`.
- **Jede Person erklärt den anderen ihren Teil** (je 15 Minuten im Teamtermin). Alle lesen `prozesse/team2/MODELL_ERKLAERUNG.md` und können das Modell erklären.
- **Pitch** (15 Minuten, letzter Vorlesungstag), 1 Teil pro Person:
  - Problem: Saifudin
  - Lösung: Erion
  - Wow-Moment (Live-Demo): Amar + Mohammed
  - Geschäftsmodell und Zukunft: Mohammed
- **Wochenstatus** (Vorlage B): reihum. Wer dran ist, schreibt ihn nach dem Teamtermin ins Repo.

## Zeitplan
Sprint 1 (17.11.–30.11.) und Sprint 2 (01.12.–14.12., Meilenstein 2: Happy Path Ende zu Ende) stehen mit allen Stories im [Backlog](Backlog.md). Sprint 3 bis zur Abgabe: Ausnahmewege, Probelauf mit Team 1/3, Pitch, Abgabe von Code und Datenbankabzug.

## Interne Arbeitsweise
| Punkt | Vereinbarung |
|---|---|
| Teamtermin | 1× pro Woche, 30 Minuten (Tag festlegen) |
| Aufgabenbrett | [GitHub Issues](https://github.com/mohammadisaifuddin187-dev/DPE-2026_/issues) (T2-01–27 = #1–#27, ab T2-28 siehe Backlog), Filter über Labels `wer: …` und Meilensteine `Sprint 1–3` |
| Entscheidungen | `docs/entscheidungen/README.md` (Vorlage C) |
| Integrationskreis | Saifudin (Mohammed schreibt Protokoll) |
| Code-Änderungen | über Branch + Pull Request, eine zweite Person schaut drüber |
