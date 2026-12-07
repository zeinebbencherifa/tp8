package champollion;

import org.junit.jupiter.api.*;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
    Enseignant untel;
    UE uml, java;
    Salle salle;
    Date date;

    @BeforeEach
    public void setUp() {
        untel = new Enseignant("untel", "untel@gmail.com");
        uml = new UE("UML");
        java = new UE("Programmation en java");
        salle = new Salle("B101", 30);
        date = new Date();
    }


    @Test
    public void testNouvelEnseignantSansService() {
        assertEquals(0, untel.heuresPrevues(),
            "Un nouvel enseignant doit avoir 0 heures prévues");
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

    // ---------- Tests ajoutés ----------

    @Test
    public void testEquivalentsTD() {
        untel.ajouteEnseignement(uml, 10, 0, 0);
        assertEquals(15, untel.heuresPrevues(), "10 h CM = 15 h équivalent TD");

        untel.ajouteEnseignement(java, 0, 0, 20);
        assertEquals(30, untel.heuresPrevues(), "+ 20 h TP = 15 h équivalent TD");
    }

    @Test
    public void testArrondi() {
        // 1 h CM = 1,5 -> arrondi à 2
        untel.ajouteEnseignement(uml, 1, 0, 0);
        assertEquals(2, untel.heuresPrevues());
        // 1 h TP = 0,75 -> arrondi à 1
        Enseignant autre = new Enseignant("autre", "autre@gmail.com");
        autre.ajouteEnseignement(uml, 0, 0, 1);
        assertEquals(1, autre.heuresPrevues());
        // 1 h CM + 1 h TP = 2,25 -> arrondi à 2
        Enseignant troisieme = new Enseignant("t", "t@gmail.com");
        troisieme.ajouteEnseignement(uml, 1, 0, 1);
        assertEquals(2, troisieme.heuresPrevues());
    }

    @Test
    public void testHeuresPrevuesPourUEMultiplesUE() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        untel.ajouteEnseignement(java, 0, 5, 0);
        assertEquals(10, untel.heuresPrevuesPourUE(uml));
        assertEquals(5, untel.heuresPrevuesPourUE(java));
        assertEquals(15, untel.heuresPrevues());
        assertEquals(0, untel.heuresPrevuesPourUE(new UE("Inconnue")));
    }

    @Test
    public void testSousService() {
        assertTrue(untel.enSousService(), "0 h prévue : sous-service");
        untel.ajouteEnseignement(uml, 0, 191, 0);
        assertTrue(untel.enSousService(), "191 h : sous-service");
        untel.ajouteEnseignement(java, 0, 1, 0);
        assertFalse(untel.enSousService(), "192 h : pas en sous-service");
    }

    @Test
    public void testResteAPlanifierSansIntervention() {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
        assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
        assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.CM));
    }

    @Test
    public void testAjouteInterventionReduitResteAPlanifier() {
        untel.ajouteEnseignement(uml, 10, 20, 30);
        untel.ajouteIntervention(new Intervention(salle, uml, TypeIntervention.TD, date, 5));
        assertEquals(15, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM),
            "Les autres types ne sont pas affectés");
        untel.ajouteIntervention(new Intervention(salle, uml, TypeIntervention.CM, date, 2));
        assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.CM));
        untel.ajouteIntervention(new Intervention(salle, uml, TypeIntervention.TP, date, 3));
        assertEquals(27, untel.resteAPlanifier(uml, TypeIntervention.TP));
    }

    @Test
    public void testInterventionAutreUENonComptee() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        untel.ajouteEnseignement(java, 0, 10, 0);
        untel.ajouteIntervention(new Intervention(salle, java, TypeIntervention.TD, date, 4));
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD));
        assertEquals(6, untel.resteAPlanifier(java, TypeIntervention.TD));
    }

    @Test
    public void testInterventionExactementLeReste() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        untel.ajouteIntervention(new Intervention(salle, uml, TypeIntervention.TD, date, 10));
        assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TD));
    }

    @Test
    public void testInterventionDepasseLeServicePrevu() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        Intervention trop = new Intervention(salle, uml, TypeIntervention.TD, date, 11);
        assertThrows(IllegalStateException.class, () -> untel.ajouteIntervention(trop));
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD),
            "L'intervention refusée ne doit pas être ajoutée");
    }

    @Test
    public void testInterventionDepasseCumulee() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        untel.ajouteIntervention(new Intervention(salle, uml, TypeIntervention.TD, date, 8));
        Intervention trop = new Intervention(salle, uml, TypeIntervention.TD, date, 3);
        assertThrows(IllegalStateException.class, () -> untel.ajouteIntervention(trop));
    }

    @Test
    public void testInterventionSansServicePrevuPourCeType() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        Intervention cm = new Intervention(salle, uml, TypeIntervention.CM, date, 1);
        assertThrows(IllegalStateException.class, () -> untel.ajouteIntervention(cm));
    }

    @Test
    public void testInterventionSansServicePrevuPourCetteUE() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        Intervention autre = new Intervention(salle, java, TypeIntervention.TD, date, 1);
        assertThrows(IllegalStateException.class, () -> untel.ajouteIntervention(autre));
    }

    @Test
    public void testInterventionAnnuleeNonComptee() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        Intervention inter = new Intervention(salle, uml, TypeIntervention.TD, date, 4);
        untel.ajouteIntervention(inter);
        assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.TD));
        inter.setAnnulee(true);
        assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.TD),
            "Une intervention annulée n'est plus planifiée");
    }

    @Test
    public void testServicesCumulesPourResteAPlanifier() {
        untel.ajouteEnseignement(uml, 0, 10, 0);
        untel.ajouteEnseignement(uml, 0, 5, 0);
        assertEquals(15, untel.resteAPlanifier(uml, TypeIntervention.TD));
    }

    // ---------- Classes annexes ----------

    @Test
    public void testInterventionAttributs() {
        Intervention i = new Intervention(salle, uml, TypeIntervention.CM, date, 2);
        assertSame(salle, i.getLieu());
        assertSame(uml, i.getMatiere());
        assertEquals(TypeIntervention.CM, i.getType());
        assertEquals(date, i.getDebut());
        assertEquals(2, i.getDuree());
        assertFalse(i.isAnnulee());
        assertTrue(i.getHeureDebut() >= 0 && i.getHeureDebut() < 24);
    }

    @Test
    public void testInterventionDureeInvalide() {
        assertThrows(IllegalArgumentException.class,
            () -> new Intervention(salle, uml, TypeIntervention.CM, date, 0));
    }

    @Test
    public void testSalle() {
        assertEquals("B101", salle.getIntitule());
        assertEquals(30, salle.getCapacite());
    }

    @Test
    public void testServicePrevu() {
        ServicePrevu sp = new ServicePrevu(uml, 1, 2, 3);
        assertSame(uml, sp.getUe());
        assertEquals(1, sp.getVolumeCM());
        assertEquals(2, sp.getVolumeTD());
        assertEquals(3, sp.getVolumeTP());
        assertEquals(1, sp.getVolume(TypeIntervention.CM));
        assertEquals(2, sp.getVolume(TypeIntervention.TD));
        assertEquals(3, sp.getVolume(TypeIntervention.TP));
        assertThrows(IllegalArgumentException.class, () -> new ServicePrevu(null, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> new ServicePrevu(uml, -1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> sp.ajouteVolumes(1, -1, 1));
    }

    @Test
    public void testPersonne() {
        assertEquals("untel", untel.getNom());
        assertEquals("untel@gmail.com", untel.getEmail());
        assertEquals("UML", uml.getIntitule());
    }

}
