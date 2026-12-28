package org.siwon.sprouty.global.common.response;

import lombok.Getter;

/**
 * 클라이언트의 요청이 정상적으로 처리되었을 경우 반환될 응답 래퍼 클래스
 *
 * @author 박 시 원
 * @version 1.0
 */
@Getter
public class ApiResponse<T> extends BaseResponse {

    private final T data;

    private ApiResponse(ResponseStatus status, T data) {
        super(status.getCode(), status.getMessage());
        this.data = data;
    }

    /**
     * 반환될 결과 데이터가 존재하지 않는 경우의 성공 응답 객체를 생성한다.
     *
     * @param status    응답 상태 관련 메타 정보들을 정의한 열거형
     * @return          생성된 응답 객체 반환
     */
    public static ApiResponse<Void> success(ResponseStatus status) {
        return new ApiResponse<>(status, null);
    }

    /**
     * 반환될 결과 데이터가 존재할 경우의 성공 응답 객체를 생성한다.
     *
     * @param status    응답 상태 관련 메타 정보들을 정의한 열거형
     * @param data      응답 바디에 포함되어 반환될 결과 데이터
     * @return          생성된 응답 객체 반환
     * @param <T>       결과 데이터 타입
     */
    public static <T> ApiResponse<T> success(ResponseStatus status, T data) {
        return new ApiResponse<>(status, data);
    }
}