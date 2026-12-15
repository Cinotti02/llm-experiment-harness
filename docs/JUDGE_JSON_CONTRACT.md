# Contratto JSON del Judge

Specifica preliminare confermata in M2.5. Il pilot fornirà le evidenze
per eventuali modifiche prima del congelamento del protocollo.

## Formato

### Input

L'oggetto contiene `question`, il testo originale del quesito, e
`candidates`, la lista dei candidati validi dello stesso pool usato dal
Majority Voting. Ogni elemento contiene tre stringhe:

- `id` è un identificatore neutro, univoco nella singola presentazione.
- `answer` contiene la rappresentazione canonica del valore razionale.
- `explanation` contiene la spiegazione integrale del candidato.

Gli identificatori neutri sono assegnati dopo la randomizzazione della
lista, così da celare l'ordine originale di generazione. I candidati
numericamente equivalenti conservano ciascuno la propria voce e il proprio
ID. L'ordine di presentazione e la mappa tra ID neutri e ID interni sono
registrati dal programma.

Al Judge sono trasmessi soltanto il quesito e i campi indicati. Il risultato
del Majority Voting, gli identificatori interni, la risposta ufficiale e i
metadati che potrebbero condizionare la selezione restano esclusi dall'input.
Se il pool è privo di candidati validi, la chiamata è saltata e il motivo è
registrato.

```json
{
  "question": "What is 6 + 6?",
  "candidates": [
    {"id": "A", "answer": "12/1", "explanation": "Adding the two sixes gives 12."},
    {"id": "B", "answer": "12/1", "explanation": "Twice six equals 12."}
  ]
}
```

### Output

L'output deve contenere un solo oggetto JSON completo. Sono ammessi gli
spazi bianchi previsti da JSON prima e dopo l'oggetto. Blocchi Markdown,
testo esterno e valori JSON aggiuntivi causano il rifiuto.

L'oggetto deve contenere esattamente i campi `selected_id` e
`justification`, ciascuno presente una sola volta. Entrambi devono essere
stringhe JSON e avere un valore diverso da `null`.

```json
{
  "selected_id": "B",
  "justification": "The candidate correctly identifies the sum as twice six."
}
```

## Validazione

| Livello | Regola |
|---|---|
| Parsing | Verificare che l'intero output sia un singolo valore JSON sintatticamente valido. |
| Struttura | Verificare che il valore sia un oggetto e rifiutare campi mancanti, sconosciuti o duplicati, valori `null` e tipi diversi da stringa. |
| Contenuto | Verificare che `selected_id` corrisponda esattamente a un ID presentato nella stessa chiamata e che `justification.isBlank()` restituisca `false`. |

Il confronto degli identificatori avviene sulla stringa decodificata
dal JSON. Se è stato presentato `B`, valori come `b` o ` B ` sono rifiutati.
Quando l'ID è valido, il programma recupera il valore canonico direttamente
dal candidato associato, senza ripetere la normalizzazione.

Il prompt richiede una motivazione breve. La validazione verifica la
presenza di testo e conserva integralmente la stringa decodificata,
inclusi spazi e ritorni a capo. La versione preliminare lascia libera la
lunghezza.

Si conserva sempre l'output grezzo, quando disponibile, e si registra il
livello degli errori di validazione. Un output invalido comporta un
fallimento del Judge con punteggio zero, senza correzioni automatiche,
retry semantici o fallback al Majority Voting.
