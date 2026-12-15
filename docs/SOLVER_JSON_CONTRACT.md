# Contratto JSON del Solver

Specifica preliminare confermata in M2.4. Il pilot fornirà le evidenze
per eventuali modifiche prima del congelamento del protocollo.

## Formato

L'output deve contenere un solo oggetto JSON completo. Sono ammessi gli
spazi bianchi previsti da JSON prima e dopo l'oggetto. Blocchi Markdown,
testo esterno e valori JSON aggiuntivi causano il rifiuto.

L'oggetto deve contenere esattamente i campi `answer` e `explanation`,
ciascuno presente una sola volta. Entrambi devono essere stringhe JSON
e avere un valore diverso da `null`.

```json
{
  "answer": "24/2",
  "explanation": "Dividing 24 equally between two groups gives 12 per group."
}
```

## Validazione

| Livello | Regola |
|---|---|
| Parsing | Verificare che l'intero output sia un singolo valore JSON sintatticamente valido. |
| Struttura | Verificare che il valore sia un oggetto e rifiutare campi mancanti, sconosciuti o duplicati, valori `null` e tipi diversi da stringa. |
| Contenuto | Passare `answer` a `NumericNormalizer` e verificare che `explanation.isBlank()` restituisca `false`. |

La stringa `"24/2"` si normalizza a `12/1`. Il numero JSON `12` fallisce
la verifica del tipo. La stringa `"12 kg"` fallisce la normalizzazione.
La correttezza matematica della risposta è determinata dal valutatore.

Il prompt richiede una spiegazione breve. La validazione verifica la
presenza di testo e conserva integralmente la stringa decodificata,
inclusi spazi e ritorni a capo. La versione preliminare lascia libera
la lunghezza. Durante il pilot verranno esaminati lunghezza, consumo
di token e verbosità per valutare eventuali vincoli prima del
congelamento del protocollo.

Si conserva sempre l'output grezzo, anche in caso di rifiuto, e si
registra il livello di errore. La validazione applica il contratto
all'output ricevuto, senza correzioni automatiche.
