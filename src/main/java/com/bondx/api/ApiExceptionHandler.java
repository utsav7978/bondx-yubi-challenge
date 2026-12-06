package com.bondx.api;
import com.bondx.api.ApiDtos.ApiResponse; import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*; import java.util.*; import org.slf4j.Logger; import org.slf4j.LoggerFactory;
@RestControllerAdvice public class ApiExceptionHandler {
 private static final Logger log=LoggerFactory.getLogger(ApiExceptionHandler.class);
 @ExceptionHandler(NoSuchElementException.class) ResponseEntity<ApiResponse<Map<String,String>>> missing(NoSuchElementException e){return ResponseEntity.status(404).body(new ApiResponse<>(false,Map.of("error",e.getMessage()),"Not found"));}
 @ExceptionHandler({IllegalArgumentException.class,IllegalStateException.class}) ResponseEntity<ApiResponse<Map<String,String>>> invalid(RuntimeException e){return ResponseEntity.badRequest().body(new ApiResponse<>(false,Map.of("error",String.valueOf(e.getMessage())),"Invalid request"));}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ApiResponse<Map<String,String>>> validation(MethodArgumentNotValidException e){String msg=e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).findFirst().orElse("Validation failed");return ResponseEntity.badRequest().body(new ApiResponse<>(false,Map.of("error",msg),"Validation failed"));}
 @ExceptionHandler(Exception.class) ResponseEntity<ApiResponse<Map<String,String>>> unexpected(Exception e){log.error("Unhandled API error",e);return ResponseEntity.status(500).body(new ApiResponse<>(false,Map.of("error","Unexpected server error"),"Internal error"));}
}
