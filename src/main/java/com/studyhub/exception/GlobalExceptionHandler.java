
package com.studyhub.exception;

import com.studyhub.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 处理业务异常
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(
            BusinessException e) {

        return ResponseEntity
                .status(e.getCode())
                .body(new Result<>(
                        e.getCode(),
                        e.getMessage(),
                        null));
    }

    // 2. 处理 DTO 参数校验异常
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(
            MethodArgumentNotValidException e) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("请求参数不合法");

        return ResponseEntity
                .badRequest()
                .body(new Result<>(400, message, null));
    }

    // 3. 处理请求体格式异常
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Result<Void>> handleBodyError(
            HttpMessageNotReadableException e) {

        return ResponseEntity
                .badRequest()
                .body(new Result<>(
                        400,
                        "请求体不能为空或格式不正确",
                        null
                ));
    }

    // 4. 处理业务参数不合法
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>> handleIllegalArgument(
            IllegalArgumentException e) {

        log.warn("请求参数不合法：{}", e.getMessage());

        return ResponseEntity
                .badRequest()
                .body(new Result<>(
                        400,
                        e.getMessage(),
                        null
                ));
    }

    // 5. 处理上传文件超过 Spring 限制
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Result<Void>> handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException e) {

        log.warn("上传文件超过服务器大小限制");

        return ResponseEntity
                .badRequest()
                .body(new Result<>(
                        400,
                        "上传文件过大，超过服务器允许的大小",
                        null
                ));
    }
}
