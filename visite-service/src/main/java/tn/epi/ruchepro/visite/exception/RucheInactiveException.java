package tn.epi.ruchepro.visite.exception;

public class RucheInactiveException extends RuntimeException {

    public RucheInactiveException(String code) {
        super("La ruche " + code + " est inactive : visite impossible");
    }
}
