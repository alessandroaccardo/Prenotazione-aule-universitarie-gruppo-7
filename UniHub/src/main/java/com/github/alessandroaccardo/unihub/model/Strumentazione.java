 /**
 * @file Strumentazione.java
 * 
 * @brief Definizione dell'enumerazione per le dotazioni strumentali disponibili nelle aule.
 * 
 * @details Rappresenta l'insieme finito delle apparecchiature tecniche e multimediali associabili
 * a un'aula universitaria (Proiettore, Impianto audio, Prese elettriche), fornendo una
 * rappresentazione testuale formattata per i componenti dell'interfaccia grafica.
 * 
 * @see com.github.alessandroaccardo.unihub.model.Aula
 * 
 * @author Francesca Catena
 */
package com.github.alessandroaccardo.unihub.model;

/**
 * @enum Strumentazione
 * 
 * @brief Enumerazione delle dotazioni strumentali delle aule didattiche.
 * 
 * @details Ogni costante incapsula la propria descrizione testuale leggibile, restituita
 * nativamente dal metodo toString() per popolare checkbox, menu a tendina e schede
 * di dettaglio nell'interfaccia grafica.
 */
public enum Strumentazione {
    PROIETTORE("Proiettore"),
    IMPIANTO_AUDIO("Impianto audio"),
    PRESE_ELETTRICHE("Prese elettriche");

    private final String strumentazione;

    /*  -------------------- COSTRUTTORI --------------------  */
    
    /**
     * @brief Costruttore privato dell'enumerazione.
     * 
     * @param strumentazione L'etichetta testuale leggibile associata alla dotazione strumentale.
     */
    Strumentazione(String strumentazione) {
        this.strumentazione = strumentazione;
    }

    /*  -------------------- GETTER --------------------  */
    
    /**
     * @brief Restituisce la descrizione formattata della dotazione strumentale.
     * 
     * @return La stringa contenente il nome leggibile della dotazione (es. "Impianto audio").
     */
    public String getStrumentazione() {
        return strumentazione;
    }
    
    /*  -------------------- OVERRIDE --------------------  */

    /**
     * @brief Restituisce la rappresentazione testuale della strumentazione per l'interfaccia grafica.
     * 
     * @details Invocato automaticamente dai componenti grafici per mostrare il nome
     * della dotazione all'operatore della segreteria didattica.
     * 
     * @return La descrizione formattata della dotazione strumentale.
     */
    @Override
    public String toString() {
        return strumentazione;
    }
}
