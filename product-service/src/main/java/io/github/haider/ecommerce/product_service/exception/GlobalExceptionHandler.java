package io.github.haider.ecommerce.product_service.exception;

import feign.FeignException;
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
        log.error("Requested resource not found: {}", e.getMessage());
        return new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(FeignException.class)
    public ResponseStatusException handleGeneralException(FeignException ex) {
        log.error("An error occurred: {}", ex.getMessage());
        return new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
    }
}
