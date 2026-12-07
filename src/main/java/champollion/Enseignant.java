package champollion;

import java.util.ArrayList;
import java.util.List;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private static final int SEUIL_SOUS_SERVICE = 192;

    private final List<ServicePrevu> services = new ArrayList<>();
    private final List<Intervention> interventions = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : services) {
            total += s.heuresEquivTD();
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        double total = 0;
        for (ServicePrevu s : services) {
            if (s.getUe().equals(ue)) {
                total += s.heuresEquivTD();
            }
        }
        return (int) Math.round(total);
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        for (ServicePrevu s : services) {
            if (s.getUe().equals(ue)) {
                s.ajouteVolumes(volumeCM, volumeTD, volumeTP);
                return;
            }
        }
        services.add(new ServicePrevu(ue, volumeCM, volumeTD, volumeTP));
    }

    /**
     * Un enseignant est en sous-service si son nombre d'heures prévues est inférieur à 192.
     *
     * @return true si l'enseignant est en sous-service
     */
    public boolean enSousService() {
        return heuresPrevues() < SEUIL_SOUS_SERVICE;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant. Vérifie qu'on n'excède pas le service prévu pour cet
     * enseignant, cette UE et ce type d'intervention.
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalStateException si l'intervention dépasse le service prévu
     */
    public void ajouteIntervention(Intervention inter) {
        int reste = resteAPlanifier(inter.getMatiere(), inter.getType());
        if (inter.getDuree() > reste) {
            throw new IllegalStateException("L'intervention de " + inter.getDuree()
                + " h dépasse le service prévu (reste " + reste + " h à planifier en "
                + inter.getType() + " pour l'UE " + inter.getMatiere().getIntitule() + ")");
        }
        interventions.add(inter);
    }

    /**
     * Différence de volume horaire entre le service prévu et les interventions planifiées (non annulées) pour cet
     * enseignant, l'UE et le type d'intervention fournis.
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention
     * @return le nombre d'heures restant à planifier
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        int prevu = 0;
        for (ServicePrevu s : services) {
            if (s.getUe().equals(ue)) {
                prevu += s.getVolume(type);
            }
        }
        int planifie = 0;
        for (Intervention i : interventions) {
            if (i.getMatiere().equals(ue) && i.getType() == type && !i.isAnnulee()) {
                planifie += i.getDuree();
            }
        }
        return prevu - planifie;
    }

}
