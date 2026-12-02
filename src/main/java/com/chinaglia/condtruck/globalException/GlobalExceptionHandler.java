package com.chinaglia.condtruck.globalException;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.chinaglia.condtruck.DTO.response.ApiResponseError;
import com.chinaglia.condtruck.Util.ResponseUtil;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(EmailJaExisteException.class)
        public ResponseEntity<ApiResponseError<Void>> handleEmailJaExiste( EmailJaExisteException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error( "Email já possui cadastro",exception.getMessage(), HttpStatus.CONFLICT.value(),request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ApiResponseError<Void>> handleSemCredencial(BadCredentialsException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error( "Usuario ou senha invalida", exception.getMessage(), HttpStatus.UNAUTHORIZED.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        @ExceptionHandler(CpfJaExisteException.class)
        public ResponseEntity<ApiResponseError<Void>> handleEmailJaExiste(CpfJaExisteException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("CPF já possui cadastro", exception.getMessage(), HttpStatus.CONFLICT.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponseError<Void>> handleValidaRequest(MethodArgumentNotValidException exception, HttpServletRequest request) {
                // Extrai cada erro no formato "campo: mensagem" (ex: "nome: informe o nome")
                List<String> errosDetalhados = exception.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> error.getDefaultMessage())
                                .toList();

                ApiResponseError<Void> response = ResponseUtil.error(errosDetalhados, "Erro de validação nos dados enviados", HttpStatus.BAD_REQUEST.value(),request.getRequestURI());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        @ExceptionHandler(ObjetoNulloException.class)
        public ResponseEntity<ApiResponseError<Void>> handleObjetoNull(ObjetoNulloException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("Informe o item no paramêtro", exception.getMessage(), HttpStatus.BAD_REQUEST.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        @ExceptionHandler(RecursoNaoEncontradoException.class)
        public ResponseEntity<ApiResponseError<Void>> handleNaoEncontrado(RecursoNaoEncontradoException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("Recurso não encontrado", exception.getMessage(), HttpStatus.NOT_FOUND.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        @ExceptionHandler (OperacaoNaoPermitidaException.class)
        public ResponseEntity<ApiResponseError<Void>> handleOperacaoNaoPermitidaException (OperacaoNaoPermitidaException exception, HttpServletRequest request){
                ApiResponseError<Void> response = ResponseUtil.error("Operação não permitida",  exception.getMessage(),  HttpStatus.CONFLICT.value(),  request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }
}
