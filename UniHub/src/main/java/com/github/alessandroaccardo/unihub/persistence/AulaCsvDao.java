/**
 * @file AulaCsvDao.java
 * 
 * @brief Implementazione del DAO per la persistenza su file CSV dell'anagrafica delle aule.
 *
 * @details Realizza l'interfaccia generica Dao<Aula, String> per il salvataggio e la lettura
 * delle aule su file locale in formato CSV.
 * 
 * @see com.github.alessandroaccardo.unihub.persistence.Dao
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * @see com.github.alessandroaccardo.unihub.model.Campus
 * @see com.github.alessandroaccardo.unihub.exception.PersistenceException
 * 
 * @author Francesco D'Amora
 */
package com.github.alessandroaccardo.unihub.persistence;

import com.github.alessandroaccardo.unihub.exception.DatiNonValidiException;
import com.github.alessandroaccardo.unihub.exception.EntitaGiaEsistenteException;
import com.github.alessandroaccardo.unihub.exception.EntitaNonTrovataException;
import com.github.alessandroaccardo.unihub.exception.PersistenceException;
import com.github.alessandroaccardo.unihub.model.Aula;
import com.github.alessandroaccardo.unihub.model.Campus;
import com.github.alessandroaccardo.unihub.model.Edificio;
import com.github.alessandroaccardo.unihub.model.Piano;
import com.github.alessandroaccardo.unihub.model.Strumentazione;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * @class AulaCsvDao
 * 
 * @brief Componente di persistenza su file CSV per l'anagrafica delle aule dipartimentali.
 */
public class AulaCsvDao implements Dao<Aula, String> {
    private static final String DEFAULT_PATH = "aule.csv";
    private static final String HEADER = "id;nome;campus;edificio;piano;capienza;strumentazioni;agibile";
    private static final String DELIMITATORE_CAMPI = ";";
    private static final String DELIMITATORE_STRUMENTAZIONI = ",";

    private final Dao<Campus, String> strutturaDao;
    private final String filePath;
    
    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore di default legato al file "aule.csv".
     */
    public AulaCsvDao() {
        this(DEFAULT_PATH, null);
    }

    /**
     * @param strutturaDao
     * @brief Costruttore che accetta la dipendenza dal DAO delle strutture per il collegamento delle entità.
     */
    public AulaCsvDao(Dao<Campus, String> strutturaDao) {
        this(DEFAULT_PATH, strutturaDao);
    }

    /**
     * @brief Costruttore completo che accetta percorso custom e DAO strutture (utilizzato anche nei test JUnit).
     *
     * @param filePath Percorso del file CSV su disco.
     * @param strutturaDao DAO per il recupero delle strutture gerarchiche.
     *
     * @throws DatiNonValidiException Se il percorso del file è nullo o vuoto.
     */
    public AulaCsvDao(String filePath, Dao<Campus, String> strutturaDao) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DatiNonValidiException("Il percorso del file aule.csv non può essere nullo o vuoto.");
        }
        this.filePath = filePath.trim();
        this.strutturaDao = strutturaDao;
        
        createCsv(); // Garantisce l'esistenza fisica del file al primo avvio
    }

    /*  -------------------- METODI CRUD --------------------  */
    
    /**
     * @brief Memorizza un'aula nell'archivio CSV previa verifica di unicità del codice ID.
     *
     * @param aula L'oggetto Aula da salvare (non null).
     * 
     * @throws PersistenceException In caso di errori I/O di scrittura su disco.
     * @throws EntitaGiaEsistenteException Se il codice univoco dell'aula è già registrato.
     */
    @Override
    public void save(Aula aula) {
        if (aula == null) {
            throw new DatiNonValidiException("Impossibile salvare un'aula nulla.");
        }

        List<Aula> lista = loadListFromCsv();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equalsIgnoreCase(aula.getId())) {
                throw new EntitaGiaEsistenteException("Esiste già un'aula registrata con codice ID: " + aula.getId());
            }
        }

        lista.add(aula);
        saveListToCsv(lista);
    }

    /**
     * @brief Aggiorna i dati di un'aula esistente mantenendo il codice ID inalterato.
     *
     * @param aula L'oggetto Aula aggiornato (non null).
     * 
     * @throws PersistenceException In caso di errori di scrittura su file.
     * @throws EntitaNonTrovataException Se il codice dell'aula non risulta presente in archivio.
     */
    @Override
    public void update(Aula aula) {
        if (aula == null) {
            throw new DatiNonValidiException("Impossibile aggiornare un'aula nulla.");
        }

        List<Aula> lista = loadListFromCsv();
        boolean trovata = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equalsIgnoreCase(aula.getId())) {
                lista.set(i, aula);
                trovata = true;
                break;
            }
        }

        if (!trovata) {
            throw new EntitaNonTrovataException("Nessuna aula trovata con codice ID: " + aula.getId());
        }

        saveListToCsv(lista);
    }

    /**
     * @brief Rimuove un'aula dall'archivio CSV tramite il suo codice univoco.
     *
     * @param id Il codice identificativo dell'aula da eliminare.
     * 
     * @throws PersistenceException In caso di errori durante la riscrittura del file CSV.
     * @throws EntitaNonTrovataException Se il codice non corrisponde ad alcuna aula in archivio.
     */
    @Override
    public void delete(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new DatiNonValidiException("Il codice ID dell'aula da eliminare non può essere nullo o vuoto.");
        }

        String idNormalizzato = id.trim();
        List<Aula> lista = loadListFromCsv();
        boolean rimossa = false;
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equalsIgnoreCase(idNormalizzato)) {
                lista.remove(i);
                rimossa = true;
                break;
            }
        }

        if (!rimossa) {
            throw new EntitaNonTrovataException("Nessuna aula trovata con codice ID: " + idNormalizzato);
        }

        saveListToCsv(lista);
    }

    /**
     * @brief Cerca un'aula specifica nell'archivio CSV tramite il suo codice univoco.
     *
     * @param id Il codice dell'aula da cercare.
     * 
     * @return Optional contenente l'Aula se trovata, oppure Optional.empty() se inesistente.
     * @throws PersistenceException In caso di errore I/O di lettura.
     */
    @Override
    public Optional<Aula> findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return Optional.empty();
        }

        String idNormalizzato = id.trim();
        List<Aula> lista = loadListFromCsv();
        for (int i = 0; i < lista.size(); i++) {
            Aula aula = lista.get(i);
            if (aula.getId().equalsIgnoreCase(idNormalizzato)) {
                return Optional.of(aula);
            }
        }

        return Optional.empty();
    }

    /**
     * @brief Restituisce la lista completa di tutte le aule registrate nel file CSV.
     *
     * @return Lista di tutte le aule presenti in archivio.
     * 
     * @throws PersistenceException In caso di errore durante la lettura e parsing del file.
     */
    @Override
    public List<Aula> findAll() {
        return loadListFromCsv();
    }

    /*  -------------------- METODI PER LA GESTIONE DEL CSV --------------------  */
    
    /**
     * @brief Verifica l'esistenza del file su disco e lo inizializza con l'intestazione CSV se assente.
     */
    private void createCsv() {
        Path path = Paths.get(filePath);
        try {
            if (path.getParent() != null && !Files.exists(path.getParent())) {
                Files.createDirectories(path.getParent());
            }
            if (!Files.exists(path)) {
                try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                    writer.write(HEADER);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante l'inizializzazione del file CSV delle aule: " + filePath, e);
        }
    }

    /**
     * @brief Legge e ricostruisce la lista di oggetti Aula partendo dalle righe del file CSV.
     *
     * @return Lista delle aule lette dal file.
     * 
     * @throws PersistenceException In caso di errore di lettura o parsing.
     */
    private List<Aula> loadListFromCsv() {
        createCsv();
        Path path = Paths.get(filePath);
        List<Aula> lista = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String riga;
            boolean primaRiga = true;
            while ((riga = reader.readLine()) != null) {
                if (primaRiga) {
                    primaRiga = false;
                    if (riga.trim().equalsIgnoreCase(HEADER)) {
                        continue;
                    }
                }
                if (riga.trim().isEmpty()) {
                    continue;
                }

                String[] campi = riga.split(DELIMITATORE_CAMPI, -1);
                if (campi.length < 8) {
                    throw new PersistenceException("Riga CSV aula malformata: " + riga);
                }

                String id = campi[0].trim();
                String nome = campi[1].trim();
                String nomeCampus = campi[2].trim();
                String nomeEdificio = campi[3].trim();
                String nomePiano = campi[4].trim();

                int capienza;
                try {
                    capienza = Integer.parseInt(campi[5].trim());
                } catch (NumberFormatException e) {
                    throw new PersistenceException("Capienza non valida nel file CSV per l'aula " + id + ": " + campi[5], e);
                }

                Set<Strumentazione> strumentazioni = parseStrumentazioni(campi[6]);
                boolean agibile = Boolean.parseBoolean(campi[7].trim());

                Campus campus = risolviCampus(nomeCampus);
                Edificio edificio = risolviEdificio(campus, nomeEdificio);
                Piano piano = risolviPiano(edificio, nomePiano);

                lista.add(new Aula(campus, edificio, piano, nome, id, capienza, strumentazioni, agibile));
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante la lettura del file CSV delle aule: " + filePath, e);
        }

        return lista;
    }

    /**
     * @brief Scrive l'intera lista di aule sul file CSV sovrascrivendone il contenuto.
     *
     * @param lista Lista delle aule da serializzare su file.
     * 
     * @throws PersistenceException In caso di errore di scrittura su file.
     */
    private void saveListToCsv(List<Aula> lista) {
        createCsv();
        Path path = Paths.get(filePath);

        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (int i = 0; i < lista.size(); i++) {
                Aula aula = lista.get(i);
                String riga = escapeCsv(aula.getId()) + DELIMITATORE_CAMPI
                        + escapeCsv(aula.getNome()) + DELIMITATORE_CAMPI
                        + escapeCsv(aula.getCampus().getNome()) + DELIMITATORE_CAMPI
                        + escapeCsv(aula.getEdificio().getNome()) + DELIMITATORE_CAMPI
                        + escapeCsv(aula.getPiano().getNome()) + DELIMITATORE_CAMPI
                        + aula.getCapienza() + DELIMITATORE_CAMPI
                        + formatStrumentazioni(aula.getStrumentazioni()) + DELIMITATORE_CAMPI
                        + aula.isAgibile();
                writer.write(riga);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new PersistenceException("Errore durante la scrittura del file CSV delle aule: " + filePath, e);
        }
    }
    
    /*  -------------------- METODI PER LA GESTIONE DELLE STRUMENTAZIONI DAL/NEL CSV --------------------  */

    /**
     * @brief Deserializza l'insieme delle dotazioni strumentali dalla rappresentazione testuale CSV.
     *
     * @param strumentazioni Stringa contenente le costanti Strumentazione separate da virgola.
     * 
     * @return Set di Strumentazione corrispondenti.
     */
    private Set<Strumentazione> parseStrumentazioni(String strumentazioni) {
        Set<Strumentazione> risultato = EnumSet.noneOf(Strumentazione.class);
        if (strumentazioni == null || strumentazioni.trim().isEmpty()) {
            return risultato;
        }

        String[] tokens = strumentazioni.trim().split(DELIMITATORE_STRUMENTAZIONI);
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i].trim();
            if (!token.isEmpty()) {
                try {
                    risultato.add(Strumentazione.valueOf(token));
                } catch (IllegalArgumentException e) {
                    throw new PersistenceException("Strumentazione non valida nel file CSV: " + token, e);
                }
            }
        }

        return risultato;
    }

    /**
     * @brief Serializza l'insieme delle dotazioni strumentali in formato testuale per la scrittura su CSV.
     *
     * @param strumentazioni Insieme delle dotazioni strumentali dell'aula.
     * 
     * @return Stringa formattata pronta per essere salvata nella colonna CSV.
     */
    private String formatStrumentazioni(Set<Strumentazione> strumentazioni) {
        if (strumentazioni == null || strumentazioni.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        Iterator<Strumentazione> it = strumentazioni.iterator();
        while (it.hasNext()) {
            sb.append(it.next().name());
            if (it.hasNext()) {
                sb.append(DELIMITATORE_STRUMENTAZIONI);
            }
        }
        return sb.toString();
    }

    
    /**
     * @brief Risolve un'istanza di Campus a partire dalla sua denominazione.
     *
     * @details Se il riferimento a {@code strutturaDao} è disponibile, tenta prima il recupero
     * diretto tramite {@code findById(nomeCampus)} e, in caso di esito negativo, effettua un
     * controllo di ripiego scorrendo tutti i campus con confronto case-insensitive.
     * Se il campus non risulta presente in archivio (o se {@code strutturaDao} è nullo),
     * istanzia e restituisce un nuovo oggetto {@code Campus} senza persisterlo.
     *
     * @param nomeCampus La denominazione del campus da risolvere (non null, non vuota).
     *
     * @return L'istanza di {@code Campus} recuperata dal DAO oppure una nuova istanza.
     *
     * @throws DatiNonValidiException Se {@code nomeCampus} è nullo o vuoto al momento della
     * eventuale creazione di un nuovo {@code Campus}.
     * @throws PersistenceException Se l'interrogazione di {@code strutturaDao} fallisce per errori di I/O.
     */
    private Campus risolviCampus(String nomeCampus) {
        if (strutturaDao != null) {
            Optional<Campus> campusOpt = strutturaDao.findById(nomeCampus);
            if (campusOpt.isPresent()) {
                return campusOpt.get();
            }
            List<Campus> tuttiCampus = strutturaDao.findAll();
            for (int i = 0; i < tuttiCampus.size(); i++) {
                if (tuttiCampus.get(i).getNome().equalsIgnoreCase(nomeCampus)) {
                    return tuttiCampus.get(i);
                }
            }
        }
        return new Campus(nomeCampus);
    }

    
    /**
     * @brief Risolve un'istanza di Edificio all'interno del Campus specificato.
     *
     * @details Ricerca l'edificio nella collezione del {@code campus} passato come argomento
     * mediante confronto case-insensitive; se non è presente, ne istanzia uno nuovo senza
     * aggiungerlo al campus.
     *
     * @param campus Il {@code Campus} genitore in cui ricercare l'edificio (non null).
     * @param nomeEdificio La denominazione dell'edificio da risolvere (non null, non vuota).
     *
     * @return L'istanza di {@code Edificio} esistente nel campus oppure una nuova istanza.
     *
     * @throws DatiNonValidiException Se {@code nomeEdificio} è nullo o vuoto al momento della
     * eventuale creazione di un nuovo {@code Edificio}.
     */
    private Edificio risolviEdificio(Campus campus, String nomeEdificio) {
        Optional<Edificio> edificioOpt = campus.getEdificio(nomeEdificio);
        if (edificioOpt.isPresent()) {
            return edificioOpt.get();
        }
        return new Edificio(nomeEdificio);
    }

    /**
     * @brief Risolve un'istanza di Piano all'interno dell'Edificio specificato.
     *
     * @details Ricerca il piano nella collezione dell'{@code edificio} passato come argomento
     * mediante confronto case-insensitive; se non è presente, ne istanzia uno nuovo senza
     * aggiungerlo all'edificio.
     *
     * @param edificio L'{@code Edificio} genitore in cui ricercare il piano (non null).
     * @param nomePiano La denominazione del piano da risolvere (non null, non vuota).
     *
     * @return L'istanza di {@code Piano} esistente nell'edificio oppure una nuova istanza.
     *
     * @throws DatiNonValidiException Se {@code nomePiano} è nullo o vuoto al momento della
     * eventuale creazione di un nuovo {@code Piano}.
     */
    private Piano risolviPiano(Edificio edificio, String nomePiano) {
        Optional<Piano> pianoOpt = edificio.getPiano(nomePiano);
        if (pianoOpt.isPresent()) {
            return pianoOpt.get();
        }
        return new Piano(nomePiano);
    }

    /**
     * @brief "Sanitizza" una stringa prima della scrittura in una cella CSV.
     *
     * @details Gestisce in sicurezza eventuali valori nulli restituendo la stringa vuota.
     * Sostituisce ogni occorrenza di {@code DELIMITATORE_CAMPI} con uno spazio singolo e rimuove
     * gli spazi bianchi ai margini tramite {@code trim()}, evitando l'alterazione del numero
     * di colonne nel file CSV.
     *
     * @param valore Il testo grezzo da formattare per la serializzazione su CSV.
     *
     * @return La stringa sanitizzata, oppure {@code ""} se {@code valore} è nullo.
     */
    private String escapeCsv(String valore) {
        if (valore == null) {
            return "";
        }
        return valore.replace(DELIMITATORE_CAMPI, " ").trim();
    }
    
}