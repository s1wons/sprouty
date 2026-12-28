package org.siwon.sprouty.global.common.response;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.MethodParameter;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * API 요청 처리를 위한 컨트롤러에서 반환되는 {@link ResponseEntity}를 가로채 {@link ApiResponse} 래핑을 수행하는 클래스
 *
 * @author 박 시 원
 * @version 1.0
 */
@RestControllerAdvice(basePackages = "org.siwon.sprouty")
@RequiredArgsConstructor
public class ApiResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private final ObjectMapper objectMapper;

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        Class<?> parameterType = returnType.getParameterType();
        /* 예외 처리 응답 및 파일 다운로드 요청에 대한 응답은 래핑 작업에서 제외한다. */
        if (returnType.hasMethodAnnotation(ExceptionHandler.class) || isBinaryResource(parameterType)) {
            return false;
        }
        return ResponseEntity.class.isAssignableFrom(parameterType);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType, ServerHttpRequest request,
                                  ServerHttpResponse response) {
        if (body instanceof Resource || body instanceof byte[]) {
            return body;
        }

        HttpStatus resolved = determineHttpStatus(response);
        ResponseStatus status = ResponseStatus.successOf(resolved);
        if (body == null) {
            return ApiResponse.success(status);
        }

        ApiResponse<?> responseBody = ApiResponse.success(status, body);
        if (body instanceof String) {
            return serializeToJson(response, responseBody);
        }
        return responseBody;
    }

    private boolean isBinaryResource(Class<?> clazz) {
        return Resource.class.isAssignableFrom(clazz) || byte[].class.isAssignableFrom(clazz);
    }

    private HttpStatus determineHttpStatus(ServerHttpResponse response) {
        if (response instanceof ServletServerHttpResponse servletServerHttpResponse) {
            int status = servletServerHttpResponse.getServletResponse().getStatus();
            HttpStatus resolved = HttpStatus.resolve(status);
            if (resolved != null) {
                return resolved;
            }
        }
        return HttpStatus.OK;
    }

    private Object serializeToJson(ServerHttpResponse response, ApiResponse<?> responseBody) {
        try {
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            return objectMapper.writeValueAsString(responseBody);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize response.", e);
        }
    }
}