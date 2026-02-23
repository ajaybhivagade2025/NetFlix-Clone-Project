package com.netflix.demo.exeception;

import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.time.Instant;
import java.util.Map;

@ControllerAdvice
@Slf4j
public class GlobleExceptionHanlder{

    @ExceptionHandler(BadCredentionalExeception.class)
    public ResponseEntity<Map<String,Object>> handelBadCredentials(BadCredentionalExeception ex){
        log.warn("BadCredentialsException : {}",ex);
        return bulidResponce(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

        @ExceptionHandler(AccountDeactivedExeception.class)
    public ResponseEntity<Map<String,Object>> handelAccountDeactived(AccountDeactivedExeception ex){
        log.warn("AccountDeactivedExeception: {}",ex);
        return bulidResponce(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(EmailNotVerfiedExeception.class)
    public ResponseEntity<Map<String,Object>> handelEmailNotVerfiedExeception(EmailNotVerfiedExeception ex){
        log.warn("EmailNotVerfiedExeception: {}",ex);
        return bulidResponce(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(EmailSendingException.class)
    public ResponseEntity<Map<String,Object>> handelEmailSendingException(EmailSendingException ex){
        log.warn("EmailSendingException: {}",ex);
        return bulidResponce(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    @ExceptionHandler(InvalidCredentialExcepiton.class)
    public ResponseEntity<Map<String,Object>> handelInvalidCredentialExcepiton(InvalidCredentialExcepiton ex){
        log.warn("InvalidCredentialExcepiton: {}",ex);
        return bulidResponce(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ResourcesNotFoundExeception.class)
    public ResponseEntity<Map<String,Object>> handelResourcesNotFoundExeception(ResourcesNotFoundExeception ex){
        log.warn("ResourcesNotFoundExeception: {}",ex);
        return bulidResponce(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidTokenExeception.class)
    public ResponseEntity<Map<String,Object>> handelInvalidTokenExeception(InvalidTokenExeception ex){
        log.warn("InvalidTokenExeception: {}",ex);
        return bulidResponce(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(InvalidRoleExeception.class)
    public ResponseEntity<Map<String,Object>> handelInvalidRoleExeception(InvalidRoleExeception ex){
        log.warn("InvalidRoleExeception: {}",ex);
        return bulidResponce(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(EmailAlreadyExistsExeception.class)
    public ResponseEntity<Map<String,Object>> handelEmailAlreadyExistsExeception(EmailAlreadyExistsExeception ex){
        log.warn("EmailAlreadyExistsExeception: {}",ex);
        return bulidResponce(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,Object>> handelMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.warn("MethodArgumentNotValidException: {}", ex);
        final var message = ex.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .orElse("Invalid request");
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status)
                .body(Map.of("timestamp",Instant.now(),
                        "status",status.value(),
                        "error",message));
    }

    @ExceptionHandler({AsyncRequestNotUsableException.class, ClientAbortException.class})
    public void hanldeClinetAbort(Exception ex){
        log.debug("Client closed connection during straming (expected for video seeking/buffering :{}",ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> handleGenricException(Exception exception){
        return bulidResponce(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
    }













    private ResponseEntity<Map<String,Object>> bulidResponce(HttpStatus status,String message){
        Map<String,Object> body=Map.of("timestamp", Instant.now(),"error",message);
        return ResponseEntity.status(status).body(body);

    }

}
