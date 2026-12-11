package champollion;

public class ServicePrevu {
    private int volumeCM;
    private int volumeTD;
    private int volumeTP;

    public ServicePrevu(int volumeCM, int volumeTD, int volumeTP) {
        this.volumeCM = volumeCM;
        this.volumeTD = volumeTD;
        this.volumeTP = volumeTP;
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

    public void ajouteVolumes(int cm, int td, int tp) {
        this.volumeCM += cm;
        this.volumeTD += td;
        this.volumeTP += tp;
    }

    public double getEquivalentTD() {
        return volumeCM * 1.5 + volumeTD * 1.0 + volumeTP * 0.75;
    }
}