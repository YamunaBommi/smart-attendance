

package com.yamuna.smartAttendance.exception;

public class TooFarException extends RuntimeException {

    public TooFarException(long metres) {
        super("You are " + metres + " m from the classroom, must be within 100 m");
    }
}