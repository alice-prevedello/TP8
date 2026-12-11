package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Enseignant extends Personne {

    private final Map<UE, ServicePrevu> enseignements = new HashMap<>();
    private final List<Intervention> planifications = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu sp : enseignements.values()) {
            total += sp.getEquivalentTD();
        }
        return (int) Math.round(total);
    }

    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu sp = enseignements.get(ue);
        if (sp == null) {
            return 0;
        }
        return (int) Math.round(sp.getEquivalentTD());
    }

    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        if (volumeCM < 0 || volumeTD < 0 || volumeTP < 0) {
            throw new IllegalArgumentException("Les volumes horaires ne peuvent pas être négatifs");
        }
        ServicePrevu sp = enseignements.get(ue);
        if (sp == null) {
            enseignements.put(ue, new ServicePrevu(volumeCM, volumeTD, volumeTP));
        } else {
            sp.ajouteVolumes(volumeCM, volumeTD, volumeTP);
        }
    }

    public void ajouteIntervention(Intervention inter) {
        if (resteAPlanifier(inter.getUe(), inter.getType()) < inter.getDuree()) {
            throw new IllegalArgumentException("Volume horaire prévu dépassé pour cette UE et ce type");
        }
        planifications.add(inter);
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu sp = enseignements.get(ue);
        if (sp == null) {
            return 0;
        }
        int volumePrevu = switch (type) {
            case CM -> sp.getVolumeCM();
            case TD -> sp.getVolumeTD();
            case TP -> sp.getVolumeTP();
        };
        int volumePlanifie = 0;
        for (Intervention inter : planifications) {
            if (!inter.isAnnulee() && inter.getUe().equals(ue) && inter.getType() == type) {
                volumePlanifie += inter.getDuree();
            }
        }
        return volumePrevu - volumePlanifie;
    }

    public boolean enSousService() {
        return heuresPrevues() < 192;
    }
}