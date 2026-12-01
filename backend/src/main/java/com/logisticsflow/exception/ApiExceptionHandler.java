package com.logisticsflow.exception;

import com.logisticsflow.controller.InventoryController;
import com.logisticsflow.controller.ProductController;
import com.logisticsflow.controller.SalesOrderController;
import com.logisticsflow.controller.ShipmentController;
import com.logisticsflow.controller.WarehouseController;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(
        assignableTypes = {
                WarehouseController.class,
                ProductController.class,
                InventoryController.class,
                SalesOrderController.class,
                ShipmentController.class
        }
)
public class ApiExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(
            IllegalArgumentException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );
    }

    @ExceptionHandler(BusinessConflictException.class)
    public ProblemDetail handleBusinessConflict(
            BusinessConflictException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolation(
            DataIntegrityViolationException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT,
                "The operation violates a database constraint."
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleInvalidRequestBody(
            HttpMessageNotReadableException exception
    ) {

        return ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid or missing request body."
        );
    }
}