package com.chinaglia.condtruck.globalException;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.chinaglia.condtruck.DTO.response.ApiResponseError;
import com.chinaglia.condtruck.Util.ResponseUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.persistence.EntityNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        @ExceptionHandler(EmailJaExisteException.class)
        public ResponseEntity<ApiResponseError<Void>> handleEmailJaExiste( EmailJaExisteException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("E-mail já possui cadastro", exception.getMessage(), HttpStatus.CONFLICT.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ApiResponseError<Void>> handleSemCredencial(BadCredentialsException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("E-mail ou senha inválidos", exception.getMessage(), HttpStatus.UNAUTHORIZED.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        @ExceptionHandler(CpfJaExisteException.class)
        public ResponseEntity<ApiResponseError<Void>> handleCpfJaExiste(CpfJaExisteException exception, HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error("CPF já possui cadastro", exception.getMessage(), HttpStatus.CONFLICT.value(), request.getRequestURI());
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ApiResponseError<Void>> handleValidaRequest(MethodArgumentNotValidException exception, HttpServletRequest request) {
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
                ApiResponseError<Void> response = ResponseUtil.error("Parâmetro inválido", exception.getMessage(), HttpStatus.BAD_REQUEST.value(), request.getRequestURI());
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

        @ExceptionHandler(EntityNotFoundException.class)
        public ResponseEntity<ApiResponseError<Void>> handleEntityNotFound(EntityNotFoundException exception,
                        HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error(
                                "Recurso não encontrado",
                                exception.getMessage(),
                                HttpStatus.NOT_FOUND.value(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        @ExceptionHandler(PeriodoRelatorioInvalidoException.class)
        public ResponseEntity<ApiResponseError<Void>> handlePeriodoRelatorioInvalido(
                        PeriodoRelatorioInvalidoException exception,
                        HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error(
                                "Período do relatório inválido",
                                exception.getMessage(),
                                HttpStatus.BAD_REQUEST.value(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        @ExceptionHandler(RelatorioSemDadosException.class)
        public ResponseEntity<ApiResponseError<Void>> handleRelatorioSemDados(
                        RelatorioSemDadosException exception,
                        HttpServletRequest request) {
                ApiResponseError<Void> response = ResponseUtil.error(
                                "Nenhum dado encontrado",
                                exception.getMessage(),
                                HttpStatus.NOT_FOUND.value(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        @ExceptionHandler(ResponseStatusException.class)
        public ResponseEntity<ApiResponseError<Void>> handleResponseStatus(
                        ResponseStatusException exception,
                        HttpServletRequest request) {
                HttpStatus status = HttpStatus.resolve(exception.getStatusCode().value());
                if (status == null) {
                        status = HttpStatus.INTERNAL_SERVER_ERROR;
                }
                ApiResponseError<Void> response = ResponseUtil.error(
                                status.getReasonPhrase(),
                                exception.getReason() == null ? status.getReasonPhrase() : exception.getReason(),
                                status.value(),
                                request.getRequestURI());
                return ResponseEntity.status(status).body(response);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ApiResponseError<Void>> handleErroInterno(Exception exception,
                        HttpServletRequest request) {
                LOGGER.error("Erro interno em {} {}", request.getMethod(), request.getRequestURI(), exception);
                ApiResponseError<Void> response = ResponseUtil.error(
                                "Erro interno do servidor",
                                "Não foi possível processar a solicitação",
                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                request.getRequestURI());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
}
