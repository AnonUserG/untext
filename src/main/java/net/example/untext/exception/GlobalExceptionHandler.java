package net.example.untext.exception;

import lombok.extern.slf4j.Slf4j;
import net.example.untext.dto.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(EmptyFileException.class)
    public ResponseEntity<ApiError> handleEmptyFile(EmptyFileException e) {
        log.debug("400 empty file: {}", e.getMessage());
        return ResponseEntity.badRequest().body(new ApiError(e.getMessage(), 400));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiError> handleMissingPart(MissingServletRequestPartException e) {
        log.debug("400 missing part: {}", e.getRequestPartName());
        return ResponseEntity.badRequest().body(new ApiError("Required file part is missing", 400));
    }

    @ExceptionHandler(NoTextExtractedException.class)
    public ResponseEntity<ApiError> handleNoText(NoTextExtractedException e) {
        log.debug("422 no text extracted: {}", e.getMessage());
        return ResponseEntity.unprocessableEntity()
                .body(new ApiError(e.getMessage(), 422));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleFileSizeLimit(MaxUploadSizeExceededException e) {
        log.warn("413 file too large: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new ApiError("File size exceeds the maximum allowed limit", 413));
    }

    @ExceptionHandler(TikaUnavailableException.class)
    public ResponseEntity<ApiError> handleTikaUnavailable(TikaUnavailableException e) {
        log.error("502 Tika unavailable: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiError("Text extraction service unavailable", 502));
    }

    @ExceptionHandler(TikaTimeoutException.class)
    public ResponseEntity<ApiError> handleTikaTimeout(TikaTimeoutException e) {
        log.error("504 Tika timeout: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                .body(new ApiError("Text extraction service timed out", 504));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(NoResourceFoundException e) {
        log.debug("404 not found: {}", e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError("Resource not found", 404));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(Exception e) {
        log.error("500 unexpected error: {}", e.getMessage(), e);
        return ResponseEntity.internalServerError()
                .body(new ApiError("Internal server error", 500));
    }
}
