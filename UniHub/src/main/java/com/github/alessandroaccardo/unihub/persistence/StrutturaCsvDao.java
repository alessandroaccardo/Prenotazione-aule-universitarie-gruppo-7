/**
 * @file StrutturaCsvDao.java
 * 
 * @brief Implementazione concreta del DAO per la persistenza su file locale della gerarchia delle strutture (Campus, Edifici, Piani).
 *
 * @details Realizza l'interfaccia generica Dao<Campus, String> gestendo il salvataggio atomico e la serializzazione del Campus
 * su file system locale.
 *
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * @class StrutturaCsvDao
 * 
 * @brief Componente di persistenza su file locale per la gestione dell'anagrafica delle strutture dipartimentali.
 */
public class StrutturaCsvDao implements Dao<Campus, String> {
    private static final String DEFAULT_PATH = "strutture.csv";
    private static final String CSV_HEADER = "campus;edificio;piano";
    private static final char SEPARATORE = ';';
    private final String filePath;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
      * @brief Costruttore di default che impiega il percorso file predefinito ("strutture.csv").
      */
    public StrutturaCsvDao() {
	this(DEFAULT_PATH);
    }
    
    /**
      * @brief Costruttore con percorso file personalizzato.
      *
      * @param filePath Il percorso del file di persistenza su disco (non null, non vuoto).
      */
    public StrutturaCsvDao(String filePath) {
	if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatiNonValidiException("Il percorso del file strutture.csv non può essere nullo o vuoto.");
        }
	this.filePath = filePath.trim();
        
	createCsv(); // Garantisce l'esistenza fisica del file al primo avvio
    }
    
    /*  -------------------- METODI CRUD --------------------  */

    /**
      * @brief Memorizza un nuovo Campus nell'archivio locale.
      *
      * @param campus L'oggetto Campus da salvare (non null).
      * 
      * @throws EntitaGiaEsistenteException Se esiste già un Campus registrato con lo stesso nome.
      */
    @Override
    public void save(Campus campus) {
	if (campus == null) {
            throw new DatiNonValidiException("Il Campus da salvare non può essere nullo.");
        }
        
        List<Campus> lista = loadListFromCsv();
        if (lista.contains(campus)) {
            throw new EntitaGiaEsistenteException("Campus già presente in archivio: " + campus.getNome());
        }
        
        lista.add(campus);
        saveListToCsv(lista);
    }

    /**
      * @brief Aggiorna lo stato di un Campus esistente (inclusi i suoi edifici e piani) nell'archivio.
      *
      * @param campus L'oggetto Campus aggiornato (non null).
      * 
      * @throws EntitaNonTrovataException Se il Campus non risulta presente nell'archivio.
      */
    @Override
    public void update(Campus campus) {
	if (campus == null) {
            throw new DatiNonValidiException("Il Campus da aggiornare non può essere nullo.");
        }

        List<Campus> lista = loadListFromCsv();
        int index = lista.indexOf(campus);  // Restituisce -1 se non trova l'elemento nella lista
        if (index == -1) {
            throw new EntitaNonTrovataException("Campus non trovato in archivio: " + campus.getNome());
        }

        lista.set(index, campus);   // Sostituisce l'elemento all'indice index
        saveListToCsv(lista);
    }

    /**
      * @brief Rimuove un Campus dall'archivio locale e, a cascata, l'intera sua gerarchia.
      *
      * @param id Il nome del Campus da eliminare.
      * 
      * @throws PersistenceException In caso di errori durante la scrittura del file aggiornato.
      * @throws EntitaNonTrovataException Se il Campus richiesto non esiste in archivio.
      */
    @Override
    public void delete(String id) {
	if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("Il nome del Campus da eliminare non può essere vuoto.");
        }

        String idPulito = id.trim();
        List<Campus> lista = loadListFromCsv();
        boolean removed = lista.removeIf(c -> c.getNome().equalsIgnoreCase(idPulito));  // Rimuove dalla lista se trova l'ID
        if (!removed) {
            throw new EntitaNonTrovataException("Campus non trovato in archivio: " + idPulito);
        }

        saveListToCsv(lista);
    }

    /**
      * @brief Cerca un Campus specifico tramite il suo nome identificativo (chiave primaria).
      *
      * @param id Il nome del Campus da cercare.
      * 
      * @return Optional contenente il Campus se trovato, oppure Optional.empty() se inesistente.
      * 
      * @throws PersistenceException In caso di errore I/O durante la lettura del file.
      */
    @Override
    public Optional<Campus> findById(String id) {
	if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }

        String idPulito = id.trim();
        return loadListFromCsv().stream().filter(c -> c.getNome().equalsIgnoreCase(idPulito)).findFirst();
    }

    /**
      * @brief Restituisce l'elenco completo di tutti i Campus registrati e delle relative strutture annidate.
      *
      * @return Lista contenente tutti i Campus presenti nell'archivio locale.
      * 
      * @throws PersistenceException In caso di errore durante la deserializzazione del file.
      */
    @Override
    public List<Campus> findAll() {
	return loadListFromCsv();
    }
    
    /*  -------------------- METODI PER LA GESTIONE DEL CSV --------------------  */
    
    /**
      * @brief Verifica l'esistenza del file su disco; se assente, lo crea e vi scrive una lista vuota.
      */
    private void createCsv() {
	Path path = Paths.get(filePath);    // Converte filePath in un oggetto Path 
        if (Files.exists(path)) {           // Se il file esiste già, ritorna
            return;
        }

        try {
            Path parent = path.getParent(); // Estrae il percorso della cartella che contiene il file
            if (parent != null && !Files.exists(parent)) {  
                Files.createDirectories(parent);    // Se la cartella non esiste ancora, la crea (incluse quelle del percorso)
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {   // Crea il file se non esiste e apre un BUfferedWriter codificato in UTF_8
                writer.write(CSV_HEADER);   // Scrive nel file l'intestazione, necessario per la lettura
                writer.newLine();           // Inserisce il fine riga
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile creare il file di persistenza strutture: " + filePath, e);
        }
    }
    
    /**
      * @brief Legge e deserializza dal file la collezione completa dei Campus.
      *
      * @return Lista dei Campus letti dal file.
      *
      * @throws PersistenceException In caso di errore di lettura o parsing.
      */
    private List<Campus> loadListFromCsv() {
	Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            createCsv();
            return new ArrayList<>();
        }

        Map<String, Campus> campusMap = new LinkedHashMap<>();
        /* Ogni Campus può contenere più edifici e più piani, occupando più righe consecutive del file.
            Usando una LinkedHashMap accediamo in tempo costante preservando l'ordine di inserimento. */

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            int currLine = 0;

            while ((line = reader.readLine()) != null) {
                currLine++;
                if (firstLine) {
                    firstLine = false;
                    if (line.trim().equalsIgnoreCase(CSV_HEADER)) { // Salta la prima riga contenente l'intestazione. Se non contiene l'intestazione, al riga viene elaborata
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {    // Salta riga vuota
                    continue;
                }

                List<String> colonne = parseCsvLine(line); // Richiama parseCsvLine(), che suddivide la riga rispettando il separatore
                if (colonne.size() != 3) { // Controlla che ci siano tutte le colonne necessarie
                    throw new PersistenceException("Formato CSV non valido alla riga " + currLine + " in " + filePath + ": attese 3 colonne.");
                }

                String nomeCampus = colonne.get(0).trim();     // Estrae il Campus dalla prima colonna della riga
                String nomeEdificio = colonne.get(1).trim();   // Estrae l'Edificio dalla seconda colonna della riga
                String nomePiano = colonne.get(2).trim();      // Estrae il Piano dalla terza colonna della riga
                
                if (nomeCampus.isEmpty()) {
                    throw new PersistenceException("Nome Campus mancante alla riga " + currLine + " in " + filePath + ".");
                }

                String campusId = nomeCampus.toLowerCase(Locale.ROOT);  // Il nome del Campus, in minuscolo, funge da id univoco
                Campus campus = campusMap.get(campusId);    // Recupera il campus sulla base del nome (id)
                if (campus == null) {
                    campus = new Campus(nomeCampus);        // Se il campus non esiste, lo crea
                    campusMap.put(campusId, campus);        // Aggiunge il campus alla Map
                }

                if (!nomeEdificio.isEmpty()) {  // Controlla se è presente un edificio nella riga
                    Edificio edificio = campus.getEdificio(nomeEdificio).orElse(null);  // Cerca l'edificio nel campus: se assente, restituisce null
                    if (edificio == null) {
                        edificio = new Edificio(nomeEdificio);  // Se assente, l'edificio viene creato
                        campus.addEdificio(edificio);           // L'edificio viene aggiunto nella gerarchia del campus padre
                    }

                    if (!nomePiano.isEmpty()) { // Controlla se è presente un piano
                        if (!edificio.getPiano(nomePiano).isPresent()) {    // Controlla se il piano è presente nell'edificio
                            edificio.addPiano(new Piano(nomePiano));        // Il piano (che funge da foglia) viene aggiunto nella gerarchia dell'edifico
                        }
                    }
                } else if (!nomePiano.isEmpty()) {
                    throw new PersistenceException("Piano '" + nomePiano + "' senza Edificio alla riga " + currLine + " in " + filePath + ".");
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante la lettura del file strutture: " + filePath, e);
        } catch (UniHubException e) {
            throw new PersistenceException("Dati corrotti nel file strutture: " + e.getMessage(), e);
        }

        return new ArrayList<>(campusMap.values());
    }
    
    /**
      * @brief Serializza e sovrascrive la lista aggiornata di Campus sul file locale.
      *
      * @param lista Lista dei Campus da serializzare su file.
      *
      * @throws PersistenceException In caso di errore di scrittura su file.
      */
    private void saveListToCsv(List<Campus> lista) {
	Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);   // Scrive la riga di intestazione
            writer.newLine();

            for (Campus campus : lista) {   // Scorre i campus
                List<Edificio> edifici = campus.getEdifici();   // Recupera la lista degli edifici
                if (edifici.isEmpty()) {
                    writeCsvRow(writer, campus.getNome(), "", "");  // Se il campus non ha ancora edifici, scrive una riga con le colonne edificio e piano vuote
                    continue;
                }

                for (Edificio edificio : edifici) { // Scorre gli edifici
                    List<Piano> piani = edificio.getPiani();    // Recupera la lista dei piani
                    if (piani.isEmpty()) {
                        writeCsvRow(writer, campus.getNome(), edificio.getNome(), "");  // Se l'edifico non ha piani, scrive una riga con la colonna piano vuota
                        continue;
                    }

                    for (Piano piano : piani) { // Scorre i piani
                        writeCsvRow(writer, campus.getNome(), edificio.getNome(), piano.getNome()); // Scrive la riga completa
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante il salvataggio del file strutture: " + filePath, e);
        }
    }

    /*  -------------------- FORMATTAZIONE/PARSING CSV --------------------  */

    /**
     * @brief Scrive una singola riga CSV formattata con i tre livelli della gerarchia strutturale.
     *
     * @details Serializza le denominazioni di campus, edificio e piano proteggendo ciascun campo
     * tramite {@link #escapeCsv(String)}, separando le colonne con {@code SEPARATORE} e
     * terminando la riga con il separatore di linea specifico della piattaforma.
     *
     * @param writer Flusso di scrittura bufferizzato aperto sul file CSV (non null).
     * @param campus Denominazione del campus.
     * @param edificio Denominazione dell'edificio (può essere vuota se il campus non ha edifici).
     * @param piano Denominazione del piano (può essere vuota se l'edificio non ha piani).
     *
     * @throws IOException In caso di errore di I/O durante la scrittura sullo stream.
     */
    private void writeCsvRow(BufferedWriter writer, String campus, String edificio, String piano) throws IOException {
        writer.write(escapeCsv(campus));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(edificio));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(piano));
        writer.newLine();
    }

    /**
     * @brief Protegge una stringa per la scrittura sicura all'interno di una cella CSV.
     *
     * @details Restituisce la stringa vuota se il parametro è {@code null}. Verifica la presenza
     * di caratteri speciali ({@code SEPARATORE}, doppi apici {@code "}, oppure {@code \n} / {@code \r}):
     * se assenti restituisce il valore inalterato; altrimenti racchiude la stringa tra doppi apici
     * esterni e raddoppia ogni doppio apice interno.
     *
     * @param value La stringa grezza da serializzare nella cella CSV.
     *
     * @return La stringa formattata per il CSV, oppure {@code ""} se {@code value} è {@code null}.
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        
        // mustQuote verifica se value contiene almeno uno tra: separatore, doppi apici, caratteri di fine riga
        boolean mustQuote = value.indexOf(SEPARATORE) >= 0 || value.indexOf('"') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
        if (!mustQuote) {
            return value;   
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";   // Se necessita quote, racchiude la stringa tra doppi apici e raddoppia quelli interni
    }

    /**
     * @brief Esegue il parsing di una riga CSV suddividendola nei campi corrispondenti.
     *
     * @details Analizza la riga carattere per carattere mediante un automa a due stati ({@code inQuotes}),
     * gestendo correttamente i campi racchiusi tra doppi apici, le sequenze di escape {@code ""},
     * i caratteri {@code SEPARATORE} interni ai campi quotati e gli eventuali campi vuoti finali
     * (es. campus senza edifici o edificio senza piani).
     *
     * @param line La riga di testo letta dal file CSV (non null).
     *
     * @return La lista ordinata delle stringhe estratte dalla riga.
     *
     * @throws PersistenceException Se la riga termina con virgolette di apertura non chiuse.
     */
    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;   // Indica se il cursore è attualmente dentro (true) o fuori (false) da un campo racchiuso tra virgolette

        for (int i = 0; i < line.length(); i++) {   // Scorre la riga
            char c = line.charAt(i);    // Carattere attuale
            if (inQuotes) {
                if (c == '"') { // Se il carattere successivo è ", aggiunge un solo ", altrimenti inQuotes = false (è la chiusura del campo)
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);  // Se è un altro carattere, viene aggiunto a current
                }
            } else {    // Fuori dalle virgolette
                if (c == '"') {
                    inQuotes = true;
                } else if (c == SEPARATORE) {   // La colonna è terminata 
                    fields.add(current.toString()); // Salva la stringa in fields
                    current.setLength(0);   // Azzera il buffer
                } else {
                    current.append(c);
                }
            }
        }
        if (inQuotes) { // Una virgoletta di apertura non è mai stata chiusa
            throw new PersistenceException("Riga CSV malformata (virgolette non chiuse) in " + filePath + ".");
        }
        fields.add(current.toString());
        return fields;
    }
    
}