# Case-Based-Reasoning-GUI

## English

Case-Based-Reasoning-GUI is a JavaFX desktop application developed as a thesis project.

The goal of the project was to design and develop a graphical environment for configuring and running experiments on Case-Based Reasoning systems.

The application provides a user-friendly interface built around an existing CBR engine, allowing users to load datasets and configuration files, define feature roles, configure retrieval and inference strategies, execute experiments, visualize results, and run validation procedures.

The project was developed with the objective of making an existing command-line / engine-based workflow easier to use, inspect, and configure through a graphical interface.

### Main Features

- Graphical interface for a Case-Based Reasoning engine
- Dataset and configuration file loading
- DataPack generation and management
- Feature role configuration
- Support for description, solution, and excluded features
- Metadata-driven feature validation
- Retrieval strategy selection and configuration
- Inference strategy selection and configuration
- Experiment execution on new cases
- Dynamic input generation for new case features
- Visualization of retrieved cases
- Visualization of inference results
- Homogeneity-based result visualization
- Validation strategy selection and execution
- Display of validation metrics
- Confusion matrix visualization for classification tasks
- Regression metric visualization
- Multi-view navigation system with cached views

### Technologies Used

- Java
- JavaFX
- FXML
- CSS
- Gradle
- Case-Based Reasoning engine integration
- Plugin-based strategy discovery

### Architecture

The application follows a Manager-View-Controller architectural approach.

This structure was chosen to separate the graphical interface from the application logic and from the existing CBR engine.

- **View**: responsible for rendering the interface and collecting user input
- **Controller**: handles UI events and coordinates interactions between the view and the application logic
- **Manager**: orchestrates the application workflow, manages long-lived state, and communicates with the CBR engine

The use of Manager classes was introduced to better handle the integration with an existing engine that could not be directly modified.

### Application Workflow

The main workflow supported by the application is:

1. Load dataset and configuration files
2. Generate and inspect the DataPack
3. Configure feature roles
4. Select retrieval and inference strategies
5. Configure strategy parameters
6. Insert a new case
7. Run the experiment
8. Visualize retrieved cases and inference results
9. Run validation procedures
10. Analyze validation metrics and confusion matrices

### How to Run

The project can be executed using the Gradle wrapper.

On Linux/macOS:

```bash
./gradlew run
```

On Windows:

```bash
gradlew.bat run
```

To build the project:

```bash
./gradlew build
```

On Windows:

```bash
gradlew.bat build
```

To run the tests:

```bash
./gradlew test
```

On Windows:

```bash
gradlew.bat test
```

The project can also be executed from an IDE by configuring the Gradle run task or the appropriate JavaFX application entry point.

### Notes and Limitations

- If `customConfig` files are modified, the dataset must be reloaded for the changes to take effect.
- This is because custom configuration files define how dataset values are loaded and interpreted.
- Confusion matrices are used to display classification validation results.
- Some parts of the application depend on the external CBR engine and on compatible dataset/configuration files.

### Thesis Document

The full thesis document is available in the `docs/` folder:

[Read the thesis](docs/thesis.pdf)

### Project Status

This project was developed as a university thesis project.

The codebase reflects the requirements, constraints, and development context of the thesis work.  
Some parts of the application depend on the external CBR engine and on specific configuration/data files.

Running the project in a new environment may require setting up the required engine dependencies, JavaFX runtime, Gradle configuration, and compatible input files.

### License / Usage

This project is provided for portfolio and evaluation purposes only.  
All rights are reserved. No permission is granted to copy, modify, distribute, or use this code without explicit written authorization.

---

## Italiano

Case-Based-Reasoning-GUI è un’applicazione desktop sviluppata in JavaFX come progetto di tesi.

L’obiettivo del progetto era progettare e sviluppare un ambiente grafico per la configurazione e l’esecuzione di esperimenti in sistemi Case-Based Reasoning.

L’applicazione fornisce un’interfaccia grafica costruita attorno a un motore CBR esistente, permettendo all’utente di caricare dataset e file di configurazione, definire i ruoli delle feature, configurare strategie di retrieval e inferenza, eseguire esperimenti, visualizzare i risultati e avviare procedure di validazione.

Il progetto nasce con l’obiettivo di rendere più accessibile, configurabile e ispezionabile un flusso di lavoro precedentemente legato principalmente all’utilizzo diretto del motore.

### Funzionalità principali

- Interfaccia grafica per un motore di Case-Based Reasoning
- Caricamento di dataset e file di configurazione
- Generazione e gestione del DataPack
- Configurazione dei ruoli delle feature
- Supporto per feature descrittive, soluzione ed escluse
- Validazione delle feature basata sui metadati
- Selezione e configurazione delle strategie di retrieval
- Selezione e configurazione delle strategie di inferenza
- Esecuzione di esperimenti su nuovi casi
- Generazione dinamica degli input per il nuovo caso
- Visualizzazione dei casi recuperati
- Visualizzazione dei risultati di inferenza
- Visualizzazione dei risultati tramite omogeneità
- Selezione ed esecuzione delle strategie di validazione
- Visualizzazione delle metriche di validazione
- Visualizzazione di matrici di confusione per problemi di classificazione
- Visualizzazione di metriche per problemi di regressione
- Sistema di navigazione multi-schermata con viste mantenute in cache

### Tecnologie utilizzate

- Java
- JavaFX
- FXML
- CSS
- Gradle
- Integrazione con motore Case-Based Reasoning
- Scoperta dinamica di strategie tramite sistema a plugin

### Architettura

L’applicazione segue un approccio architetturale Manager-View-Controller.

Questa struttura è stata scelta per separare l’interfaccia grafica dalla logica applicativa e dal motore CBR esistente.

- **View**: si occupa della visualizzazione dell’interfaccia e della raccolta degli input utente
- **Controller**: gestisce gli eventi dell’interfaccia e coordina le interazioni tra view e logica applicativa
- **Manager**: orchestra il flusso dell’applicazione, gestisce lo stato condiviso e comunica con il motore CBR

L’introduzione dei Manager è stata motivata dalla necessità di integrare un motore preesistente non direttamente modificabile.

### Flusso applicativo

Il flusso principale supportato dall’applicazione è:

1. Caricamento del dataset e dei file di configurazione
2. Generazione e ispezione del DataPack
3. Configurazione dei ruoli delle feature
4. Selezione delle strategie di retrieval e inferenza
5. Configurazione dei parametri delle strategie
6. Inserimento di un nuovo caso
7. Esecuzione dell’esperimento
8. Visualizzazione dei casi recuperati e dei risultati di inferenza
9. Esecuzione delle procedure di validazione
10. Analisi delle metriche di validazione e delle matrici di confusione

### Come eseguire il progetto

Il progetto può essere avviato tramite il Gradle wrapper.

Su Linux/macOS:

```bash
./gradlew run
```

Su Windows:

```bash
gradlew.bat run
```

Per effettuare la build:

```bash
./gradlew build
```

Su Windows:

```bash
gradlew.bat build
```

Per eseguire i test:

```bash
./gradlew test
```

Su Windows:

```bash
gradlew.bat test
```

Il progetto può essere eseguito anche da un IDE configurando il task Gradle di esecuzione o l’entry point JavaFX appropriato.

### Note e limitazioni

- Se vengono modificati i file `customConfig`, è necessario ricaricare il dataset affinché le modifiche abbiano effetto.
- Questo perché i file di configurazione personalizzati definiscono il modo in cui i valori del dataset vengono caricati e interpretati.
- Le matrici di confusione vengono utilizzate per visualizzare i risultati della validazione nei problemi di classificazione.
- Alcune parti dell’applicazione dipendono dal motore CBR esterno e da file dataset/configurazione compatibili.

### Documento di tesi

Il documento completo della tesi è disponibile nella cartella `docs/`:

[Leggi la tesi](docs/thesis.pdf)

### Stato del progetto

Il progetto è stato sviluppato come progetto di tesi universitario.

La struttura del codice riflette i requisiti, i vincoli e il contesto di sviluppo del lavoro di tesi.  
Alcune parti dell’applicazione dipendono dal motore CBR esterno e da specifici file di configurazione/dataset.

L’esecuzione del progetto in un nuovo ambiente potrebbe richiedere la configurazione delle dipendenze del motore, del runtime JavaFX, della configurazione Gradle e di file di input compatibili.

### Licenza / Utilizzo

Questo progetto è reso disponibile esclusivamente per finalità di portfolio e valutazione.  
Tutti i diritti sono riservati. Non è concesso alcun permesso di copiare, modificare, distribuire o utilizzare il codice senza esplicita autorizzazione scritta.
