# M3 - Prova di persistenza e ripresa

La prova usa cinque risposte simulate del Solver per un solo problema e una
sola ripetizione. I file vengono scritti in una directory temporanea. Tutte le
fasi del test si svolgono nello stesso processo Maven.

## Procedura verificata

1. Il runner genera e salva C1, C2 e C3. La prima esecuzione termina dopo il
   salvataggio completo di C3 e lascia tre file JSON.
2. Una nuova istanza riapre la stessa directory. Il lettore recupera C3 e le
   posizioni di C4 e C5 risultano assenti.
3. Il runner riparte e il generatore riceve esattamente le posizioni `[4, 5]`.
   Alla fine sono presenti cinque file JSON.
4. Una terza esecuzione sulla prova completa genera zero candidati.

## Risultati

| Candidato | Risposta simulata | Risultato osservato |
|---|---|---|
| C3 | `12 kg` | Già presente alla riapertura. Il record conserva `invalid_output`, il JSON grezzo e la causa `INVALID_FORMAT`. Il record riletto dopo la ripresa è uguale a quello riletto prima. |
| C4 | `12.0` | Generato alla ripresa e salvato con risposta canonica `12/1`. |
| C5 | `15` | Generato alla ripresa e salvato con risposta canonica `15/1`. |

Il test registra le richieste al generatore. La prima esecuzione ha richiesto
`[1, 2, 3]`, la seconda `[4, 5]`. La prova riguarda una ripresa dopo un
salvataggio concluso. Anche il blocco della generazione in presenza di un
record corrotto è coperto da un test del runner.

## Riproduzione

- Prova M3: `mvn -o -B -Dtest=TrialCandidateRunnerTest test`
- Suite completa: `mvn -o -B clean verify`

La suite del runner contiene 4 casi. La build completa ha superato 350 test,
con zero fallimenti, errori o test saltati.

[Codice della prova](../src/test/java/it/unifi/tesi/cinotti/harness/experiment/TrialCandidateRunnerTest.java)
