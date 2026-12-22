UPDATE tb_moradores
SET cpf = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(cpf, '.', ''), '-', ''), '/', ''), ' ', ''), '´', '');

UPDATE tb_usuario
SET email = LOWER(TRIM(email));

ALTER TABLE tb_moradores
    MODIFY cpf VARCHAR(11) NOT NULL,
    MODIFY nome VARCHAR(255) NOT NULL,
    MODIFY telefone VARCHAR(255) NOT NULL,
    MODIFY bloco VARCHAR(255) NOT NULL,
    MODIFY apartamento VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uk_tb_moradores_cpf UNIQUE (cpf);

ALTER TABLE tb_usuario
    MODIFY nome VARCHAR(255) NOT NULL,
    MODIFY email VARCHAR(255) NOT NULL,
    MODIFY senha VARCHAR(255) NOT NULL,
    ADD CONSTRAINT uk_tb_usuario_email UNIQUE (email);

CREATE INDEX idx_tb_moradores_status_bloco_apartamento
    ON tb_moradores(status, bloco, apartamento);

CREATE INDEX idx_tb_entrega_status_chegada
    ON tb_entrega(status, data_hora_chegada);

CREATE INDEX idx_tb_entrega_morador
    ON tb_entrega(morador_id);
