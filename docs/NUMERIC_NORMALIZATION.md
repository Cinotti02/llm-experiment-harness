
# Specifica della normalizzazione numerica

**Versione:** 0.1.0  
**Stato:** implementata e verificata mediante test unitari  
**Milestone:** M1  
**Ultimo aggiornamento:** 2026-12-09

## 1. Obiettivo

Il componente di normalizzazione numerica converte
rappresentazioni numeriche testuali in numeri razionali
canonici, garantendo una conversione esatta e deterministica.

La normalizzazione consente di confrontare rappresentazioni
testuali differenti dello stesso valore matematico.

Ad esempio:

- `12`
- `12.0`
- `24/2`

sono tutte rappresentazioni dello stesso numero razionale `12/1`.

Le regole di normalizzazione devono essere applicate sia alle
risposte candidate generate dai modelli linguistici sia ai
valori di riferimento estratti dal dataset GSM8K.

## 2. Rappresentazione canonica

Un numero razionale è rappresentato mediante una coppia
di interi a precisione arbitraria:

    (n, d)

dove:

- `n` rappresenta il numeratore;
- `d` rappresenta il denominatore;
- `d > 0`;
- `gcd(|n|, d) = 1`.

Lo zero è rappresentato esclusivamente come `0/1`.

L'implementazione utilizza `java.math.BigInteger` per
evitare le limitazioni dei tipi numerici primitivi.

La rappresentazione testuale canonica è:

    n/d

Due numeri razionali sono equivalenti se presentano
lo stesso numeratore e lo stesso denominatore canonici.

## 3. Grammatica numerica

La grammatica è indipendente dalle impostazioni locali
del sistema operativo.

Sono ammesse esclusivamente le categorie definite
nelle sezioni seguenti.

Le espressioni regolari riportate sono applicate
all'intera stringa, dopo la rimozione degli spazi esterni.

### 3.1 Numeri interi

Espressione regolare:

```regex
[+-]?[0-9]+
```

Sono ammessi:

- segno positivo o negativo opzionale;
- una o più cifre ASCII;
- eventuali zeri iniziali.

Esempi: `12`, `+12`, `-12`, `0012`.

### 3.2 Numeri decimali finiti

Espressione regolare:

```regex
[+-]?(?:[0-9]+\.[0-9]+|\.[0-9]+)
```

Il separatore decimale è esclusivamente il punto.

La parte intera può essere omessa, mentre la parte
frazionaria deve contenere almeno una cifra.

Esempi: `12.0`, `0.75`, `.5`, `-0.125`.

### 3.3 Frazioni semplici

Espressione regolare:

```regex
[+-]?[0-9]+[ \t]*/[ \t]*[+-]?[0-9]+
```

Il numeratore e il denominatore devono essere interi.

Sono ammessi:

- segni opzionali per entrambi gli operandi;
- spazi ASCII e tabulazioni intorno alla barra.

Il denominatore deve essere diverso da zero.

Esempi: `24/2`, `-6/8`, `6/-8`, `12 / 2`.

### 3.4 Separatori delle migliaia

Espressione regolare:

```regex
[+-]?[1-9][0-9]{0,2}(?:,[0-9]{3})+(?:\.[0-9]+)?
```

È adottata la convenzione anglosassone:

- virgola come separatore delle migliaia;
- punto come separatore decimale;
- gruppi successivi di esattamente tre cifre;
- primo gruppo composto da una a tre cifre,
  senza zero iniziale.

I separatori delle migliaia sono rimossi soltanto
dopo la verifica della correttezza del formato.

Esempi: `1,000`, `12,345`, `1,234.50`.

I separatori delle migliaia non sono ammessi
all'interno delle frazioni semplici.

### 3.5 Gestione degli spazi

Gli spazi esterni sono rimossi mediante `String.strip()`.

La definizione di spazio esterno segue pertanto
la semantica di `Character.isWhitespace()` di Java.

Gli spazi interni non sono ammessi, ad eccezione
degli spazi ASCII e delle tabulazioni intorno
alla barra delle frazioni semplici.

### 3.6 Formati non supportati

Sono rifiutati tutti i formati non previsti
esplicitamente dalla grammatica, tra cui:

- notazione scientifica;
- espressioni matematiche;
- percentuali;
- unità di misura;
- simboli monetari;
- numeri misti;
- frazioni con operandi decimali;
- risposte multiple;
- separatori delle migliaia non conformi;
- virgola come separatore decimale;
- valori non finiti;
- segni numerici Unicode alternativi;
- cifre non ASCII;
- decimali privi della parte frazionaria.

Il normalizzatore non tenta di correggere,
interpretare o estrarre numeri da input non conformi.

## 4. Procedura di normalizzazione

La procedura è articolata nei seguenti passaggi:

1. Verifica che l'input non sia `null`.
2. Rimozione degli spazi esterni.
3. Verifica che la stringa non sia vuota.
4. Riconoscimento della grammatica numerica.
5. Conversione esatta in una coppia di interi.
6. Verifica della validità del denominatore.
7. Trasferimento dell'eventuale segno negativo
   del denominatore al numeratore.
8. Riduzione della frazione ai minimi termini.
9. Restituzione dell'esito della normalizzazione.

### 4.1 Conversione degli interi

Un numero intero `n` viene rappresentato come:

    n/1

### 4.2 Conversione dei decimali

I numeri decimali sono convertiti mediante
`java.math.BigDecimal`.

Dato un valore decimale con valore non scalato `u`
e scala `s`, il razionale corrispondente è:

    u / 10^s

Ad esempio:

    12.375 = 12375/1000 = 99/8

Non vengono utilizzati tipi numerici a virgola
mobile binaria (`float` o `double`).

### 4.3 Conversione delle frazioni

Il numeratore e il denominatore sono convertiti
direttamente in oggetti `BigInteger`.

La riduzione ai minimi termini è effettuata mediante
il massimo comune divisore.

### 4.4 Conversione dei numeri con separatori

Dopo la validazione della grammatica, le virgole
sono rimosse e il valore risultante viene trattato
come un intero o un decimale finito.

## 5. Esito della normalizzazione

Ogni tentativo restituisce un `NormalizationResult`.

Sono previsti due esiti mutuamente esclusivi:

- `Success`: contiene un `RationalNumber` valido;
- `Failure`: contiene un `NormalizationError`.

L'implementazione utilizza una sealed interface
con due record, impedendo la rappresentazione
simultanea di un successo e di un fallimento.

I valori contenuti nei due esiti non possono essere null.

## 6. Classificazione degli errori

| Codice | Descrizione |
|---|---|
| `NULL_INPUT` | Input assente |
| `EMPTY_INPUT` | Input vuoto dopo la rimozione degli spazi esterni |
| `INVALID_FORMAT` | Input non conforme alla grammatica |
| `ZERO_DENOMINATOR` | Frazione con denominatore uguale a zero |

Gli errori di normalizzazione rappresentano esiti
previsti della validazione numerica.

Eventuali errori interni del software non vengono
automaticamente riclassificati come input non validi.

La conservazione della rappresentazione originale
sarà responsabilità del componente che gestisce
le risposte candidate.

## 7. Tabella di normalizzazione

### 7.1 Rappresentazioni valide

| Input | Esito | Valore canonico |
|---|---|---|
| `12` | Success | `12/1` |
| `12.0` | Success | `12/1` |
| `24/2` | Success | `12/1` |
| `+12` | Success | `12/1` |
| `0012` | Success | `12/1` |
| `-12` | Success | `-12/1` |
| `0.75` | Success | `3/4` |
| `.5` | Success | `1/2` |
| `-0.125` | Success | `-1/8` |
| `12.375` | Success | `99/8` |
| `-6/8` | Success | `-3/4` |
| `6/-8` | Success | `-3/4` |
| `-6/-8` | Success | `3/4` |
| `12 / 2` | Success | `6/1` |
| `0.000` | Success | `0/1` |
| `0/-5` | Success | `0/1` |
| `2/3` | Success | `2/3` |
| `1,000` | Success | `1000/1` |
| `1,234.50` | Success | `2469/2` |
| `-1,000.25` | Success | `-4001/4` |

### 7.2 Rappresentazioni non valide

| Input | Esito | Codice di errore |
|---|---|---|
| `null` (riferimento Java) | Failure | `NULL_INPUT` |
| Stringa vuota | Failure | `EMPTY_INPUT` |
| Solo spazi | Failure | `EMPTY_INPUT` |
| `5/0` | Failure | `ZERO_DENOMINATOR` |
| `0/0` | Failure | `ZERO_DENOMINATOR` |
| `12 kg` | Failure | `INVALID_FORMAT` |
| `$12` | Failure | `INVALID_FORMAT` |
| `12%` | Failure | `INVALID_FORMAT` |
| `2+3` | Failure | `INVALID_FORMAT` |
| `12 or 13` | Failure | `INVALID_FORMAT` |
| `1,2` | Failure | `INVALID_FORMAT` |
| `1.234,56` | Failure | `INVALID_FORMAT` |
| `1e3` | Failure | `INVALID_FORMAT` |
| `1 1/2` | Failure | `INVALID_FORMAT` |
| `1.5/2` | Failure | `INVALID_FORMAT` |
| `1,000/2` | Failure | `INVALID_FORMAT` |
| `NaN` | Failure | `INVALID_FORMAT` |
| `Infinity` | Failure | `INVALID_FORMAT` |
| `12.` | Failure | `INVALID_FORMAT` |
| `1 000` | Failure | `INVALID_FORMAT` |
| `Answer: 12` | Failure | `INVALID_FORMAT` |

## 8. Implementazione

Il componente è contenuto nel package:

    it.unifi.tesi.cinotti.harness.normalization

| Tipo | Responsabilità |
|---|---|
| `RationalNumber` | Rappresentazione razionale canonica |
| `NormalizationError` | Classificazione degli errori |
| `NormalizationResult` | Rappresentazione dell'esito |
| `NumericNormalizer` | Validazione e conversione numerica |

Il componente non introduce dipendenze esterne
per la normalizzazione numerica.

È indipendente dal dataset, dal provider LLM,
dalle procedure di selezione e dalla persistenza.

## 9. Verifica mediante test unitari

La suite di test è implementata mediante JUnit 5.

| Classe di test | Esecuzioni previste |
|---|---:|
| `RationalNumberTest` | 14 |
| `NumericNormalizerTest` | 87 |
| `NormalizationResultTest` | 8 |
| **Totale** | **109** |

Comando di verifica:

```shell
mvn clean verify
```

Risultato osservato il 9 dicembre 2026:

```text
Tests run: 109, Failures: 0, Errors: 0, Skipped: 0
```

La suite verifica:

- riduzione ai minimi termini;
- gestione dei segni;
- rappresentazione canonica dello zero;
- precisione numerica;
- equivalenza matematica;
- coerenza di uguaglianza e hash code;
- riconoscimento dei formati validi;
- rifiuto dei formati non conformi;
- classificazione degli errori;
- determinismo;
- invarianti degli esiti di normalizzazione.

Il superamento dei test non costituisce una misura
percentuale della copertura del codice.

## 10. Rilevanza sperimentale

La normalizzazione permette di raggruppare risposte
matematicamente equivalenti durante il Majority Voting.

La stessa rappresentazione canonica sarà utilizzata
per il confronto con il valore di riferimento.

Una risposta non conforme alla grammatica non viene
reinterpretata né corretta automaticamente.

La procedura contribuisce alla riproducibilità
dell'esperimento e riduce la dipendenza da scelte
interpretative effettuate durante la valutazione.

## 11. Limiti e verifiche successive

La compatibilità della grammatica con tutti i valori
di riferimento del dataset GSM8K non è ancora stata
verificata.

L'implementazione attuale non impone un limite
esplicito alla lunghezza delle stringhe numeriche.

Le regole adottate dovranno essere consolidate
prima dell'esperimento definitivo.

Eventuali modifiche alla grammatica dovranno essere:

- motivate;
- documentate;
- accompagnate da nuovi test;
- tracciate mediante il sistema di versionamento.

La grammatica definitiva dovrà essere stabilita
prima della raccolta dei risultati sperimentali finali.
