package com.shopapi.ecommerceMini.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.lang.Nullable;
import org.jspecify.annotations.Nullable;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 1. Lỗi nghiệp vụ của ShopAPI (404, 409, 400...)
    @ExceptionHandler(AppException.class)
    public ProblemDetail handleAppException(AppException ex) {
        ErrorCode code = ex.getErrorCode();
        log.warn("{}: {}", code, ex.getMessage());
        return buildProblem(code, ex.getMessage());
    }

    // 2. Vi phạm ràng buộc database, ví dụ UNIQUE khi hai request cùng lúc vượt qua kiểm tra trùng
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Vi phạm ràng buộc dữ liệu: {}", ex.getMostSpecificCause().getMessage());
        return buildProblem(ErrorCode.DATA_CONFLICT, ErrorCode.DATA_CONFLICT.getDefaultMessage());
    }

    // 3. Mọi lỗi không lường trước: log đầy đủ, trả thông báo chung chung
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Lỗi không mong đợi", ex);
        return buildProblem(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getDefaultMessage());
    }

    // 4. Lỗi validation của @Valid @RequestBody
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<FieldErrorResponse> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new FieldErrorResponse(fe.getField(), fe.getDefaultMessage()))
                .toList();

        ProblemDetail problem = buildProblem(ErrorCode.VALIDATION_FAILED,
                ErrorCode.VALIDATION_FAILED.getDefaultMessage());
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 5. Lỗi validation của tham số (@PathVariable @Positive Long id...)
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        List<FieldErrorResponse> errors = new ArrayList<>();

        // Lỗi bên trong object (@Valid @RequestBody): lấy tên từng field của object
        ex.getBeanResults().forEach(beanResult ->
                beanResult.getFieldErrors().forEach(fe ->
                        errors.add(new FieldErrorResponse(fe.getField(), fe.getDefaultMessage()))));

        // Lỗi của tham số đơn (@Positive Long id): lấy tên tham số
        ex.getValueResults().forEach(valueResult ->
                valueResult.getResolvableErrors().forEach(error ->
                        errors.add(new FieldErrorResponse(
                                valueResult.getMethodParameter().getParameterName(),
                                error.getDefaultMessage()))));

        ProblemDetail problem = buildProblem(ErrorCode.VALIDATION_FAILED,
                ErrorCode.VALIDATION_FAILED.getDefaultMessage());
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 6. JSON sai cú pháp, hoặc sai kiểu ("price": "abc")
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        ProblemDetail problem = buildProblem(ErrorCode.MALFORMED_REQUEST,
                "Request body không đọc được. Kiểm tra cú pháp JSON và kiểu dữ liệu của từng field");
        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // 7. Bổ sung timestamp và errorCode cho MỌI lỗi mà lớp cha xử lý (404 đường dẫn, 405 sai method...)
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers,
            HttpStatusCode statusCode, WebRequest request) {

        if (body == null && ex instanceof ErrorResponse errorResponse) {
            body = errorResponse.updateAndGetBody(getMessageSource(), LocaleContextHolder.getLocale());
        }

        if (body instanceof ProblemDetail problem) {
            if (problem.getProperties() == null || !problem.getProperties().containsKey("errorCode")) {
                problem.setProperty("errorCode", "HTTP_" + statusCode.value());
            }
            if (!problem.getProperties().containsKey("timestamp")) {
                problem.setProperty("timestamp", Instant.now());
            }
        }
        return super.handleExceptionInternal(ex, body, headers, statusCode, request);
    }

    private ProblemDetail buildProblem(ErrorCode code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.getStatus(), detail);
        problem.setProperty("errorCode", code.name());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
