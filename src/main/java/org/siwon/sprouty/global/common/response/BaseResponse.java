package org.siwon.sprouty.global.common.response;

import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 응답 바디에 필수적으로 포함되어야 할 속성들을 정의한 상위 클래스
 *
 * @author 박 시 원
 * @version 1.0
 */
@Getter
public abstract class BaseResponse {

    private final LocalDateTime timestamp;

    private final int code;

    private final String message;

    protected BaseResponse(int code, String message) {
        this.timestamp = LocalDateTime.now();
        this.code = code;
        this.message = message;
    }
}