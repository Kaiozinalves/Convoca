package com.esports.exception;

import com.convoca.framework.exception.AcessoNegadoException;
import com.convoca.framework.exception.CodigoConviteInvalidoException;
import com.convoca.framework.exception.EventoNaoEncontradoException;
import com.convoca.framework.exception.OperacaoInvalidaException;
import com.convoca.framework.exception.RecursoNaoEncontradoException;
import com.convoca.framework.exception.RequisicaoInvalidaException;
import com.esports.dto.response.ErroResponseDTO;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<ErroResponseDTO> acessoNegado(AcessoNegadoException exception) {
        return erro(HttpStatus.FORBIDDEN, exception.getMessage(), Map.of());
    }

    @ExceptionHandler({RecursoNaoEncontradoException.class,
            EventoNaoEncontradoException.class, CodigoConviteInvalidoException.class})
    public ResponseEntity<ErroResponseDTO> naoEncontrado(RuntimeException exception) {
        return erro(HttpStatus.NOT_FOUND, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(OperacaoInvalidaException.class)
    public ResponseEntity<ErroResponseDTO> operacaoInvalida(OperacaoInvalidaException exception) {
        return erro(HttpStatus.CONFLICT, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ResponseEntity<ErroResponseDTO> requisicaoInvalida(RequisicaoInvalidaException exception) {
        return erro(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> argumentosInvalidos(MethodArgumentNotValidException exception) {
        Map<String, String> detalhes = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                detalhes.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage()));
        return erro(HttpStatus.BAD_REQUEST, "A requisição contém campos inválidos.", detalhes);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErroResponseDTO> violacaoDeRestricao(ConstraintViolationException exception) {
        return erro(HttpStatus.BAD_REQUEST, exception.getMessage(), Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponseDTO> corpoInvalido(HttpMessageNotReadableException exception) {
        return erro(HttpStatus.BAD_REQUEST, "O corpo da requisição está ausente ou malformado.", Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponseDTO> conflitoDeDados(DataIntegrityViolationException exception) {
        return erro(HttpStatus.CONFLICT,
                "A operação conflita com um dado já cadastrado ou com uma regra do banco.", Map.of());
    }

    private ResponseEntity<ErroResponseDTO> erro(HttpStatus status,
                                                  String mensagem,
                                                  Map<String, String> detalhes) {
        return ResponseEntity.status(status)
                .body(new ErroResponseDTO(LocalDateTime.now(), mensagem, detalhes));
    }
}
