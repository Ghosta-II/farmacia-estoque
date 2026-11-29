-- Usuarios iniciais, um de cada perfil. Todos entram com a senha de demonstracao;
-- o banco guarda apenas o hash BCrypt (custo 10).
INSERT INTO usuario (nome_completo, login, senha_hash, perfil, ativo, criado_em)
VALUES
  ('Vitor Belfort', 'vitor.belfort', '$2a$10$KVhoQOqW2h5DNRz6JHUBdu8dOtw/r3FtX/FykqeXuV/9VWNUD5X92', 'ADMINISTRADOR', TRUE, CURRENT_TIMESTAMP),
  ('Anderson Silva', 'anderson.silva', '$2a$10$5tNePYOAphN3Zo.HM9Vyp.HPLfYqTxDGp99ceX2mQJcxijKzgm.vi', 'FARMACEUTICO_RT', TRUE, CURRENT_TIMESTAMP),
  ('Amanda Nunes', 'amanda.nunes', '$2a$10$bBR8MhrzIgViEr.iXEJiMO/mwHZKHRjI4R7IMpC7LGMNSwvmiIqRS', 'FARMACEUTICO', TRUE, CURRENT_TIMESTAMP),
  ('Charles Oliveira', 'charles.oliveira', '$2a$10$ia07mOxZLDPQ/Ow4gk4oXejBqe0xHJxrsnscaCPC2MxhIdNJ8zCAq', 'AUXILIAR', TRUE, CURRENT_TIMESTAMP);
