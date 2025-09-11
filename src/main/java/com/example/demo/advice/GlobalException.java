package com.example.demo.advice;

    import com.example.demo.exception.InvalidActiveException;
    import com.example.demo.exception.InvalidAgeException;
    import org.springframework.http.HttpStatus;
    import org.springframework.web.bind.MethodArgumentNotValidException;
    import org.springframework.web.bind.annotation.ExceptionHandler;
    import org.springframework.web.bind.annotation.ResponseStatus;
    import org.springframework.web.bind.annotation.RestControllerAdvice;
    import org.springframework.web.server.ResponseStatusException;

    import java.util.stream.Collectors;

@RestControllerAdvice
    public class GlobalException {
        @ExceptionHandler(ResponseStatusException.class)
        @ResponseStatus(HttpStatus.NOT_FOUND)
        public ResponseException handleResponseStatusException(ResponseStatusException e) {
            return new ResponseException(e.getMessage());
        }

        @ExceptionHandler(InvalidAgeException.class)
        @ResponseStatus(HttpStatus.BAD_REQUEST)
        public ResponseException handleInvalidAgeException(InvalidAgeException e) {
            return new ResponseException(e.getMessage());
        }

        @ExceptionHandler(InvalidActiveException.class)
        @ResponseStatus(HttpStatus.BAD_REQUEST)
        public ResponseException handleInvalidAgeException(InvalidActiveException e) {
            return new ResponseException(e.getMessage());
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ErrorResponse handleArgumentNotValidException(MethodArgumentNotValidException e) {
            String errorMessage = e.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.joining(" | "));

            return new ErrorResponse(errorMessage);
        }
    }