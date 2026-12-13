/**
 * @file PrenotazioneCsvDao.java
 * 
 * @brief Implementazione del DAO per la persistenza su file CSV delle prenotazioni aule.
 *
 * @details Realizza l'interfaccia generica Dao<Prenotazione, String> gestendo il salvataggio
 * e il recupero delle prenotazioni (singole e serie ricorrenti) su file locale in formato CSV.
 * 
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.*;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * @class PrenotazioneCsvDao
 * 
 * @brief Componente di persistenza su file CSV per l'agenda delle prenotazioni dipartimentali.
 */
public class PrenotazioneCsvDao implements Dao<Prenotazione, String> {
    private static final String DEFAULT_PATH = "prenotazioni.csv";
    private final String filePath;
    
    private static final String CSV_HEADER = "id;idAula;nomeAula;campus;edificio;piano;capienza;agibile;"
            + "emailDocente;nomeDocente;cognomeDocente;dipartimentoDocente;"
            + "tipoAttivita;nomeAttivita;data;oraInizio;oraFine;ricorrente;dataFineRicorrenza";
    private static final char SEPARATORE = ';';

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore di default che impiega il file "prenotazioni.csv".
     */
    public PrenotazioneCsvDao() {
        this(DEFAULT_PATH);
    }

    /**
     * @brief Costruttore con percorso file personalizzato.
     *
     * @param filePath Il percorso del file CSV su disco.
     */
    public PrenotazioneCsvDao(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatiNonValidiException("Il percorso del file prenotazioni.csv non può essere nullo o vuoto.");
        }
        this.filePath = filePath.trim();
        
        createCsv(); // Garantisce l'esistenza fisica del file al primo avvio
    }

    /*  -------------------- METODI CRUD --------------------  */
    
    /**
     * @brief Memorizza una nuova prenotazione nell'archivio CSV.
     *
     * @param prenotazione L'oggetto Prenotazione da salvare (non null).
     * 
     * @throws DatiNonValidiException In caso di errore nella complilazione dei campi della prenotazione.
     * @throws PersistenceException In caso di errori I/O di scrittura su disco.
     * @throws EntitaGiaEsistenteException Se l'ID univoco della prenotazione risulta già presente.
     */
    @Override
    public void save(Prenotazione prenotazione) {
       if (prenotazione == null) {
            throw new DatiNonValidiException("La prenotazione da salvare non può essere nulla.");
        }
        List<Prenotazione> lista = loadListFromCsv();
        if (lista.contains(prenotazione)) {
            throw new EntitaGiaEsistenteException("Prenotazione già presente con ID: " + prenotazione.getId());
        }
        lista.add(prenotazione);
        saveListToCsv(lista);
    }

    /**
     * @brief Aggiorna i dati di una prenotazione esistente mantenendo l'ID univoco inalterato.
     *
     * @param prenotazione L'oggetto Prenotazione aggiornato (non null).
     * 
     * @throws DatiNonValidiException In caso di errore nella complilazione dei campi della prenotazione.
     * @throws PersistenceException In caso di errori di scrittura su file.
     * @throws EntitaNonTrovataException Se l'ID della prenotazione non viene trovato nell'archivio.
     */
    @Override
    public void update(Prenotazione prenotazione) {
       if (prenotazione == null) {
            throw new DatiNonValidiException("La prenotazione da aggiornare non può essere nulla.");
        }
        List<Prenotazione> lista = loadListFromCsv();
        int index = lista.indexOf(prenotazione);
        if (index == -1) {
            throw new EntitaNonTrovataException("Prenotazione non trovata con ID: " + prenotazione.getId());
        }
        lista.set(index, prenotazione);
        saveListToCsv(lista);
    }

    /**
     * @brief Rimuove una singola prenotazione dall'archivio CSV tramite il suo ID univoco.
     *
     * @param id L'identificativo univoco della prenotazione da eliminare.
     * 
     * @throws PersistenceException In caso di errori durante la riscrittura del file.
     * @throws EntitaNonTrovataException Se l'ID non corrisponde ad alcuna prenotazione in archivio.
     */
    @Override
    public void delete(String id) {
         if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("L'ID della prenotazione da eliminare non può essere vuoto.");
        }
        String target = id.trim();
        List<Prenotazione> lista = loadListFromCsv();
        boolean removed = lista.removeIf(p -> p.getId().equals(target));
        if (!removed) {
            throw new EntitaNonTrovataException("Prenotazione non trovata con ID: " + target);
        }
        saveListToCsv(lista);
    }

    /**
     * @brief Cerca una prenotazione specifica nell'archivio CSV tramite il suo ID univoco.
     *
     * @param id L'ID della prenotazione da cercare.
     * 
     * @return Optional contenente la Prenotazione se trovata, oppure Optional.empty() se inesistente.
     * 
     * @throws PersistenceException In caso di errore I/O durante la lettura.
     */
    @Override
    public Optional<Prenotazione> findById(String id) {
      if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }

        String idPulito = id.trim();
        for (Prenotazione p : loadListFromCsv()) {
            if (p.getId().equals(idPulito)) {
                return Optional.of(p);
            }
        }

        return Optional.empty();
    }

    /**
     * @brief Restituisce l'elenco completo di tutte le prenotazioni registrate nell'archivio CSV.
     *
     * @return Lista di tutte le prenotazioni in archivio.
     * 
     * @throws PersistenceException In caso di errore I/O durante la lettura del file.
     */
    @Override
    public List<Prenotazione> findAll() {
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
            try (BufferedWriter writer = Files.newBufferedWriter(path,StandardCharsets.UTF_8)) {
                writer.write(CSV_HEADER);
                writer.newLine();
            }
        } catch (java.io.IOException e) {
            throw new PersistenceException("Impossibile creare il file prenotazioni: " + filePath, e);
        }
    }

    /**
     * @brief Legge e ricostruisce la lista di oggetti Prenotazione dal file CSV.
     *
     * @return Lista delle prenotazioni lette dal file.
     *
     * @throws PersistenceException In caso di errore di lettura o parsing.
     */
    private List<Prenotazione> loadListFromCsv() {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            createCsv();
            return new ArrayList<>();
        }

        List<Prenotazione> lista = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            boolean firstLine = true;
            int lineaCurr = 0;

            while ((line = reader.readLine()) != null) {
                lineaCurr++;
                if (firstLine) {
                    firstLine = false;
                    if (line.trim().equalsIgnoreCase(CSV_HEADER)) {
                        continue;
                    }
                }
                if (line.trim().isEmpty()) {
                    continue;
                }

                List<String> col = parseCsvLine(line);
                if (col.size() != 19) {
                    throw new PersistenceException("Formato CSV non valido alla riga " + lineaCurr + " in " + filePath);
                }

                String id = col.get(0).trim();
                Aula aula = new Aula(
                        new Campus(col.get(3)),
                        new Edificio(col.get(4)),
                        new Piano(col.get(5)),
                        col.get(2),
                        col.get(1),
                        Integer.parseInt(col.get(6).trim()),
                        null,
                        Boolean.parseBoolean(col.get(7).trim())
                );
                Docente docente = new Docente(
                        col.get(9),    // nomeDocente
                        col.get(10),   // cognomeDocente
                        col.get(8),    // emailDocente
                        col.get(11),   // dipartimentoDocente
                        "",            // descrizione (non presente in prenotazioni.csv)
                        ""             // fotoPath (non presente in prenotazioni.csv)
                );
                TipoAttivita tipo = parseTipoAttivita(col.get(12));
                String nomeAttivita = col.get(13);
                LocalDate data = LocalDate.parse(col.get(14).trim());
                LocalTime oraInizio = LocalTime.parse(col.get(15).trim());
                LocalTime oraFine = LocalTime.parse(col.get(16).trim());
                boolean ricorrente = Boolean.parseBoolean(col.get(17).trim());
                LocalDate dataFineRicorrenza = col.get(18).trim().isEmpty()
                        ? null
                        : LocalDate.parse(col.get(18).trim());

                lista.add(new Prenotazione(aula, docente, tipo, nomeAttivita, id, data, oraInizio, oraFine, ricorrente, dataFineRicorrenza));
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore lettura file prenotazioni: " + filePath, e);
        } catch (RuntimeException e) {
            throw new PersistenceException("Dati corrotti nel file prenotazioni: " + e.getMessage(), e);
        }
        return lista;
    }

    /**
     * @brief Scrive l'intera lista di prenotazioni sul file CSV sovrascrivendone il contenuto.
     *
     * @param lista Lista delle prenotazioni da serializzare su file.
     *
     * @throws PersistenceException In caso di errore di scrittura su file.
     */
    private void saveListToCsv(List<Prenotazione> lista) {
        Path path = Paths.get(filePath);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(CSV_HEADER);
            writer.newLine();
            for (Prenotazione p : lista) {
                Aula a = p.getAula();
                Docente d = p.getDocente();
                writer.write(escapeCsv(p.getId()) + SEPARATORE
                        + escapeCsv(a.getId()) + SEPARATORE
                        + escapeCsv(a.getNome()) + SEPARATORE
                        + escapeCsv(a.getCampus().getNome()) + SEPARATORE
                        + escapeCsv(a.getEdificio().getNome()) + SEPARATORE
                        + escapeCsv(a.getPiano().getNome()) + SEPARATORE
                        + a.getCapienza() + SEPARATORE
                        + a.isAgibile() + SEPARATORE
                        + escapeCsv(d.getEmail()) + SEPARATORE
                        + escapeCsv(d.getNome()) + SEPARATORE
                        + escapeCsv(d.getCognome()) + SEPARATORE
                        + escapeCsv(d.getDipartimento()) + SEPARATORE
                        + escapeCsv(formatTipoAttivita(p.getTipoAttivita())) + SEPARATORE
                        + escapeCsv(p.getNomeAttivita()) + SEPARATORE
                        + p.getData().toString() + SEPARATORE
                        + p.getOraInizio().toString() + SEPARATORE
                        + p.getOraFine().toString() + SEPARATORE
                        + p.isRicorrente() + SEPARATORE
                        + (p.getDataFineRicorrenza() != null ? p.getDataFineRicorrenza().toString() : ""));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore scrittura file prenotazioni: " + filePath, e);
        }
    }
    
    /*  -------------------- METODI PER LA GESTIONE DELLE ATTIVITÀ DAL/NEL CSV --------------------  */

    /**
     * @brief Converte la rappresentazione testuale letta dal CSV nella corrispondente costante TipoAttivita.
     *
     * @param attivita Stringa rappresentante il tipo di attività.
     *
     * @return La costante TipoAttivita corrispondente.
     */
    private TipoAttivita parseTipoAttivita(String attivita) {
       if (attivita == null || attivita.trim().isEmpty()) {
            throw new DatiNonValidiException("Tipo attività mancante nel CSV.");
        }
        return TipoAttivita.valueOf(attivita.trim().toUpperCase(Locale.ROOT));
    }

     /**
     * @brief Serializza l'attività in formato testuale per la scrittura su CSV.
     *
     * @param attivita  La costante TipoAttivita da serializzare..
     * 
     * @return Stringa formattata pronta per essere salvata nella colonna CSV.
     */
    private String formatTipoAttivita(TipoAttivita attivita) {
        return attivita != null ? attivita.name() : "";
    }
    
    /**
     * @brief Protegge una stringa per la scrittura sicura all'interno di una cella CSV.
     *
     * @details Se il valore passato è nullo restituisce la stringa vuota. Verifica la presenza
     * di caratteri speciali che comprometterebbero la struttura del file (il carattere
     * `SEPARATORE`, i doppi apici `"`, o i caratteri di fine riga `\n` e `\r`): se assenti
     * restituisce la stringa invariata; in caso contrario racchiude il valore tra doppi apici
     * esterni e raddoppia ogni doppio apice interno.
     *
     * @param value La stringa grezza da serializzare nella colonna CSV.
     *
     * @return La stringa formattata per il CSV, oppure `""` se `value` è `null`.
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }

        // Verifica se il valore contiene caratteri speciali del CSV (; " \n \r)
        boolean mustQuote = value.indexOf(SEPARATORE) >= 0 
                || value.indexOf('"') >= 0 
                || value.indexOf('\n') >= 0 
                || value.indexOf('\r') >= 0;

        if (!mustQuote) {
            return value;
        }

        // Racchiude tra doppi apici e raddoppia eventuali doppi apici interni
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /**
     * @brief Esegue il parsing di una singola riga CSV suddividendola nei rispettivi campi.
     *
     * @details Analizza la riga carattere per carattere mediante un automa a due stati (`inQuotes`),
     * gestendo correttamente eventuali campi racchiusi tra doppi apici, doppi apici escapati
     * (`""`), caratteri `SEPARATORE` contenuti all'interno di campi quotati e campi vuoti in coda.
     *
     * @param line La riga di testo letta dal file CSV (non null).
     *
     * @return La lista ordinata delle stringhe corrispondenti alle colonne estratte.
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