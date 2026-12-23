package com.safekitchen.controller;

import com.safekitchen.service.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

// Catches errors in one place: web pages get error page, REST gets JSON
@ControllerAdvice
public class GlobalExceptionHandler {

    // Business rule errors (example: CLOSED hotel, duplicate log)
    @ExceptionHandler(BusinessException.class)
    public Object handleBusiness(BusinessException e, HttpServletRequest req) {
        // REST: return JSON error
        if (req.getRequestURI().startsWith("/api")) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
        // Web: show error page with message
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("message", e.getMessage());
        mav.setStatus(HttpStatus.BAD_REQUEST);
        return mav;
    }

    // Photo bigger than allowed size
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView handleUploadSize(MaxUploadSizeExceededException e) {
        ModelAndView mav = new ModelAndView("error");
        mav.addObject("message", "Photo is too large. Maximum size is 2 MB.");
        mav.setStatus(HttpStatus.PAYLOAD_TOO_LARGE);
        return mav;
    }

    // REST validation errors (@Valid with @RequestBody): return field messages
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> errors.put(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(errors);
    }
}
