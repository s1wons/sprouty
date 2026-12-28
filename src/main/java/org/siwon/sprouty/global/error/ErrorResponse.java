package org.siwon.sprouty.global.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.ConstraintViolation;
import lombok.Getter;
import org.siwon.sprouty.global.common.response.BaseResponse;
import org.siwon.sprouty.global.common.response.ResponseStatus;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.*;

/**
 * 클라이언트의 잘못된 요청 또는 서버 내 예외로 인해 에러가 발생했을 경우 반환될 응답 래퍼 클래스
 *
 * @author 박 시 원
 * @version 1.0
 */
@Getter
public class ErrorResponse extends BaseResponse {

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<ErrorDetail> errors;

    private ErrorResponse(ResponseStatus status, List<ErrorDetail> errors) {
        super(status.getCode(), status.getMessage());
        this.errors = (errors == null) ? Collections.emptyList() : errors;
    }

    private ErrorResponse(ResponseStatus status) {
        super(status.getCode(), status.getMessage());
    }

    /**
     * 사용자의 잘못된 요청이나 요청 파라미터로 인해 발생된 에러에 대한 실패 응답 객체를 생성한다.
     *
     * @param status    응답 상태 관련 메타 정보들을 정의한 열거형
     * @param errors    응답 바디에 담길 에러에 대한 상세 정보를 담은 리스트
     * @return          생성된 에러 응답 객체 반환
     */
    public static ErrorResponse fail(ResponseStatus status, List<ErrorDetail> errors) {
        return new ErrorResponse(status, errors);
    }

    /**
     * 서버 내 예외 발생으로 인한 에러 응답 객체를 생성한다.
     *
     * @param status    응답 상태 관련 메타 정보들을 정의한 열거형
     * @return          생성된 에러 응답 객체 반환
     */
    public static ErrorResponse error(ResponseStatus status) {
        return new ErrorResponse(status);
    }

    /**
     * 사용자의 요청 파라미터의 검증 실패로 인해 발생된 에러에 대한 정보를 담은 정적 중첩 클래스
     */
    @Getter
    public static class ErrorDetail {

        private final String field;

        private final String value;

        private final String message;

        private ErrorDetail(String field, Object value, String message) {
            this.field = field;
            this.value = Objects.toString(value, "");
            this.message = message;
        }

        /**
         * 단일 필드에 대한 에러 정보를 담은 리스트를 생성한다.
         *
         * @param field     에러가 발생한 필드명
         * @param value     사용자 입력값
         * @param message   에러가 발생된 원인
         * @return          에러 정보가 담긴 리스트 객체 반환
         */
        public static List<ErrorDetail> of(String field, Object value, String message) {
            return List.of(new ErrorDetail(field, value, message));
        }

        /**
         * 바인딩 검증 결과로부터 에러 정보를 담은 리스트를 생성한다.
         *
         * @param bindingResult     검증 오류가 담긴 객체
         * @return                  에러 정보가 담긴 리스트 객체 반환
         */
        public static List<ErrorDetail> of(BindingResult bindingResult) {
            List<FieldError> errors = bindingResult.getFieldErrors();
            return errors.stream()
                    .map(error -> new ErrorDetail(
                            error.getField(),
                            error.getRejectedValue(),
                            error.getDefaultMessage()
                    )).toList();
        }

        /**
         * 제약 조건 위반으로 인해 발생된 에러에 대한 정보를 담은 리스트를 생성한다.
         *
         * @param violations    검증 실패로 인해 발생된 제약 조건 위반 정보 객체
         * @return              에러 정보가 담긴 리스트 객체 반환
         */
        public static List<ErrorDetail> of(Set<ConstraintViolation<?>> violations) {
            List<ConstraintViolation<?>> errors = new ArrayList<>(violations);
            return errors.stream()
                    .map(error -> new ErrorDetail(
                            getPropertyName(error.getPropertyPath().toString()),
                            error.getInvalidValue(),
                            error.getMessage()
                    )).toList();
        }

        /**
         * 잘못된 타입의 요청 파라미터로 인해 발생된 에러에 대한 정보를 담은 리스트를 생성한다.
         *
         * @param e     요청 파라미터의 값이 잘못된 타입의 값으로 전달될 경우 발생되는 예외 객체
         * @return      에러 정보가 담긴 리스트 객체 반환
         */
        public static List<ErrorDetail> of(MethodArgumentTypeMismatchException e) {
            Class<?> requiredType = e.getRequiredType();
            String argumentType = (requiredType == null) ? null : requiredType.getSimpleName();
            String field = e.getName();
            String message = String.format("%s의 값은 %s 타입이어야 합니다.", field, argumentType);
            return of(field, e.getValue(), message);
        }

        private static String getPropertyName(String path) {
            return (path == null) ? "" : path.substring(path.lastIndexOf('.') + 1);
        }
    }
}