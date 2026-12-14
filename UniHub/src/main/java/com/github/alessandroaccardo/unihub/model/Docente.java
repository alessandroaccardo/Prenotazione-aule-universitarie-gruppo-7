/**
 * @file Docente.java
 * 
 * @brief Definizione della classe entità Docente per l'anagrafica dei docenti universitari.
 * 
 * @details Modella un singolo docente dell'ateneo, gestendone l'indirizzo e-mail istituzionale univoco
 * e immutabile, i dati anagrafici obbligatori (nome, cognome) con validazione sintattica,
 * le informazioni professionali facoltative (dipartimento, descrizione, percorso foto profilo)
 * e l'ordinamento alfabetico naturale.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException;
import com.github.alessandroaccardo.unihub.exception.FormatoEmailNonValidoException;
import java.util.Objects;

/**
 * @class Docente
 *
 * @brief Entità che rappresenta un docente registrato nel sistema UniHub.
 *
 * @details Garantisce che l'indirizzo e-mail istituzionale (@unisa.it) funga da chiave
 * primaria immutabile (normalizzata in minuscolo) su cui si basano equals() e hashCode()
 * in modalità case-insensitive. Esegue la validazione sintattica dei campi obbligatori
 * (nome, cognome, e-mail) e normalizza a stringa vuota i campi facoltativi non valorizzati.
 */
public class Docente {
    
    /* Espressione regolare per la validazione di nome e cognome (lettere, accenti, spazi, apostrofi). */
    private static final String REGEX_NOME_COGNOME = "^[a-zA-ZÀ-ÿ'\\s]+$";

    /* Espressione regolare per la validazione del formato e-mail istituzionale @unisa.it . */
    private static final String REGEX_EMAIL = "^[a-zA-Z0-9._-]+@unisa\\.it$";
    
    private String nome;
    private String cognome;
    private final String email; // Non modificabile in quanto funge da ID univoco
    private String dipartimento;
    private String descrizione;
    private String fotoPath;
    
    /*  -------------------- COSTRUTTORI --------------------  */

    /**
     * @brief Costruttore completo per l'inizializzazione di un nuovo Docente.
     * 
     * @details Valida sintatticamente i campi obbligatori (nome, cognome, email istituzionale)
     * e normalizza gli eventuali campi facoltativi (dipartimento, descrizione, percorsoFoto).
     * 
     * @param nome Nome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param cognome Cognome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param email Indirizzo e-mail istituzionale univoco.
     * @param dipartimento Dipartimento di appartenenza (facoltativo, può essere null o vuoto).
     * @param descrizione Note descrittive sul docente (facoltativo, può essere null o vuoto).
     * @param fotoPath Percorso sul file system dell'immagine profilo (facoltativo, può essere null o vuoto).
     * 
     * @throws FormatoEmailNonValidoException Se email non rispetta i vincoli sintattici.
     * @throws CaratteriNonValidiException Se nome non rispetta i vincoli sintattici.
     * @throws CaratteriNonValidiException Se cognome non rispetta i vincoli sintattici.
     */
    public Docente(String nome, String cognome, String email, String dipartimento, String descrizione, String fotoPath) {
        if (nome == null || !nome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel nome docente: campo null o caratteri speciali vietati.");
        }
        if (cognome == null || !cognome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel cognome docente: campo null o caratteri speciali vietati.");
        }
        if (email == null || !email.trim().toLowerCase().matches(REGEX_EMAIL)) {
            throw new FormatoEmailNonValidoException("Formato e-mail non valido: campo vuoto o caratteri speciali vietati.");
        }
        
        this.nome = nome.trim();
        this.cognome = cognome.trim();
        this.email = email.trim().toLowerCase();    // Salviamo l'e-mail in minuscolo, eliminando gli spazi in eccesso
        this.dipartimento = (dipartimento != null) ? dipartimento.trim() : "";  // Assegna stringa vuota se non viene inserito
        this.descrizione = (descrizione != null) ? descrizione.trim() : "";
        this.fotoPath = (fotoPath != null) ? fotoPath.trim() : "";
    }
    
    
    /**
     * @brief Costruttore di convenienza per l'inizializzazione di un Docente con i soli dati obbligatori.
     *
     * @details Inizializza le informazioni essenziali dell'anagrafica docente delegando al costruttore completo
     * ed impostando a stringa vuota ("") i campi facoltativi (dipartimento, descrizione, fotoPath).
     *
     * @param nome Nome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param cognome Cognome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param email Indirizzo e-mail istituzionale univoco (@unisa.it).
     *
     * @throws FormatoEmailNonValidoException Se l'e-mail non rispetta i vincoli sintattici del formato istituzionale.
     * @throws CaratteriNonValidiException Se il nome o il cognome risultano nulli o contengono caratteri non ammessi.
     */
    public Docente(String nome, String cognome, String email) {
        this(nome, cognome, email, "", "", "");
    }

    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce il nome del docente.
     * 
     * @return La stringa contenente il nome.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * 
     * @return La stringa contenente il cognome.
     */
    public String getCognome() {
        return cognome;
    }
    
    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale univoco del docente.
     * 
     * @return La stringa contenente l'e-mail istituzionale in minuscolo.
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * @brief Restituisce il dipartimento di appartenenza del docente.
     * 
     * @return Il nome del dipartimento, oppure null se non specificato.
     */
    public String getDipartimento() {
        return dipartimento;
    }
    
    /**
     * @brief Restituisce la descrizione o note professionali del docente.
     * 
     * @return La stringa descrittiva, oppure null se non presente.
     */
    public String getDescrizione() {
        return descrizione;
    }
    
    /**
     * @brief Restituisce il percorso sul file system dell'immagine profilo del docente.
     * 
     * @return Il path dell'immagine profilo, oppure null se non impostata.
     */
    public String getFotoPath() {
        return fotoPath;
    }
    
    /*  -------------------- SETTER --------------------  */
    
    /**
     * @brief Aggiorna il nome del docente previa validazione sintattica.
     * 
     * @param nome Il nuovo nome (non null, non vuoto, solo lettere, spazi e apostrofi).
     * 
     * @throws CaratteriNonValidiException Se il nome è vuoto o contiene numeri/simboli non ammessi.
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty() || !nome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel nome docente: campo vuoto, null o caratteri speciali vietati.");
        }
        
        this.nome = nome.trim();
    }

    /**
     * @brief Aggiorna il cognome del docente previa validazione sintattica.
     * 
     * @param cognome Il nuovo cognome (non null, non vuoto, solo lettere, spazi e apostrofi).
     * 
     * @throws CaratteriNonValidiException Se il cognome è vuoto o contiene numeri/simboli non ammessi.
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.trim().isEmpty() || !cognome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel cognome docente: campo vuoto, null o caratteri speciali vietati.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Aggiorna il dipartimento di appartenenza del docente.
     * 
     * @param dipartimento Il nuovo dipartimento (se null o vuoto viene memorizzato come null).
     */
    public void setDipartimento(String dipartimento) {
        this.dipartimento = (dipartimento == null || dipartimento.trim().isEmpty()) ? "" : dipartimento.trim();
    }

    /**
     * @brief Aggiorna la descrizione del docente.
     * 
     * @param descrizione La nuova descrizione (se null o vuota viene memorizzata come null).
     */
    public void setDescrizione(String descrizione) {
        this.descrizione = (descrizione == null || descrizione.trim().isEmpty()) ? "" : descrizione.trim();
    }

    /**
     * @brief Aggiorna il percorso dell'immagine profilo del docente.
     * 
     * @param fotoPath Il nuovo path del file immagine (se null o vuoto viene memorizzato come null).
     */
    public void setFotoPath(String fotoPath) {
        this.fotoPath = (fotoPath == null || fotoPath.trim().isEmpty()) ? "" : fotoPath.trim();
    }
    
    /*  -------------------- OVERRIDE --------------------  */
    
    /**
     * @brief Verifica l'uguaglianza logica tra due docenti basandosi sull'e-mail istituzionale.
     * 
     * @param o L'oggetto da confrontare.
     * 
     * @return true se le e-mail istituzionali coincidono (case-insensitive); false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Docente docente = (Docente) o;
        return email.equalsIgnoreCase(docente.email);
    }

    /**
     * @brief Calcola l'hashCode del docente basandosi sull'e-mail istituzionale.
     * 
     * @return Il codice hash del docente.
     */
    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase());
    }

    /**
     * @brief Restituisce la rappresentazione testuale del docente per i componenti grafici.
     * 
     * @return Una stringa nel formato "Cognome Nome (email)" (es. "Rossi Mario (m.rossi@unisa.it)").
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
    
}

