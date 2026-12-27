package tn.epi.ruchepro.notification.exception;

/** Ressource inexistante OU appartenant à un autre utilisateur : le client ne peut pas faire la différence. */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
