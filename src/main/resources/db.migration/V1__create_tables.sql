CREATE TABLE tb_usuarios (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             nome VARCHAR(100) NOT NULL,
                             email VARCHAR(100) NOT NULL UNIQUE,
                             senha VARCHAR(255) NOT NULL,
                             tipo VARCHAR(20) NOT NULL,
                             data_nascimento DATE,
                             peso DECIMAL(5,2),
                             altura DECIMAL(3,2),
                             condicoes_saude TEXT,
                             celular VARCHAR(20),
                             cref VARCHAR(20),
                             ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE tb_treinos (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            nome VARCHAR(100) NOT NULL,
                            aluno_id BIGINT,
                            CONSTRAINT fk_treino_aluno FOREIGN KEY (aluno_id) REFERENCES tb_usuarios (id)
);

CREATE TABLE tb_exercicios (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               nome VARCHAR(100),
                               series VARCHAR(50),
                               repeticoes VARCHAR(50),
                               carga DECIMAL(5,2),
                               observacao TEXT,
                               treino_id BIGINT,
                               CONSTRAINT fk_exercicio_treino FOREIGN KEY (treino_id) REFERENCES tb_treinos (id)
);

CREATE TABLE tb_logs_treino (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                aluno_id BIGINT NOT NULL,
                                treino_id BIGINT NOT NULL,
                                data DATE NOT NULL,
                                peso_utilizado DECIMAL(5,2),
                                repeticoes_feitas INT,
                                calorias_gastas INT,
                                CONSTRAINT fk_log_aluno FOREIGN KEY (aluno_id) REFERENCES tb_usuarios(id),
                                CONSTRAINT fk_log_treino FOREIGN KEY (treino_id) REFERENCES tb_treinos(id)
);
ALTER TABLE tb_treinos ADD COLUMN dia_semana VARCHAR(20);
