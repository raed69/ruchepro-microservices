package tn.epi.ruchepro.auth.exception;

public class UtilisateurIntrouvableException extends RuntimeException {

    public UtilisateurIntrouvableException() {
        super("Utilisateur introuvable");
    }
}
