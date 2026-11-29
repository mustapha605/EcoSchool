package tn.esprit.ecoschool.scoring.common.exception;

/** Invalid input that bean validation cannot catch (pagination, limit...) -> HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
