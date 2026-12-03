package br.com.pedidoemdia.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.Map;
@RestControllerAdvice
public class TratamentoErros {
    @ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,String> invalido(IllegalArgumentException e){return Map.of("message",e.getMessage());}
    @ExceptionHandler(IllegalStateException.class) @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String,String> conflito(IllegalStateException e){return Map.of("message",e.getMessage());}
}
