package nl.guidobreuer.webodesolver.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler {

	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleInvalidInputException(Exception ex) {
		System.err.println(ex.getMessage());
		
		String errorMessage = ex.getClass().getSimpleName() + ": " + ex.getMessage();
		
		return ResponseEntity
				    .status(HttpStatus.INTERNAL_SERVER_ERROR)
				    .body(errorMessage);
	}
	
}
