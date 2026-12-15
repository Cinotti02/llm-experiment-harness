
# LLM Experiment Harness

## Introduzione

LLM Experiment Harness è un ambiente software sperimentale
sviluppato nell'ambito di una tesi di laurea presso
l'Università degli Studi di Firenze.

Il progetto ha l'obiettivo di supportare l'esecuzione,
il controllo e la valutazione di esperimenti relativi
alla selezione delle risposte generate da Large Language
Models (LLM).

## Obiettivo della ricerca

La ricerca confronta due strategie di selezione delle
risposte a problemi matematici appartenenti al dataset GSM8K:

- **Majority Voting**: selezione basata sulla frequenza
  delle risposte generate.
- **Agent as a Judge**: selezione effettuata da un agente
  basato su LLM tra i candidati disponibili.

Il confronto prevede inoltre una baseline basata sulla
prima risposta candidata.

L'obiettivo è valutare le strategie in termini di
accuratezza, affidabilità e caratteristiche operative,
nel rispetto del protocollo sperimentale.

## Principi progettuali

Il software viene progettato secondo i seguenti principi:

- Modularità.
- Separazione delle responsabilità.
- Riproducibilità degli esperimenti.
- Tracciabilità delle esecuzioni.
- Testabilità dei componenti.
- Indipendenza dal provider LLM.
- Integrità del protocollo sperimentale.

## Tecnologie

| Tecnologia | Versione |
|------------|----------|
| Java | 25 LTS |
| Eclipse Temurin | 25.0.5.1 |
| Apache Maven | 3.9.9 |
| JUnit Jupiter | 5.14.0 |
| Git | 2.48.1 |

## Struttura del progetto

```text
LLM Experiment Harness/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
│       └── java/
├── .gitattributes
├── .gitignore
├── pom.xml
└── README.md
```

La struttura verrà ampliata progressivamente durante
lo sviluppo dei componenti software.

## Requisiti

Per compilare il progetto sono necessari:

- JDK 25.
- Apache Maven 3.9.9 o una versione compatibile.

L'utilizzo di IntelliJ IDEA è consigliato, ma non
obbligatorio.

## Compilazione

Dalla cartella principale del progetto eseguire:

```bash
mvn clean package
```

## Test automatici

Per eseguire i test:

```bash
mvn test
```

Per eseguire il ciclo di build fino alla fase di verifica:

```bash
mvn clean verify
```

## Convenzioni di sviluppo

- Identificatori Java in lingua inglese.
- Commenti e JavaDoc in lingua italiana.
- Documentazione tecnica in lingua italiana.
- Campi dei formati dati in lingua inglese.
- Codifica dei file UTF-8.
- Versionamento del codice tramite Git.

## Stato del progetto

- [x] M0 — Configurazione dell'ambiente di sviluppo
- [x] M1 — Normalizzazione numerica
- [x] M2 — Modelli dati JSON e validazione delle risposte
- [x] M3 - Persistenza locale e prova di ripresa

Il componente di normalizzazione numerica è implementato
e verificato mediante 109 test automatici, tutti superati.

La suite completa contiene 350 test. La prova di ripresa di M3
conserva C3 come invalido e genera soltanto C4 e C5 alla riapertura.

## Documentazione tecnica

- [Specifica della normalizzazione numerica](docs/NUMERIC_NORMALIZATION.md)
- [Contratto JSON preliminare del Solver](docs/SOLVER_JSON_CONTRACT.md)
- [Contratto JSON preliminare del Judge](docs/JUDGE_JSON_CONTRACT.md)
- [Prova di ripresa di M3](docs/M3_RESUME_TEST.md)
- [Roadmap implementativa](ROADMAP.md)

## Autore

Francesco Maria Cinotti

Università degli Studi di Firenze
