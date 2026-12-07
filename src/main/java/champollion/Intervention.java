package champollion;

import java.util.Calendar;
import java.util.Date;

/**
 * Une intervention planifiée : date/heure, durée, salle, UE et type (CM, TD, TP).
 */
public class Intervention {
    private final Salle lieu;
    private final UE matiere;
    private final TypeIntervention type;
    private final Date debut;
    private final int duree;
    private boolean annulee = false;
    private final int heureDebut;

    /**
     * @param lieu la salle où se déroule l'intervention
     * @param matiere l'UE concernée
     * @param type le type d'intervention (CM, TD, TP)
     * @param debut la date et l'heure de début
     * @param duree la durée en heures (strictement positive)
     */
    public Intervention(Salle lieu, UE matiere, TypeIntervention type, Date debut, int duree) {
        if (duree <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive");
        }
        this.lieu = lieu;
        this.matiere = matiere;
        this.type = type;
        this.debut = debut;
        this.duree = duree;
        Calendar cal = Calendar.getInstance();
        cal.setTime(debut);
        this.heureDebut = cal.get(Calendar.HOUR_OF_DAY);
    }

    public Salle getLieu() {
        return lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public TypeIntervention getType() {
        return type;
    }

    public Date getDebut() {
        return debut;
    }

    public int getDuree() {
        return duree;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void setAnnulee(boolean annulee) {
        this.annulee = annulee;
    }

    public int getHeureDebut() {
        return heureDebut;
    }
}
