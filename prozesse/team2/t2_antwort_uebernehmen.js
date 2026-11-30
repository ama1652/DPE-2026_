// Verantwortlich: Saifudin Mohammadi
// Ende-Listener für alle Aufgaben und Nachrichten-Endereignisse mit HTTP-Konnektor
// (eingebunden mit resource="deployment://t2_antwort_uebernehmen.js").
// Wie Stiehl 06 Folien 53-58: Antwort des REST-Dienstes mit Spin lesen und die Felder als Prozessvariablen setzen.
// Der Konnektor legt Statuscode und Antwort in t2Status und t2Antwort ab (outputParameter).
// Bei einem Fehler (Status nicht 2xx) wird eine Ausnahme geworfen: Die Engine wiederholt die Aufgabe (R3/PT10S),
// danach entsteht ein Incident im Cockpit.
var status = execution.getVariable("t2Status");
var text = execution.getVariable("t2Antwort");
execution.removeVariable("t2Status");
execution.removeVariable("t2Antwort");

if (status == null || status < 200 || status >= 300) {
  throw new Error("REST-Dienst antwortet mit HTTP " + status + ": " + text);
}

// Nur JSON-Objekte übernehmen. Die ActiveMQ-REST-API (Nachrichten an die Pflege-App) antwortet mit Text, da gibt es
// nichts zu übernehmen, nur der Status zählt.
if (text != null && String(text).trim().charAt(0) === "{") {
  var antwort = S(text);
  var namen = antwort.fieldNames();
  for (var i = 0; i < namen.size(); i++) {
    var name = namen.get(i);
    var feld = antwort.prop(name);
    if (feld.isNull()) {
      execution.setVariable(name, null);
    } else if (feld.isBoolean()) {
      execution.setVariable(name, feld.boolValue());
    } else if (feld.isNumber()) {
      execution.setVariable(name, feld.numberValue());
    } else if (feld.isString()) {
      execution.setVariable(name, feld.stringValue());
    } else {
      // Objekte und Listen als JSON-Text, z. B. für spätere Erweiterungen
      execution.setVariable(name, feld.toString());
    }
  }
}
