# CodeQuest

Un'app in stile "gioco a tappe" per imparare i linguaggi di programmazione, scritta in
Java Swing con grafica disegnata tramite Graphics2D. Non usa librerie esterne.

Linguaggi: HTML, CSS, JavaScript, Java, C++, C#, PHP, Python, Assembly (x86, sintassi NASM).
Ogni corso ha 4 lezioni da 6 esercizi.

## Avvio da VS Code

1. Installa un JDK 11 o successivo (serve il JDK, non solo il runtime).
2. In VS Code installa l'estensione **Extension Pack for Java** (Microsoft).
3. File > Apri cartella, e scegli la cartella `CodeQuest` (quella che contiene `.vscode`).
4. Attendi che il progetto Java sia caricato, poi premi **F5** (Ctrl+F5 per avviare senza debug).

In alternativa, senza estensione ma con `java`, `javac` e `jar` nel PATH:
Terminale > Esegui attività > **Compila ed esegui JAR**.
Ctrl+Shift+B crea solo `CodeQuest.jar`.

Dopo aver modificato una lezione, se vedi ancora il testo vecchio, esegui dalla palette
dei comandi **Java: Clean Java Language Server Workspace**.

## Avvio da terminale

Serve Java 11 o successivo. Prima crea il JAR con `build.bat` su Windows o `./build.sh`
su Linux e macOS, poi:

    java -jar CodeQuest.jar

## Come si gioca

- Le lezioni si sbloccano in ordine.
- Hai 5 vite per lezione; gli esercizi sbagliati tornano in fondo alla coda.
- 10 XP per lezione, 15 se non fai errori. Stelle: 3 senza errori, 2 con 1-2 errori, 1 con più.
- La serie conta i giorni consecutivi con almeno una lezione superata.
- Tastiera: Invio controlla o continua, i tasti 1-4 scelgono la risposta.
- Negli abbinamenti una coppia sbagliata non costa vite.

I progressi sono salvati in `.codequest/progressi.properties` nella tua cartella utente.

## Struttura

    src/codequest/Main.java    avvio
    src/codequest/model/       corsi, caricamento lezioni, partita, progressi
    src/codequest/ui/          schermate e componenti grafici
    res/lezioni/               contenuti, un file di testo per linguaggio

## Aggiungere lezioni

Modifica i file in `res/lezioni` (UTF-8) e ricompila. `@lezione Titolo` apre una lezione.

| Tag         | Righe da usare                                                  |
|-------------|-----------------------------------------------------------------|
| `@scelta`   | `D:` domanda, `+ ` risposta giusta, `- ` risposte sbagliate      |
| `@vf`       | `D:` affermazione, `R: Vero` oppure `R: Falso`                   |
| `@completa` | `D:`, `C:` codice con `___`, `R:` risposta (ripetibile)          |
| `@ordina`   | `D:`, `T:` tessere nell'ordine giusto, `X:` tessere in più       |
| `@abbina`   | `D:`, `P: sinistra <-> destra` (una riga per coppia)             |

`C:` (codice) e `S:` (spiegazione) sono facoltative, salvo `C:` in `@completa`.
Nelle righe `T:` e `X:` le tessere si separano con ` | ` (spazio, barra, spazio).
Negli abbinamenti i testi di destra devono essere tutti diversi.
Il caricamento segnala file e numero di riga in caso di errore di formato.

Per un nuovo linguaggio: crea il file e aggiungi il suo nome a `COURSE_IDS` in `LessonLoader.java`.
