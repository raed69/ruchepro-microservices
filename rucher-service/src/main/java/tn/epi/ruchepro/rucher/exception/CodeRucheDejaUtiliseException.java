package tn.epi.ruchepro.rucher.exception;

public class CodeRucheDejaUtiliseException extends RuntimeException {

    public CodeRucheDejaUtiliseException(String code) {
        super("Ce rucher contient déjà une ruche avec le code " + code);
    }
}
