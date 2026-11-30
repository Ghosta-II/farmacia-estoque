classDiagram
    direction TB

    class RuntimeException {
        <<Java>>
    }
    class RegraNegocioException
    class LoteVencidoException
    class SaldoInsuficienteException
    class DadoInvalidoException
    class RecursoNaoEncontradoException

    class MethodArgumentNotValidException {
        <<Spring>>
    }
    class HttpMessageNotReadableException {
        <<Spring>>
    }
    class MethodArgumentTypeMismatchException {
        <<Spring>>
    }

    class TratadorDeErros {
        <<RestControllerAdvice>>
        +tratarDadoInvalido(ex: DadoInvalidoException) ErroResponse
        +tratarValidacao(ex: MethodArgumentNotValidException) ErroResponse
        +tratarRequisicaoMalformada(ex: Exception) ErroResponse
        +tratarRecursoNaoEncontrado(ex: RecursoNaoEncontradoException) ErroResponse
        +tratarRegraNegocio(ex: RegraNegocioException) ErroResponse
    }

    class ErroResponse {
        <<record>>
        +status: int
        +erro: String
        +mensagem: String
        +momento: LocalDateTime
        +de(status: HttpStatus, mensagem: String) ErroResponse$
    }

    RuntimeException <|-- RegraNegocioException
    RuntimeException <|-- DadoInvalidoException
    RuntimeException <|-- RecursoNaoEncontradoException
    RegraNegocioException <|-- LoteVencidoException
    RegraNegocioException <|-- SaldoInsuficienteException

    TratadorDeErros ..> RegraNegocioException : 409 Conflict
    TratadorDeErros ..> DadoInvalidoException : 400 Bad Request
    TratadorDeErros ..> RecursoNaoEncontradoException : 404 Not Found
    TratadorDeErros ..> MethodArgumentNotValidException : 400 Bad Request
    TratadorDeErros ..> HttpMessageNotReadableException : 400 Bad Request
    TratadorDeErros ..> MethodArgumentTypeMismatchException : 400 Bad Request
    TratadorDeErros ..> ErroResponse : devolve
