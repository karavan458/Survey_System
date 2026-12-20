package com.survey.surveysystem.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.*;

@Getter
public enum ErrorCode {

    ENTITY_NOT_FOUND(NOT_FOUND, "요청한 리소스를 찾을 수 없습니다."),
    INVALID_INPUT_VALUE(BAD_REQUEST, "입력값이 올바르지 않습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    DUPLICATE_EMAIL(CONFLICT, "중복된 이메일입니다."),
    INVALID_SURVEY_TRANSITION(BAD_REQUEST, "유효하지 않은 설문 상태 변경입니다."),
    QUESTION_OPTION_REQUIRED(BAD_REQUEST, "선택형 문항은 최소 1개 이상의 답이 필요합니다."),
    SURVEY_NOT_EDITABLE(FORBIDDEN, "DRAFT 상태의 설문만 수정 가능합니다."),
    SATISFACTION_QUESTION_INVALID(BAD_REQUEST, "만족도 문항은 1개이여야 합니다."),
    SATISFACTION_MUST_BE_RATING(BAD_REQUEST, "만족도 문항은 RATING 타입이어야 합니다."),
    INVALID_TARGET_DEPARTMENT_FOR_MANAGER(FORBIDDEN, "매니저는 본인의 소속 부서만 타겟으로 지정할 수 있습니다."),
    SURVEY_NOT_ACTIVE(BAD_REQUEST, "ACTIVE 상태의 설문만 응답가능 합니다."),
    SURVEY_NOT_IN_PERIOD(BAD_REQUEST, "응답 가능 기간이 아닙니다."),
    NOT_SURVEY_TARGET(FORBIDDEN, "이 설문의 응답 대상이 아닙니다."),
    ALREADY_RESPONDED(CONFLICT, "이미 설문에 응답하셨습니다."),
    REQUIRED_QUESTION_NOT_ANSWERED(BAD_REQUEST, "필수 문항에 응답하지 않았습니다."),
    SURVEY_HAS_RESPONSE(CONFLICT, "응답이 존재하는 설문을 DRAFT로 되돌릴 수 없습니다."),
    INVALID_ANSWER_OPTION(BAD_REQUEST, "선택한 옵션이 유효하지 않습니다."),
    ANSWER_TEXT_TOO_LONG(BAD_REQUEST, "답변은 500자를 초과할 수 없습니다."),
    INVALID_RATING_VALUE(BAD_REQUEST, "점수는 1 ~ 5 사이여야 합니다."),
    INVALID_USER_STATUS_TRANSITION(BAD_REQUEST, "유효하지 않은 사용자 상태 변경입니다."),
    INVALID_CREDENTIALS(UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    EMAIL_NOT_VERIFIED(FORBIDDEN, "이메일 승인이 필요합니다."),
    PENDING_EMAIL_EXISTS(CONFLICT, "이메일 인증 대기 중인 계정입니다. 인증코드를 재발송 해주세요"),
    APPROVAL_PENDING(FORBIDDEN, "관리자 승인 대기 중입니다."),
    ADMIN_ONLY(FORBIDDEN, "관리자만 수행 가능합니다.");

    private final HttpStatus httpStatus;
    private final String message;

    ErrorCode(HttpStatus httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }
}
