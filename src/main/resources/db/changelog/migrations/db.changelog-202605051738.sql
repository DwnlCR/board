--liquibase formatted sql
--changeset Dwnl:202605051738
--comment: boards table create

CREATE TABLE BOARDS(
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL
)ENGINE=InnoDB

--rollback DROP TABLE BOARDS
