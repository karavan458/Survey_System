-- 부서
INSERT INTO department (name, description, created_at, updated_at)
VALUES ('테스트팀', '테스트용 부서', NOW(), NOW());
SET @dept_id = LAST_INSERT_ID();

-- 작성자(관리자)
INSERT INTO user (email, password, name, position, hire_date, role, department_id, created_at, updated_at)
VALUES ('admin_test@test.com', 'dummy', '관리자테스트', '팀장', '2020-01-01', 'ADMIN', @dept_id, NOW(), NOW());
SET @creator_id = LAST_INSERT_ID();

-- 응답자
INSERT INTO user (email, password, name, position, hire_date, role, department_id, created_at, updated_at)
VALUES ('respondent_test@test.com', 'dummy', '응답자테스트', '사원', '2023-01-01', 'EMPLOYEE', @dept_id, NOW(), NOW());
SET @respondent_id = LAST_INSERT_ID();

-- 설문 (ACTIVE, 오늘 날짜가 기간 안에 있음)
INSERT INTO survey (title, description, is_anonymous, start_date, end_date, status, creator_id, created_at, updated_at)
VALUES ('테스트 설문', 'Response 도메인 검증용', 0, '2026-11-01', '2026-12-31', 'ACTIVE', @creator_id, NOW(), NOW());
SET @survey_id = LAST_INSERT_ID();

-- 문항1: SINGLE_CHOICE (필수)
INSERT INTO question (content, type, order_num, is_required, is_satisfaction, survey_id, created_at, updated_at)
VALUES ('가장 좋아하는 프로그래밍 언어는?', 'SINGLE_CHOICE', 1, 1, 0, @survey_id, NOW(), NOW());
SET @q1_id = LAST_INSERT_ID();

-- 문항2: MULTI_CHOICE (선택)
INSERT INTO question (content, type, order_num, is_required, is_satisfaction, survey_id, created_at, updated_at)
VALUES ('관심있는 기술 스택을 모두 선택하세요', 'MULTI_CHOICE', 2, 0, 0, @survey_id, NOW(), NOW());
SET @q2_id = LAST_INSERT_ID();

-- 문항3: TEXT (선택)
INSERT INTO question (content, type, order_num, is_required, is_satisfaction, survey_id, created_at, updated_at)
VALUES ('자유롭게 의견을 남겨주세요', 'TEXT', 3, 0, 0, @survey_id, NOW(), NOW());
SET @q3_id = LAST_INSERT_ID();

-- 문항4: RATING (만족도, 필수, 항상 마지막)
INSERT INTO question (content, type, order_num, is_required, is_satisfaction, survey_id, created_at, updated_at)
VALUES ('이번 설문에 대한 만족도는?', 'RATING', 4, 1, 1, @survey_id, NOW(), NOW());
SET @q4_id = LAST_INSERT_ID();

-- 문항1 옵션 3개
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('Java', 1, @q1_id, NOW(), NOW());
SET @q1_opt1 = LAST_INSERT_ID();
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('Python', 2, @q1_id, NOW(), NOW());
SET @q1_opt2 = LAST_INSERT_ID();
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('JavaScript', 3, @q1_id, NOW(), NOW());
SET @q1_opt3 = LAST_INSERT_ID();

-- 문항2 옵션 3개
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('Spring', 1, @q2_id, NOW(), NOW());
SET @q2_opt1 = LAST_INSERT_ID();
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('React', 2, @q2_id, NOW(), NOW());
SET @q2_opt2 = LAST_INSERT_ID();
INSERT INTO question_option (content, order_num, question_id, created_at, updated_at) VALUES ('Docker', 3, @q2_id, NOW(), NOW());
SET @q2_opt3 = LAST_INSERT_ID();