package com.attraction.hospitalproject.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public String handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                   RedirectAttributes redirectAttributes) {
        String paramName = ex.getName();
        String message = "Dữ liệu không hợp lệ cho " + paramName;
        redirectAttributes.addFlashAttribute("error", message);

        // Redirect to appointment form
        return "redirect:/patient/appointments/new";
    }
}


