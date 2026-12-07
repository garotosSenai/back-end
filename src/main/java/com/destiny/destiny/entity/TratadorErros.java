package com.destiny.destiny.entity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class TratadorErros {
    private static final Logger log = LoggerFactory.getLogger(TratadorErros.class);

    public static class RecursoNaoEncontradoException extends RuntimeException {
        public RecursoNaoEncontradoException(String mensagem) {
            super(mensagem);
        }
    }

    public static class RegraDeNegocioException extends RuntimeException {
        public RegraDeNegocioException(String mensagem) {
            super(mensagem);
        }
    }

    // 404: id não existe
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(RecursoNaoEncontradoException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage(), null);
    }

    // 400: regra de negócio violada
    @ExceptionHandler(RegraDeNegocioException.class)
    public ResponseEntity<Map<String, Object>> tratarRegraDeNegocio(RegraDeNegocioException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage(), null);
    }

    // 400: campos inválidos (@NotNull, @Email, @Size...)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        return resposta(HttpStatus.BAD_REQUEST, "Dados inválidos", campos);
    }

    // 400: JSON mal formado, data em formato errado, enum com valor que não existe
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST,
                "JSON inválido ou campo com valor incorreto (confira datas, enums e vírgulas)",
                e.getMostSpecificCause().getMessage());
    }

    // 400: id da URL com tipo errado (ex.: /api/usuarios/abc)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarTipoErrado(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST,
                "O parâmetro '" + e.getName() + "' está com valor inválido: " + e.getValue(), null);
    }

    // 400: parâmetro obrigatório da URL ausente (ex.: ?idUsuario=)
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> tratarParametroAusente(MissingServletRequestParameterException e) {
        return resposta(HttpStatus.BAD_REQUEST,
                "Parâmetro obrigatório ausente: " + e.getParameterName(), null);
    }

    // 409: o banco recusou (valor duplicado, texto grande demais, coluna obrigatória)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarBanco(DataIntegrityViolationException e) {
        log.error("Erro de integridade no banco", e);
        return resposta(HttpStatus.CONFLICT,
                "O banco de dados recusou a operação", e.getMostSpecificCause().getMessage());
    }

    // mantém o status quando o próprio código usa ResponseStatusException
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> tratarStatus(ResponseStatusException e) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", e.getReason() != null ? e.getReason() : "Erro");
        return ResponseEntity.status(e.getStatusCode()).body(corpo);
    }

    // RuntimeException "puro" (os que você ainda tem nos services) = erro de regra.
    // Qualquer outra (NullPointerException etc.) é bug: 500, com o tipo e a mensagem.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> tratarRuntime(RuntimeException e) {
        if (e.getClass() == RuntimeException.class) {
            return resposta(HttpStatus.BAD_REQUEST, e.getMessage(), null);
        }
        log.error("Erro inesperado", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno: " + e.getClass().getSimpleName(), e.getMessage());
    }

    private ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String erro, Object detalhe) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", erro);
        if (detalhe != null) {
            corpo.put("detalhe", detalhe);
        }
        return ResponseEntity.status(status).body(corpo);
    }
}

