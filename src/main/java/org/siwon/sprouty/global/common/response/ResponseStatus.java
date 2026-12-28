package org.siwon.sprouty.global.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 응답 본문 구성시 사용될 응답 상태와 관련된 메타 정보들을 관리하는 열거형
 *
 * @author 박 시 원
 * @version 1.0
 */
@Getter
@RequiredArgsConstructor
public enum ResponseStatus {

    /**
     * 공통 성공 응답 코드
     */
    OK (HttpStatus.OK, 100000, "요청이 정상적으로 처리되었습니다."),
    CREATED (HttpStatus.CREATED, 101000, "리소스가 성공적으로 생성되었습니다."),

    /**
     * 공통 에러 응답 코드
     */
    INVALID_REQUEST_PARAMETER (HttpStatus.BAD_REQUEST, -800100, "요청 파라미터가 유효하지 않습니다."),
    UNSUPPORTED_HTTP_METHOD (HttpStatus.METHOD_NOT_ALLOWED, -805100, "지원하지 않는 HTTP 메소드 요청입니다."),
    INTERNAL_SERVER_ERROR (HttpStatus.INTERNAL_SERVER_ERROR, -900000, "내부 서버에 오류가 발생했습니다."),


    /**
     * 사용자 도메인 에러 응답 코드
     */
    ALREADY_EXISTS_EMAIL (HttpStatus.CONFLICT, -809111, "현재 사용 중인 이메일입니다."),
    ALREADY_EXISTS_NICKNAME (HttpStatus.CONFLICT, -809112, "현재 사용 중인 닉네임입니다."),
    USER_NOT_FOUND (HttpStatus.NOT_FOUND, -804210, "요청하신 사용자를 찾을 수 없습니다."),
    AUTHENTICATION_FAILED (HttpStatus.UNAUTHORIZED, -801310, "사용자 인증에 실패했습니다."),
    ACCESS_DENIED (HttpStatus.FORBIDDEN, -803310, "요청하신 리소스에 대한 접근 권한이 없습니다.")
    ;

    private final HttpStatus httpStatus;

    private final int code;

    private final String message;

    /**
     * 전달된 HTTP 상태 코드를 갖는 성공 응답 코드에 대한 상수를 반환한다.
     *
     * @param status                    HTTP 상태 코드
     * @return                          전달된 HTTP 상태 코드가 {@link HttpStatus#CREATED}일 경우 {@link #CREATED}, 그 외의 경우 {@link #OK} 반환
     * @throws IllegalArgumentException 전달된 상태 코드가 {@code null}이거나 {@code 2××} 성공 상태가 아닌 경우
     */
    public static ResponseStatus successOf(HttpStatus status) {
        if (status == null || !status.is2xxSuccessful()) {
            throw new IllegalArgumentException("Expected 2xx HttpStatus, but got '" + status + "'.");
        }
        return (status == HttpStatus.CREATED) ? CREATED : OK;
    }
}