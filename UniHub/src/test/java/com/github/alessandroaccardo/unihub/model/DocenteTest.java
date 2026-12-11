/**
 * @file DocenteTest.java
 *
 * @brief Suite di unit test Black-Box per la classe di dominio Docente.
 *
 * @details Verifica il comportamento pubblico di Docente esclusivamente tramite tecniche
 * di Black-Box Testing (Equivalence Testing e Boundary Testing) basate sulla specifica:
 * - Nome e cognome: caratteri alfabetici validi (inclusi accenti, spazi e apostrofi),
 *   normalizzazione ai margini e rifiuto di null, stringhe vuote, cifre o simboli.
 * - E-mail istituzionale: formato @unisa.it valido, normalizzazione in minuscolo con trim,
 *   e rifiuto di null, stringhe vuote, sintassi errata o domini esterni.
 * - Campi facoltativi (dipartimento, descrizione, fotoPath): valori testuali validi e
 *   normalizzazione a stringa vuota ("") per null, "" e soli spazi.
 * - Uguaglianza logica e rappresentazione testuale (equals, hashCode, toString).
 *
 * @see com.github.alessandroaccardo.unihub.model.Docente
 * 
 * @author Alessandro Accardo
 */
package com.github.alessandroaccardo.unihub.model;

import com.github.alessandroaccardo.unihub.exception.CaratteriNonValidiException;
import com.github.alessandroaccardo.unihub.exception.FormatoEmailNonValidoException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @class DocenteTest
 *
 * @brief Classe di test JUnit 5 (approccio Black-Box) per l'entità Docente.
 */
public class DocenteTest {

    private Docente docenteDefault;

    public DocenteTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    /**
     * @brief Inizializza la test fixture prima di ogni singolo caso di test.
     */
    @BeforeEach
    public void setUp() {
        docenteDefault = new Docente(
                "Mario",
                "Rossi",
                "m.rossi@unisa.it",
                "DIEM",
                "Docente di Ingegneria del Software",
                "/img/rossi.png"
        );
    }

    /**
     * @brief Ripristina i riferimenti della fixture al termine di ogni test.
     */
    @AfterEach
    public void tearDown() {
        docenteDefault = null;
    }

    /**
     * @brief Verifica il metodo getNome() su caso tipico, caratteri speciali ammessi e normalizzazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + Boundary Testing (accenti, apostrofi, spazi ai margini).
     * - Partizioni/Confini: Nome standard ("Mario"); nome con spazi esterni e accento ("  Niccolò  ");
     *   nome composto con apostrofo ("Gian D'Angelo").
     * - Oracolo: getNome() restituisce "Mario", "Niccolò" e "Gian D'Angelo".
     */
    @Test
    public void testGetNome() {
        // Arrange
        Docente docenteConAccentoESpazi = new Docente("  Niccolò  ", "Bianchi", "n.bianchi@unisa.it");
        Docente docenteConApostrofo = new Docente("Gian D'Angelo", "Verdi", "g.dangelo@unisa.it");

        // Act & Assert
        assertEquals("Mario", docenteDefault.getNome());
        assertEquals("Niccolò", docenteConAccentoESpazi.getNome());
        assertEquals("Gian D'Angelo", docenteConApostrofo.getNome());
    }

    /**
     * @brief Verifica il metodo getCognome() su caso tipico, cognomi composti e normalizzazione.
     *
     * @details
     * - Tecniche: Equivalence Testing (classe valida) + Boundary Testing (apostrofi, spazi interni ed esterni).
     * - Partizioni/Confini: Cognome standard ("Rossi"); cognome con spazi esterni e apostrofo ("  D'Amico  ");
     *   cognome composto ("De Luca").
     * - Oracolo: getCognome() restituisce "Rossi", "D'Amico" e "De Luca".
     */
    @Test
    public void testGetCognome() {
        // Arrange
        Docente docenteApostrofo = new Docente("Anna", "  D'Amico  ", "a.damico@unisa.it");
        Docente docenteComposto = new Docente("Luca", "De Luca", "l.deluca@unisa.it");

        // Act & Assert
        assertEquals("Rossi", docenteDefault.getCognome());
        assertEquals("D'Amico", docenteApostrofo.getCognome());
        assertEquals("De Luca", docenteComposto.getCognome());
    }

    /**
     * @brief Verifica il metodo getEmail() e la validazione dell'e-mail istituzionale in costruzione.
     *
     * @details
     * - Tecniche: Equivalence Testing (formati validi vs non validi) + Boundary Testing (maiuscole, trim,
     *   caratteri ammessi nella parte locale, dominio errato, null e stringa vuota).
     * - Partizioni/Confini: E-mail valida ("m.rossi@unisa.it"); e-mail con maiuscole e spazi
     *   ("  M.Rossi_1-2@UNISA.IT  "); e-mail nulle, vuote, prive di prefisso, con dominio esterno ("@gmail.com")
     *   o caratteri non ammessi ("mario rossi@unisa.it").
     * - Oracolo: Restituisce l'e-mail normalizzata in minuscolo per i casi validi; lancia
     *   FormatoEmailNonValidoException per tutti i casi non validi.
     */
    @Test
    public void testGetEmail() {
        // Arrange
        Docente docenteMaiuscolo = new Docente("Mario", "Rossi", "  M.Rossi_1-2@UNISA.IT  ");

        // Act & Assert (classi valide / normalizzazione)
        assertEquals("m.rossi@unisa.it", docenteDefault.getEmail());
        assertEquals("m.rossi_1-2@unisa.it", docenteMaiuscolo.getEmail());

        // Act & Assert (classi non valide / boundary)
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", null));
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", ""));
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", "   "));
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", "@unisa.it"));
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", "m.rossi@gmail.com"));
        assertThrows(FormatoEmailNonValidoException.class, () -> new Docente("Mario", "Rossi", "mario rossi@unisa.it"));
    }

    /**
     * @brief Verifica il metodo getDipartimento() su valore impostato, costruttore ridotto e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (valorizzato vs assente) + Boundary Testing (null e spazi ai margini).
     * - Partizioni/Confini: Dipartimento valido ("DIEM"); costruttore a 3 parametri; dipartimento null;
     *   dipartimento con spazi esterni ("  DISA-MIS  ").
     * - Oracolo: Restituisce il valore trimmato se presente, oppure "" se omesso o null.
     */
    @Test
    public void testGetDipartimento() {
        // Arrange
        Docente docenteRidotto = new Docente("Luigi", "Verdi", "l.verdi@unisa.it");
        Docente docenteNullDip = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", null, "Desc", "/foto.png");
        Docente docenteSpazi = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "  DISA-MIS  ", "", "");

        // Act & Assert
        assertEquals("DIEM", docenteDefault.getDipartimento());
        assertEquals("", docenteRidotto.getDipartimento());
        assertEquals("", docenteNullDip.getDipartimento());
        assertEquals("DISA-MIS", docenteSpazi.getDipartimento());
    }

    /**
     * @brief Verifica il metodo getDescrizione() su valore impostato, costruttore ridotto e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (valorizzato vs assente) + Boundary Testing (null e spazi ai margini).
     * - Partizioni/Confini: Descrizione valida; costruttore a 3 parametri; descrizione null;
     *   descrizione con spazi esterni ("  Note docente  ").
     * - Oracolo: Restituisce la descrizione trimmata se presente, oppure "" se omessa o null.
     */
    @Test
    public void testGetDescrizione() {
        // Arrange
        Docente docenteRidotto = new Docente("Luigi", "Verdi", "l.verdi@unisa.it");
        Docente docenteNullDesc = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIEM", null, "/foto.png");
        Docente docenteSpazi = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIEM", "  Note docente  ", "");

        // Act & Assert
        assertEquals("Docente di Ingegneria del Software", docenteDefault.getDescrizione());
        assertEquals("", docenteRidotto.getDescrizione());
        assertEquals("", docenteNullDesc.getDescrizione());
        assertEquals("Note docente", docenteSpazi.getDescrizione());
    }

    /**
     * @brief Verifica il metodo getFotoPath() su valore impostato, costruttore ridotto e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (valorizzato vs assente) + Boundary Testing (null e spazi ai margini).
     * - Partizioni/Confini: Path valido ("/img/rossi.png"); costruttore a 3 parametri; path null;
     *   path con spazi esterni ("  /tmp/avatar.jpg  ").
     * - Oracolo: Restituisce il percorso trimmato se presente, oppure "" se omesso o null.
     */
    @Test
    public void testGetFotoPath() {
        // Arrange
        Docente docenteRidotto = new Docente("Luigi", "Verdi", "l.verdi@unisa.it");
        Docente docenteNullFoto = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIEM", "Desc", null);
        Docente docenteSpazi = new Docente("Luigi", "Verdi", "l.verdi@unisa.it", "DIEM", "Desc", "  /tmp/avatar.jpg  ");

        // Act & Assert
        assertEquals("/img/rossi.png", docenteDefault.getFotoPath());
        assertEquals("", docenteRidotto.getFotoPath());
        assertEquals("", docenteNullFoto.getFotoPath());
        assertEquals("/tmp/avatar.jpg", docenteSpazi.getFotoPath());
    }

    /**
     * @brief Verifica il metodo setNome() su input validi, normalizzazione e classi non valide.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim, apostrofo, null, vuota,
     *   soli spazi, cifre numeriche, simboli speciali).
     * - Partizioni/Confini: "Giulio", "  De' Medici  "; null, "", "   ", "Mario2", "Mario!".
     * - Oracolo: Aggiorna e normalizza il nome per gli input validi; lancia CaratteriNonValidiException
     *   per gli input non validi mantenendo inalterato il nome precedente.
     */
    @Test
    public void testSetNome() {
        // Act & Assert (classi valide)
        docenteDefault.setNome("Giulio");
        assertEquals("Giulio", docenteDefault.getNome());

        docenteDefault.setNome("  De' Medici  ");
        assertEquals("De' Medici", docenteDefault.getNome());

        // Act & Assert (classi non valide / boundary)
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setNome(null));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setNome(""));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setNome("   "));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setNome("Mario2"));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setNome("Mario!"));
        assertEquals("De' Medici", docenteDefault.getNome());
    }

    /**
     * @brief Verifica il metodo setCognome() su input validi, normalizzazione e classi non valide.
     *
     * @details
     * - Tecniche: Equivalence Testing (valido vs non valido) + Boundary Testing (trim, apostrofo, null, vuota,
     *   soli spazi, cifre numeriche, simboli speciali).
     * - Partizioni/Confini: "Bianchi", "  D'Angelo  "; null, "", "   ", "Rossi9", "Rossi@".
     * - Oracolo: Aggiorna e normalizza il cognome per gli input validi; lancia CaratteriNonValidiException
     *   per gli input non validi mantenendo inalterato il cognome precedente.
     */
    @Test
    public void testSetCognome() {
        // Act & Assert (classi valide)
        docenteDefault.setCognome("Bianchi");
        assertEquals("Bianchi", docenteDefault.getCognome());

        docenteDefault.setCognome("  D'Angelo  ");
        assertEquals("D'Angelo", docenteDefault.getCognome());

        // Act & Assert (classi non valide / boundary)
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setCognome(null));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setCognome(""));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setCognome("   "));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setCognome("Rossi9"));
        assertThrows(CaratteriNonValidiException.class, () -> docenteDefault.setCognome("Rossi@"));
        assertEquals("D'Angelo", docenteDefault.getCognome());
    }

    /**
     * @brief Verifica il metodo setDipartimento() su valore valido, trim, stringa vuota, soli spazi e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (stringa valorizzata vs assente) + Boundary Testing (trim, "", "   ", null).
     * - Partizioni/Confini: "  DI  ", "", "   ", null.
     * - Oracolo: Memorizza "DI" nel primo caso e normalizza a "" negli altri tre senza lanciare eccezioni.
     */
    @Test
    public void testSetDipartimento() {
        docenteDefault.setDipartimento("  DI  ");
        assertEquals("DI", docenteDefault.getDipartimento());

        docenteDefault.setDipartimento("");
        assertEquals("", docenteDefault.getDipartimento());

        docenteDefault.setDipartimento("   ");
        assertEquals("", docenteDefault.getDipartimento());

        docenteDefault.setDipartimento(null);
        assertEquals("", docenteDefault.getDipartimento());
    }

    /**
     * @brief Verifica il metodo setDescrizione() su valore valido, trim, stringa vuota, soli spazi e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (stringa valorizzata vs assente) + Boundary Testing (trim, "", "   ", null).
     * - Partizioni/Confini: "  Nuova descrizione  ", "", "   ", null.
     * - Oracolo: Memorizza "Nuova descrizione" nel primo caso e normalizza a "" negli altri tre senza eccezioni.
     */
    @Test
    public void testSetDescrizione() {
        docenteDefault.setDescrizione("  Nuova descrizione  ");
        assertEquals("Nuova descrizione", docenteDefault.getDescrizione());

        docenteDefault.setDescrizione("");
        assertEquals("", docenteDefault.getDescrizione());

        docenteDefault.setDescrizione("   ");
        assertEquals("", docenteDefault.getDescrizione());

        docenteDefault.setDescrizione(null);
        assertEquals("", docenteDefault.getDescrizione());
    }

    /**
     * @brief Verifica il metodo setFotoPath() su valore valido, trim, stringa vuota, soli spazi e null.
     *
     * @details
     * - Tecniche: Equivalence Testing (stringa valorizzata vs assente) + Boundary Testing (trim, "", "   ", null).
     * - Partizioni/Confini: "  /nuovo/path.jpg  ", "", "   ", null.
     * - Oracolo: Memorizza "/nuovo/path.jpg" nel primo caso e normalizza a "" negli altri tre senza eccezioni.
     */
    @Test
    public void testSetFotoPath() {
        docenteDefault.setFotoPath("  /nuovo/path.jpg  ");
        assertEquals("/nuovo/path.jpg", docenteDefault.getFotoPath());

        docenteDefault.setFotoPath("");
        assertEquals("", docenteDefault.getFotoPath());

        docenteDefault.setFotoPath("   ");
        assertEquals("", docenteDefault.getFotoPath());

        docenteDefault.setFotoPath(null);
        assertEquals("", docenteDefault.getFotoPath());
    }

    /**
     * @brief Verifica il contratto di uguaglianza logica del metodo equals().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (riflessività, case-insensitivity su e-mail,
     *   null e classe incompatibile).
     * - Partizioni/Confini: Stessa istanza; altro Docente con stessa e-mail in maiuscolo ("M.ROSSI@UNISA.IT")
     *   e nome/cognome diversi; Docente con e-mail diversa; riferimento null; oggetto String.
     * - Oracolo: Restituisce true per stessa istanza e stessa e-mail (case-insensitive);
     *   false per e-mail diversa, null e tipi incompatibili.
     */
    @Test
    public void testEquals() {
        // Arrange
        Docente stessaEmailCaseDiverso = new Docente("Altro", "Docente", "M.ROSSI@UNISA.IT");
        Docente emailDiversa = new Docente("Mario", "Rossi", "m.rossi2@unisa.it");

        // Act & Assert
        assertTrue(docenteDefault.equals(docenteDefault));
        assertTrue(docenteDefault.equals(stessaEmailCaseDiverso));
        assertTrue(stessaEmailCaseDiverso.equals(docenteDefault));
        assertFalse(docenteDefault.equals(emailDiversa));
        assertFalse(docenteDefault.equals(null));
        assertFalse(docenteDefault.equals("m.rossi@unisa.it"));
    }

    /**
     * @brief Verifica il contratto di coerenza e consistenza del metodo hashCode().
     *
     * @details
     * - Tecniche: Equivalence Testing + Boundary Testing (case-insensitivity su e-mail).
     * - Partizione/Confine: Due istanze Docente uguali secondo equals() con e-mail in case diverso.
     * - Oracolo: Le due istanze producono lo stesso hashCode() e chiamate ripetute restituiscono lo stesso intero.
     */
    @Test
    public void testHashCode() {
        // Arrange
        Docente stessaEmailCaseDiverso = new Docente("Altro", "Docente", "M.ROSSI@UNISA.IT");

        // Act
        int hash1 = docenteDefault.hashCode();
        int hash2 = stessaEmailCaseDiverso.hashCode();

        // Assert
        assertEquals(hash1, hash2);
        assertEquals(hash1, docenteDefault.hashCode());
    }

    /**
     * @brief Verifica il formato della rappresentazione testuale restituita da toString().
     *
     * @details
     * Tecnica: Equivalence Testing (classe valida).
     * - Partizione: Docente con cognome "Rossi", nome "Mario" ed e-mail "m.rossi@unisa.it".
     * - Oracolo: toString() restituisce esattamente "Rossi Mario (m.rossi@unisa.it)".
     */
    @Test
    public void testToString() {
        // Act
        String result = docenteDefault.toString();

        // Assert
        assertEquals("Rossi Mario (m.rossi@unisa.it)", result);
    }
}