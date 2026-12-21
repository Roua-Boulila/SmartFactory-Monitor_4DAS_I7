package com.smartfactory.machine.exception;

/**
 * Exception levée lorsqu'une machine n'est pas trouvée
 */
public class MachineNotFoundException extends RuntimeException {

    public MachineNotFoundException(Long id) {
        super("Machine avec l'ID " + id + " introuvable");
    }

    public MachineNotFoundException(String message) {
        super(message);
    }
}
