package com.services.com.RealUser.Advice;

import com.services.com.RealUser.Exception.UserAlreadyExistException;
import com.services.com.RealUser.Exception.UserNotExist;
import com.services.com.RealUser.Exception.UserNotFoundException;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ApiError> handleExpiredJwt(ExpiredJwtException ex) {
        log.warn("JWT token has expired | Reason: {} | Claims: {}",
                ex.getMessage(),
                ex.getClaims());
        ApiError apiError=new ApiError(ex.getLocalizedMessage(), HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiError);
    }

    @ExceptionHandler(SignatureException.class)
    public ResponseEntity<ApiError> HandleSignatureException(SignatureException exception){
      log.warn("Jwt token is Expired reason : {}",exception.getLocalizedMessage());
      ApiError apiError=new ApiError("Invalid Jwt Token",HttpStatus.UNAUTHORIZED);
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(apiError);
    }

    @ExceptionHandler(MalformedJwtException.class)
    public  ResponseEntity<ApiError> malformToken(MalformedJwtException ex){
        log.warn("Malformed jwt token reason : {}",ex.getLocalizedMessage());
        ApiError apiError=new ApiError("malformed Jwt token",HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(UnsupportedJwtException.class)
    public ResponseEntity<ApiError> handleUnsupported(UnsupportedJwtException ex) {
        log.warn("Unsupported JWT token | Reason: {}", ex.getMessage());
        ApiError apiError = new ApiError("Unsupported JWT token", HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiError> handleUserNotFound(UserNotFoundException ex) {
        log.warn("User from JWT token not found in DB | Reason: {}", ex.getMessage());
        ApiError apiError = new ApiError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(apiError);
    }
    //Service Layer Error Handling
    @ExceptionHandler(UserAlreadyExistException.class)
    public ResponseEntity<ApiError> handleUserAlreadyExistException(UserAlreadyExistException ex){
        log.warn("user already exist exception");
        ApiError apiError=new ApiError(ex.getLocalizedMessage(),HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }
    @ExceptionHandler(UserNotExist.class)
    public ResponseEntity<ApiError> userNotExistExceptionHandle(UserNotExist ex){
       log.warn("user not exist in this email :{}",ex.getMessage());
       ApiError apiError=new ApiError(ex.getLocalizedMessage(),HttpStatus.BAD_REQUEST);
       return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(apiError);
    }

    //// for validation error handling
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationErrors(MethodArgumentNotValidException ex){
       Map<String,String> error=new HashMap<>();
       ex.getBindingResult()
               .getFieldErrors()
               .stream().forEach((x)->{
                   error.put(x.getField(),x.getDefaultMessage());
               });
       log.warn("error due to unmatched value while injecting to a java object at method level :{}",ex.getFieldErrors());
       return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    //for pathVariable and Request param
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintValidation(ConstraintViolationException ex){
        Map<String,String> error=new HashMap<>();
        ex.getConstraintViolations()
                        .stream()
        .forEach((x)->{
            error.put(x.getPropertyPath().toString(),x.getMessage());
        });
        log.warn("error due to unmatched value get fileds :{}",ex.getConstraintViolations());
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }





    // For truly unexpected errors use log.error with stack trace
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneral(Exception ex) {
        log.error("Unexpected error occurred | Type: {} | Reason: {}",
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                ex); // passing 'ex' at the end prints the full stack trace
        ApiError apiError = new ApiError("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
    }


}
