package edu.sst.filmfestivalsubmissionportal.exception;

public class DuplicateFilmmakerProfileEmailException extends RuntimeException {
    public DuplicateFilmmakerProfileEmailException() {
        super("Contact email already belongs to another profile");
    }

    public DuplicateFilmmakerProfileEmailException(Throwable cause) {
        super("Contact email already belongs to another profile", cause);
    }
}
