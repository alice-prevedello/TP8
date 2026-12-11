package champollion;

import java.util.Date;

public class Intervention {
    private final Date debut;
    private final int duree;
    private boolean annulee = false;
    private final TypeIntervention type;
    private final UE ue;
    private final Salle salle;

    public Intervention(Salle salle, UE ue, Enseignant intervenant, TypeIntervention type, Date debut, int duree) {
        this.salle = salle;
        this.ue = ue;
        this.type = type;
        this.debut = debut;
        this.duree = duree;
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

    public TypeIntervention getType() {
        return type;
    }

    public UE getUe() {
        return ue;
    }

    public Salle getSalle() {
        return salle;
    }
}