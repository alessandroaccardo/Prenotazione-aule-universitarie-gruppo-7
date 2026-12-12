/**
 * @file DocenteCsvDao.java
 * 
 * @brief Implementazione del DAO per la persistenza su file CSV dell'anagrafica dei docenti.
 *
 * @details Realizza l'interfaccia generica Dao<Docente, String> per il salvataggio e la lettura
 * dei docenti su file locale in formato CSV.
 *
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * 
 * @author Alessandro Accardo, Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.exception.UniHubException;
import com.github.alessandroaccardo.unihub.model.Docente;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @class DocenteCsvDao
 * @brief Componente di persistenza su file CSV per l'anagrafica dei docenti dipartimentali.
 */
public class DocenteCsvDao implements Dao<Docente, String> {
    private static final String DEFAULT_PATH = "docenti.csv";
    private static final String CSV_HEADER = "nome;cognome;email;dipartimento;descrizione;fotoPath";
    private static final char SEPARATORE = ';';
    private final String filePath;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore di default legato al file predefinito "docenti.csv".
     */
    public DocenteCsvDao() {
        this(DEFAULT_PATH);
    }

    /**
     * @brief Costruttore che accetta un percorso personalizzato del file CSV (utilizzato anche nei test JUnit).
     *
     * @param filePath Il percorso relativo o assoluto del file CSV dei docenti.
     * @throws DatiNonValidiException Se il percorso fornito è nullo o vuoto.
     */
    public DocenteCsvDao(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatiNonValidiException("Il percorso del file docenti.csv non può essere nullo o vuoto.");
        }
        
        this.filePath = filePath.trim();
        
        createCsv(); // Assicura l'esistenza del file al primo avvio del sistema
    }

    /*  -------------------- METODI CRUD --------------------  */
    
    /**
     * @brief Memorizza un nuovo docente nell'archivio CSV previa verifica di unicità dell'e-mail.
     *
     * @param docente L'oggetto Docente da salvare (non null).
     * 
     * @throws PersistenceException In caso di errori I/O durante la scrittura su disco.
     * @throws EntitaGiaEsistenteException Se l'e-mail del docente risulta già registrata.
     */
    @Override
    public void save(Docente docente) {
        if (docente == null) {
            throw new DatiNonValidiException("Il docente da salvare non può essere nullo.");
        }

        List<Docente> lista = loadListFromCsv();
        if (lista.contains(docente)) {
            throw new EntitaGiaEsistenteException("Docente già presente nel sistema con e-mail: " + docente.getEmail());
        }

        lista.add(docente);
        saveListToCsv(lista);
    }

    /**
     * @brief Aggiorna le informazioni anagrafiche di un docente esistente mantenendo l'e-mail inalterata.
     *
     * @param docente L'oggetto Docente aggiornato (non null).
     * 
     * @throws PersistenceException In caso di errore I/O durante il salvataggio.
     * @throws EntitaNonTrovataException Se l'e-mail del docente non risulta presente nell'archivio.
     */
    @Override
    public void update(Docente docente) {
        if (docente == null) {
            throw new DatiNonValidiException("Il docente da aggiornare non può essere nullo.");
        }

        List<Docente> lista = loadListFromCsv();
        int index = lista.indexOf(docente);
        if (index == -1) {
            throw new EntitaNonTrovataException("Docente non trovato in archivio con e-mail: " + docente.getEmail());
        }

        lista.set(index, docente);
        saveListToCsv(lista);
    }

    /**
     * @brief Rimuove un docente dall'archivio CSV tramite la sua e-mail.
     *
     * @param id L'e-mail del docente da eliminare.
     * 
     * @throws PersistenceException In caso di errori durante la riscrittura del file CSV.
     * @throws EntitaNonTrovataException Se l'e-mail non corrisponde ad alcun docente in archivio.
     */
    @Override
    public void delete(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("L'e-mail del docente da eliminare non può essere vuota.");
        }

        String idPulito = id.trim();
        List<Docente> lista = loadListFromCsv();
        boolean removed = lista.removeIf(d -> d.getEmail().equalsIgnoreCase(idPulito));
        if (!removed) {
            throw new EntitaNonTrovataException("Docente non trovato in archivio con e-mail: " + idPulito);
        }

        saveListToCsv(lista);
    }

    /**
     * @brief Cerca un docente specifico nell'archivio CSV tramite la sua e-mail istituzionale.
     *
     * @param id L'e-mail del docente da cercare.
     * 
     * @return Optional contenente il Docente se trovato, oppure Optional.empty() se inesistente.
     * @throws PersistenceException In caso di errore I/O durante la lettura del file.
     */
    @Override
    public Optional<Docente> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }

        String idPulito = id.trim();
        return loadListFromCsv().stream().filter(d -> d.getEmail().equalsIgnoreCase(idPulito)).findFirst();
    }

    /**
     * @brief Restituisce l'elenco completo di tutti i docenti registrati nel file CSV.
     *
     * @return Lista contenente tutti i docenti presenti nell'archivio.
     * @throws PersistenceException In caso di errore durante la lettura del file.
     */
    @Override
    public List<Docente> findAll() {
        return loadListFromCsv();
    }
    
    /*  -------------------- METODI PER LA GESTIONE DEL CSV --------------------  */
    
    /**
     * @brief Verifica l'esistenza del file su disco e lo inizializza con l'intestazione CSV se assente.
     */
    private void createCsv() {
        Path path = Paths.get(filePath);
        if (Files.exists(path)) {
            return;
        }

        try {
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write(CSV_HEADER);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("Impossibile creare il file di persistenza docenti: " + filePath, e);
        }
    }

    /**
     * @brief Legge e ricostruisce la lista di oggetti Docente partendo dalle righe del file CSV.
     *
     * @return Lista dei docenti letti dal file.
     * 
     * @throws PersistenceException In caso di errore di lettura o parsing.
     */
    private List<Docente> loadListFromCsv() {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            createCsv();
            return new ArrayList<>();
        }

        List<Docente> lista = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            int currLine = 0;
            StringBuilder recordBuffer = new StringBuilder();
            boolean inQuotes = false;

            while ((line = reader.readLine()) != null) {
                currLine++;
                if (firstLine) {
                    firstLine = false;
                    if (line.trim().equalsIgnoreCase(CSV_HEADER)) {
                        continue;
                    }
                }
                if (!inQuotes && line.trim().isEmpty()) {
                    continue;
                }

                if (recordBuffer.length() > 0) {
                    recordBuffer.append('\n');
                }
                recordBuffer.append(line);

                for (int i = 0; i < line.length(); i++) {
                    if (line.charAt(i) == '"') {
                        if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                            i++;
                        } else {
                            inQuotes = !inQuotes;
                        }
                    }
                }

                if (inQuotes) {
                    continue;
                }

                List<String> colonne = parseCsvLine(recordBuffer.toString());
                recordBuffer.setLength(0);

                if (colonne.size() != 6) {
                    throw new PersistenceException("Formato CSV non valido alla riga " + currLine + " in " + filePath + ": attese 6 colonne.");
                }

                Docente docente = new Docente(colonne.get(0), colonne.get(1), colonne.get(2), colonne.get(3), colonne.get(4), colonne.get(5));
                lista.add(docente);
            }

            if (inQuotes) {
                throw new PersistenceException("Riga CSV malformata (virgolette non chiuse) in " + filePath + ".");
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante la lettura del file docenti: " + filePath, e);
        } catch (PersistenceException e) {
            throw e;
        } catch (UniHubException e) {
            throw new PersistenceException("Dati corrotti nel file docenti: " + e.getMessage(), e);
        }

        return lista;
    }

    /**
     * @brief Scrive l'intera lista dei docenti sul file CSV sovrascrivendone il contenuto.
     *
     * @param lista Lista dei docenti da serializzare su file.
     * 
     * @throws PersistenceException In caso di errore di scrittura su file.
     */
    private void saveListToCsv(List<Docente> lista) {
        Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();

            for (Docente docente : lista) {
                writeCsvRow(writer, docente.getNome(), docente.getCognome(), docente.getEmail(), docente.getDipartimento(), docente.getDescrizione(), docente.getFotoPath());
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante il salvataggio del file docenti: " + filePath, e);
        }
    }
    
    /*  -------------------- FORMATTAZIONE/PARSING CSV --------------------  */
    
    /**
     * @brief Scrive una singola riga CSV formattata con i 6 campi anagrafici del docente.
     *
     * @details Serializza ciascun campo proteggendolo tramite {@code escapeCsv(String)},
     * intercala il carattere {@code SEPARATORE} tra una colonna e la successiva e
     * chiude la riga con il terminatore di linea dipendente dalla piattaforma.
     *
     * @param writer Flusso di scrittura bufferizzato aperto sul file CSV (non null).
     * @param nome Nome del docente.
     * @param cognome Cognome del docente.
     * @param email E-mail istituzionale univoca del docente.
     * @param dipartimento Dipartimento di appartenenza (opzionale, può essere vuoto).
     * @param descrizione Note descrittive sul docente (opzionale, può essere vuoto).
     * @param fotoPath Percorso dell'immagine profilo (opzionale, può essere vuoto).
     *
     * @throws IOException In caso di errore di I/O durante la scrittura sullo stream.
     */
    private void writeCsvRow(BufferedWriter writer, String nome, String cognome, String email, String dipartimento, String descrizione, String fotoPath) throws IOException {
        writer.write(escapeCsv(nome));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(cognome));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(email));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(dipartimento));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(descrizione));
        writer.write(SEPARATORE);
        writer.write(escapeCsv(fotoPath));
        writer.newLine();
    }

    /**
     * @brief Protegge una stringa per la scrittura sicura in una cella CSV.
     *
     * @details Gestisce eventuali valori {@code null} restituendo la stringa vuota.
     * Se il testo contiene il separatore di colonna, doppi apici o caratteri di fine riga,
     * raddoppia ogni doppio apice interno e racchiude l'intero valore tra doppi apici esterni.
     *
     * @param value Il valore testuale grezzo da serializzare nella colonna CSV.
     *
     * @return La stringa pronta per la scrittura nel file CSV (oppure {@code ""} se {@code value} è nullo).
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        boolean mustQuote = value.indexOf(SEPARATORE) >= 0 || value.indexOf('"') >= 0 || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
        if (!mustQuote) {
            return value;
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /**
     * @brief Esegue il parsing di una riga CSV rispettando separatori, campi quotati e campi vuoti in coda.
     *
     * @details Implementa un parser carattere per carattere a due stati ({@code inQuotes})
     * evitando {@code String.split()}, che troncherebbe gli eventuali campi opzionali vuoti
     * finali ({@code dipartimento}, {@code descrizione}, {@code fotoPath}) e spezzerebbe
     * erroneamente i punti e virgola contenuti all'interno di campi racchiusi tra virgolette.
     *
     * @param line La singola riga di testo letta dal file CSV (non null).
     *
     * @return La lista ordinata dei campi estratti dalla riga.
     *
     * @throws PersistenceException Se la riga termina con virgolette di apertura non chiuse.
     */
    private List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == SEPARATORE) {
                    fields.add(current.toString());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }

        if (inQuotes) {
            throw new PersistenceException("Riga CSV malformata (virgolette non chiuse) in " + filePath + ".");
        }

        fields.add(current.toString());
        return fields;
    }
    
}