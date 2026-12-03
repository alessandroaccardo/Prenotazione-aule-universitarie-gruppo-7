 /**
 * @file Attivita.java
 * @brief Definizione dell'enumerazione per le tipologie di attività didattiche e accademiche prenotabili.
 * 
 * Rappresenta l'insieme finito delle categorie di eventi supportati dal sistema UniHub
 * (es. Lezione, Esame, Seminario, Convegno, Laurea), fornendo una rappresentazione
 * testuale leggibile per i componenti dell'interfaccia grafica JavaFX.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Prenotazione
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

/**
 * @enum Attivita
 * @brief Enumerazione delle tipologie di attività associabili a una prenotazione.
 * 
 * @details Ogni costante incapsula la propria descrizione testuale formattata, restituita
 * nativamente dal metodo toString() per popolare direttamente menu a tendina (ComboBox)
 * e tabelle (TableView) nella GUI senza necessità di convertitori aggiuntivi.
 * 
 */
public enum TipoAttivita {
    LEZIONE("Lezione"),
    ESAME("Esame"),
    SEMINARIO("Seminario"),
    CONVEGNO("Convegno"),
    LAUREA("Laurea"),
    ALTRO("Altro");

    private final String descrizione;

    /**
     * @brief Costruttore privato dell'enumerazione.
     * 
     * @param[in] descrizione L'etichetta testuale leggibile associata alla tipologia di attività.
     */
    TipoAttivita(String descrizione) {
        this.descrizione = descrizione;
    }

    /**
     * @brief Restituisce la descrizione formattata dell'attività.
     * 
     * @return La stringa contenente il nome leggibile dell'attività (es. "Lezione").
     */
    public String getDescrizione() {
        return descrizione;
    }

    /**
     * @brief Restituisce la rappresentazione testuale dell'attività per l'interfaccia grafica.
     * 
     * @return La descrizione formattata dell'attività.
     */
    @Override
    public String toString() {
        return descrizione;
    }
}


