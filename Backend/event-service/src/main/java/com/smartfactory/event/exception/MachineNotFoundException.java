package com.smartfactory.event.exception;

public class MachineNotFoundException extends RuntimeException {

    public MachineNotFoundException(Long machineId) {
        super("Machine introuvable : id=" + machineId);
    }
}
