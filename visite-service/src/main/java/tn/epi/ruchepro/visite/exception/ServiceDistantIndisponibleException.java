package tn.epi.ruchepro.visite.exception;

public class ServiceDistantIndisponibleException extends RuntimeException {

    public ServiceDistantIndisponibleException(String service) {
        super("Le service " + service + " est momentanément indisponible");
    }
}
