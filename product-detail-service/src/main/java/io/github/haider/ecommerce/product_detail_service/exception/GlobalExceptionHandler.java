package io.github.haider.ecommerce.product_detail_service.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public ResponseStatusException handleCustomException(CustomException e) {
        log.info("CustomException occurred {}", e.getMessage());
        return new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(AlreadyExistsException.class)
    public ResponseStatusException handleAlreadyExistsException(AlreadyExistsException e) {
        log.info("AlreadyExistsException occurred {}", e.getMessage());
        return new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
    }
}
