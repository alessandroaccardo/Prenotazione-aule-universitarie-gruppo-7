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
import java.io.Serializable;
import java.util.Objects;

/**
 * @class Docente
 * @brief Entità che rappresenta un docente registrato nel sistema UniHub.
 * 
 * @details Garantisce che l'indirizzo e-mail istituzionale funga da chiave primaria immutabile
 * e implementa Comparable<Docente> per l'ordinamento alfabetico predefinito
 * per cognome e nome . Implementa Serializable per la persistenza su file locale.
 */
public class Docente implements Serializable, Comparable<Docente> {
    
    /** Espressione regolare per la validazione di nome e cognome (lettere, accenti, spazi, apostrofi). */
    private static final String REGEX_NOME_COGNOME = "^[a-zA-ZÀ-ÿ'\\s]+$";

    /** Espressione regolare per la validazione del formato e-mail istituzionale @unisa.it . */
    private static final String REGEX_EMAIL = "^[a-zA-Z0-9._%+-]+@unisa\\.it$";

    private final String email;
    private String nome;
    private String cognome;
    private String dipartimento;
    private String descrizione;
    private String percorsoFoto;

    /**
     * @brief Costruttore completo per l'inizializzazione di un nuovo Docente.
     * 
     * @details Valida sintatticamente i campi obbligatori (nome, cognome, email istituzionale)
     * e normalizza gli eventuali campi facoltativi (dipartimento, descrizione, percorsoFoto).
     * 
     * @param[in] email Indirizzo e-mail istituzionale univoco (deve terminare con @unisa.it).
     * @param[in] nome Nome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param[in] cognome Cognome del docente (non vuoto, solo caratteri alfabetici, spazi o apostrofi).
     * @param[in] dipartimento Dipartimento di appartenenza (facoltativo, può essere null o vuoto).
     * @param[in] descrizione Note descrittive sul docente (facoltativo, può essere null o vuoto).
     * @param[in] percorsoFoto Percorso sul file system dell'immagine profilo (facoltativo, può essere null o vuoto).
     * 
     * @throws FormatoEmailNonValidoException Se email, nome o cognome non rispettano i vincoli sintattici.
     */
    public Docente(String email, String nome, String cognome, String dipartimento, String descrizione, String percorsoFoto) {
        if (email == null || !email.trim().toLowerCase().matches(REGEX_EMAIL)) {
            throw new FormatoEmailNonValidoException("Formato e-mail non valido: deve essere un indirizzo @unisa.it.");
        }
        this.email = email.trim().toLowerCase();

        setNome(nome);
        setCognome(cognome);
        setDipartimento(dipartimento);
        setDescrizione(descrizione);
        setPercorsoFoto(percorsoFoto);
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
     * @brief Restituisce il nome del docente.
     * 
     * @return La stringa contenente il nome.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome del docente previa validazione sintattica.
     * 
     * @param[in] nome Il nuovo nome (non null, non vuoto, solo lettere, spazi e apostrofi).
     * 
     * @throws CaratteriNonValidiException Se il nome è vuoto o contiene numeri/simboli non ammessi.
     */
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty() || !nome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel nome del docente.");
        }
        this.nome = nome.trim();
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
     * @brief Aggiorna il cognome del docente previa validazione sintattica.
     * 
     * @param[in] cognome Il nuovo cognome (non null, non vuoto, solo lettere, spazi e apostrofi).
     * 
     * @throws CaratteriNonValidiException Se il cognome è vuoto o contiene numeri/simboli non ammessi.
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.trim().isEmpty() || !cognome.trim().matches(REGEX_NOME_COGNOME)) {
            throw new CaratteriNonValidiException("Caratteri non validi nel cognome del docente.");
        }
        this.cognome = cognome.trim();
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
     * @brief Aggiorna il dipartimento di appartenenza del docente.
     * 
     * @param[in] dipartimento Il nuovo dipartimento (se null o vuoto viene memorizzato come null).
     */
    public void setDipartimento(String dipartimento) {
        this.dipartimento = (dipartimento == null || dipartimento.trim().isEmpty()) ? null : dipartimento.trim();
    }

    /**
     * @brief Restituisce la descrizione o note professionali del docente.
     * @return La stringa descrittiva, oppure null se non presente.
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * @brief Aggiorna la descrizione del docente.
     * 
     * @param[in] descrizione La nuova descrizione (se null o vuota viene memorizzata come null).
     */
    public void setDescrizione(String descrizione) {
        this.descrizione = (descrizione == null || descrizione.trim().isEmpty()) ? null : descrizione.trim();
    }

    /**
     * @brief Restituisce il percorso sul file system dell'immagine profilo del docente.
     * 
     * @return Il path dell'immagine profilo, oppure null se non impostata.
     */
    public String getPercorsoFoto() {
        return percorsoFoto;
    }

    /**
     * @brief Aggiorna il percorso dell'immagine profilo del docente.
     * 
     * @param[in] percorsoFoto Il nuovo path del file immagine (se null o vuoto viene memorizzato come null).
     */
    public void setPercorsoFoto(String percorsoFoto) {
        this.percorsoFoto = (percorsoFoto == null || percorsoFoto.trim().isEmpty()) ? null : percorsoFoto.trim();
    }

    /**
     * @brief Confronta due docenti per l'ordinamento alfabetico crescente (cognome, poi nome).
     * 
     * @details Implementa il criterio di ordinamento predefinito.
     * 
     * @param[in] altro Il docente da confrontare.
     * 
     * @return Un valore negativo, zero o positivo in base all'ordine alfabetico case-insensitive.
     */
    @Override
    public int compareTo(Docente altro) {
        int cmpCognome = this.cognome.compareToIgnoreCase(altro.cognome);
        if (cmpCognome != 0) {
            return cmpCognome;
        }
        return this.nome.compareToIgnoreCase(altro.nome);
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due docenti basandosi sull'e-mail istituzionale.
     * 
     * @param[in] o L'oggetto da confrontare.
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
     * @brief Restituisce la rappresentazione testuale del docente per i componenti JavaFX.
     * 
     * @return Una stringa nel formato "Cognome Nome (email)" (es. "Rossi Mario (m.rossi@unisa.it)").
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " (" + email + ")";
    }
}

