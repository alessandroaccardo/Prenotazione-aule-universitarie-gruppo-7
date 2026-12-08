 /**
 * @file TipoAttivita.java
 * 
 * @brief Definizione dell'enumerazione per le tipologie di attività didattiche e accademiche prenotabili.
 * 
 * @details Rappresenta l'insieme finito delle categorie di eventi supportati dal sistema UniHub
 * (es. Lezione, Esame, Seminario, Convegno, Laurea), fornendo una rappresentazione
 * testuale leggibile per i componenti dell'interfaccia grafica.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

/**
 * @enum TipoAttivita
 * 
 * @brief Enumerazione delle tipologie di attività associabili a una prenotazione.
 * 
 * @details Ogni costante incapsula la propria descrizione testuale formattata, restituita
 * nativamente dal metodo toString() per popolare direttamente menu a tendina
 * e tabelle nella GUI senza necessità di convertitori aggiuntivi.
 */
public enum TipoAttivita {
    LEZIONE("Lezione"),
    ESAME("Esame"),
    SEMINARIO("Seminario"),
    CONVEGNO("Convegno"),
    LAUREA("Laurea"),
    ALTRO("Altro");

    private final String attivita;

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore privato dell'enumerazione.
     * 
     * @param attivita L'etichetta testuale leggibile associata alla tipologia di attività.
     */
    TipoAttivita(String attivita) {
        this.attivita = attivita;
    }
    
    /*  -------------------- GETTER --------------------  */

    /**
     * @brief Restituisce la descrizione formattata dell'attività.
     * 
     * @return La stringa contenente il nome leggibile dell'attività (es. "Lezione").
     */
    public String getAttivita() {
        return attivita;
    }

    /*  -------------------- OVERRIDE --------------------  */
    
    /**
     * @brief Restituisce la rappresentazione testuale dell'attività per l'interfaccia grafica.
     * 
     * @return La descrizione formattata dell'attività.
     */
    @Override
    public String toString() {
        return attivita;
    }
    
}
