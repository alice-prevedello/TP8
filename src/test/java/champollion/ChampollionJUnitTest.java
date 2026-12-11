package champollion;

import java.util.Date;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
    Enseignant untel;
    UE uml, java;
    Salle salle;

    @BeforeEach
    public void setUp() {
        untel = new Enseignant("untel", "untel@gmail.com");
        uml = new UE("UML");
        java = new UE("Programmation en java");
        salle = new Salle("B101", 30);
    }

    @Test
    public void testNouvelEnseignantSansService() {
        assertEquals(0, untel.heuresPrevues(),
                "Un nouvel enseignant doit avoir 0 heures prévues");
        assertEquals(0, untel.heuresPrevuesPourUE(uml),
                "Un nouvel enseignant doit avoir 0 heures prévues pour une UE non affectée");
        assertTrue(untel.enSousService(),
                "Un nouvel enseignant sans heures doit être en sous-service");
    }

    @Test
    public void testAjouteHeures() {
        // 10h TD pour UML
        untel.ajouteEnseignement(uml, 0, 10, 0);

        assertEquals(10, untel.heuresPrevuesPourUE(uml),
                "L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

        // 20h TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);

        assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
                "L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
    }

    @Test
    public void testCalculEquivalentTDEtArrondi() {
        untel.ajouteEnseignement(uml, 10, 10, 10);
        assertEquals(33, untel.heuresPrevuesPourUE(uml));
        assertEquals(33, untel.heuresPrevues());
    }

    @Test
    public void testAjouteEnseignementVolumesNegatifs() {
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteEnseignement(uml, -1, 0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteEnseignement(uml, 0, -1, 0));
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteEnseignement(uml, 0, 0, -1));
    }

    @Test
    public void testEnSousService() {
        untel.ajouteEnseignement(uml, 0, 191, 0);
        assertTrue(untel.enSousService(), "191h équivalent TD est en sous-service");

        untel.ajouteEnseignement(java, 0, 1, 0);
        assertFalse(untel.enSousService(), "192h équivalent TD n'est plus en sous-service");
    }

    @Test
    public void testResteAPlanifierEtAjouteIntervention() {
        // UE non présente dans le service prévu
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));

        untel.ajouteEnseignement(uml, 10, 20, 30);
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));

        // Planification valide de 4h de CM
        Intervention interCM = new Intervention(salle, uml, untel, TypeIntervention.CM, new Date(), 4);
        untel.ajouteIntervention(interCM);
        assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.CM));

        // Une intervention annulée ne doit pas être décomptée
        Intervention interAnnulee = new Intervention(salle, uml, untel, TypeIntervention.CM, new Date(), 4);
        untel.ajouteIntervention(interAnnulee);
        interAnnulee.setAnnulee(true);
        assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.CM));

        // Une intervention sur une autre UE ou un autre type ne modifie pas le reste des CM d'UML
        untel.ajouteEnseignement(java, 10, 0, 0);
        untel.ajouteIntervention(new Intervention(salle, java, untel, TypeIntervention.CM, new Date(), 3));
        untel.ajouteIntervention(new Intervention(salle, uml, untel, TypeIntervention.TD, new Date(), 5));
        assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.CM));
    }

    @Test
    public void testAjouteInterventionDepassement() {
        untel.ajouteEnseignement(uml, 4, 0, 0);

        // Dépassement du volume prévu sur l'UE
        Intervention tropLongue = new Intervention(salle, uml, untel, TypeIntervention.CM, new Date(), 5);
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(tropLongue));

        // Intervention sur une UE non prévue pour cet enseignant
        Intervention ueInconnue = new Intervention(salle, java, untel, TypeIntervention.TD, new Date(), 2);
        assertThrows(IllegalArgumentException.class,
                () -> untel.ajouteIntervention(ueInconnue));
    }
}