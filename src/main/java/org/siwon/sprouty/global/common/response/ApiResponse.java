package org.siwon.sprouty.global.common.response;

/**
 * 클라이언트 요청이 정상적으로 처리되었을 경우 반환될 응답 클래스
 *
 * @author 박 시 원
 * @version 1.0
 * @param <T> 응답 바디부에 포함될 결과 데이터 타입
 */
public class ApiResponse<T> extends BasicResponse {

    private final T data;

    private ApiResponse(ResponseStatus status, T data) {
        super(status.getCode(), status.getMessage());
        this.data = data;
    }

    /**
     * 반환될 결과 데이터가 존재하지 않는 경우 성공 응답 객체를 생성한다.
     *
     * @param status    응답 상태와 관련된 메타 정보들을 정의한 열거형
     * @return          생성된 응답 객체 반환
     */
    public static ApiResponse<Void> success(ResponseStatus status) {
        return new ApiResponse<>(status, null);
    }

    /**
     * 반환될 결과 데이터가 존재하는 경우 성공 응답 객체를 생성한다.
     *
     * @param status    응답 상태와 관련된 메타 정보들을 정의한 열거형
     * @param data      응답 바디부에 포함되어 반환될 결과 데이터
     * @return          생성된 응답 객체 반환
     * @param <T>       결과 데이터의 타입
     */
    public static <T> ApiResponse<T> success(ResponseStatus status, T data) {
        return new ApiResponse<>(status, data);
    }
}