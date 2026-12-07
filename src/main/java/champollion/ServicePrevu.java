package champollion;

/**
 * Service prévu pour une UE : volumes d'heures de CM, TD et TP.
 */
public class ServicePrevu {
    private final UE ue;
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (ue == null) {
            throw new IllegalArgumentException("L'UE ne peut pas être nulle");
        }
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes d'heures doivent être positifs");
        }
        this.ue = ue;
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
    }

    public UE getUe() {
        return ue;
    }

    public int getVolumeCM() {
        return volumeCM;
    }

    public int getVolumeTD() {
        return volumeTD;
    }

    public int getVolumeTP() {
        return volumeTP;
    }

    /** Volume prévu pour un type d'intervention donné. */
    public int getVolume(TypeIntervention type) {
        switch (type) {
            case CM:
                return volumeCM;
            case TD:
                return volumeTD;
            default:
                return volumeTP;
        }
    }

    /** Ajoute des heures à ce service (même UE). */
    public void ajouteVolumes(int cm, int td, int tp) {
        if (cm < 0 || td < 0 || tp < 0) {
            throw new IllegalArgumentException("Les volumes d'heures doivent être positifs");
        }
        volumeCM += cm;
        volumeTD += td;
        volumeTP += tp;
    }

    /** Nombre d'heures en "équivalent TD" (non arrondi). */
    public double heuresEquivTD() {
        return volumeCM * 1.5 + volumeTD + volumeTP * 0.75;
    }
}
