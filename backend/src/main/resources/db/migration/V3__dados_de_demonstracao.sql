-- Dados de demonstracao: cinco produtos, sete lotes e doze movimentacoes,
-- para as telas e o painel de alertas nao abrirem vazios.
--
-- As datas sao contadas a partir do dia em que o banco e criado (CURRENT_DATE),
-- para os alertas nao envelhecerem. Os ids nao sao fixos: cada linha procura
-- o produto pelo codigo, o lote pelo numero e o usuario pelo login.
--
-- O que cada produto mostra, num banco recem-criado:
--   MEDIC-001 Dipirona      dois lotes validos (a saida usa primeiro o que vence primeiro)
--   MEDIC-002 Amoxicilina   um lote vencido com quantidade (alerta "Lotes vencidos")
--   MEDIC-003 Paracetamol   um lote que vence em 15 dias (alerta "Lotes a vencer")
--   INSUM-001 Seringa       saldo zero (alerta "Produtos esgotados")
--   INSUM-002 Luva          saldo 12, minimo 20 (alerta "Produtos perto de esgotar")

INSERT INTO produto
  (codigo_interno, nome, categoria, forma_apresentacao, concentracao, unidade_medida,
   estoque_minimo, ativo, criado_em, atualizado_em)
VALUES
  ('MEDIC-001', 'Dipirona sódica', 'MEDICAMENTO', 'Comprimido', '500 mg', 'comprimido',
   50, TRUE, CURRENT_TIMESTAMP - INTERVAL '200 days', CURRENT_TIMESTAMP - INTERVAL '200 days'),
  ('MEDIC-002', 'Amoxicilina', 'MEDICAMENTO', 'Cápsula', '500 mg', 'cápsula',
   40, TRUE, CURRENT_TIMESTAMP - INTERVAL '200 days', CURRENT_TIMESTAMP - INTERVAL '200 days'),
  ('MEDIC-003', 'Paracetamol', 'MEDICAMENTO', 'Comprimido', '750 mg', 'comprimido',
   30, TRUE, CURRENT_TIMESTAMP - INTERVAL '200 days', CURRENT_TIMESTAMP - INTERVAL '200 days'),
  ('INSUM-001', 'Seringa descartável 10 ml', 'INSUMO', 'Unidade', NULL, 'unidade',
   100, TRUE, CURRENT_TIMESTAMP - INTERVAL '200 days', CURRENT_TIMESTAMP - INTERVAL '200 days'),
  ('INSUM-002', 'Luva de procedimento M', 'INSUMO', 'Caixa com 100', NULL, 'caixa',
   20, TRUE, CURRENT_TIMESTAMP - INTERVAL '200 days', CURRENT_TIMESTAMP - INTERVAL '200 days');

-- A quantidade_atual de cada lote ja e o resultado das movimentacoes mais abaixo:
-- entradas menos saidas mais estornos de saida.
INSERT INTO lote
  (produto_id, numero_lote, fabricante, data_validade, quantidade_atual, data_entrada, ativo)
VALUES
  ((SELECT id FROM produto WHERE codigo_interno = 'MEDIC-001'), 'DIP-2601',
   'Laboratório Minotauro', CURRENT_DATE + 120, 80,
   CURRENT_TIMESTAMP - INTERVAL '60 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'MEDIC-001'), 'DIP-2602',
   'Laboratório Minotauro', CURRENT_DATE + 400, 200,
   CURRENT_TIMESTAMP - INTERVAL '20 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'MEDIC-002'), 'AMX-2501',
   'Laboratório Shogun', CURRENT_DATE - 10, 30,
   CURRENT_TIMESTAMP - INTERVAL '180 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'MEDIC-002'), 'AMX-2601',
   'Laboratório Shogun', CURRENT_DATE + 300, 100,
   CURRENT_TIMESTAMP - INTERVAL '30 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'MEDIC-003'), 'PAR-2601',
   'Aldo Farmacêutica', CURRENT_DATE + 15, 60,
   CURRENT_TIMESTAMP - INTERVAL '90 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'INSUM-001'), 'SER-2601',
   'Cigano Hospitalar', CURRENT_DATE + 600, 0,
   CURRENT_TIMESTAMP - INTERVAL '45 days', TRUE),
  ((SELECT id FROM produto WHERE codigo_interno = 'INSUM-002'), 'LUV-2601',
   'Werdum Insumos', CURRENT_DATE + 500, 12,
   CURRENT_TIMESTAMP - INTERVAL '40 days', TRUE);

-- Uma entrada para cada lote, com a quantidade que chegou.
-- Quem registra a chegada de lote e a Farmaceutica (amanda.nunes).
INSERT INTO movimentacao (lote_id, tipo, quantidade, registrado_por_id, registrado_em)
VALUES
  ((SELECT id FROM lote WHERE numero_lote = 'AMX-2501'), 'ENTRADA', 30,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '180 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'PAR-2601'), 'ENTRADA', 60,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '90 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'DIP-2601'), 'ENTRADA', 100,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '60 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'SER-2601'), 'ENTRADA', 50,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '45 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'LUV-2601'), 'ENTRADA', 40,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '40 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'AMX-2601'), 'ENTRADA', 100,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '30 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'DIP-2602'), 'ENTRADA', 200,
   (SELECT id FROM usuario WHERE login = 'amanda.nunes'),
   CURRENT_TIMESTAMP - INTERVAL '20 days');

-- Quatro saidas, registradas pelo Auxiliar (charles.oliveira), cada uma para um setor.
INSERT INTO movimentacao
  (lote_id, tipo, quantidade, setor_destino, registrado_por_id, registrado_em)
VALUES
  ((SELECT id FROM lote WHERE numero_lote = 'SER-2601'), 'SAIDA', 50, 'Centro Cirúrgico',
   (SELECT id FROM usuario WHERE login = 'charles.oliveira'),
   CURRENT_TIMESTAMP - INTERVAL '12 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'LUV-2601'), 'SAIDA', 28, 'Pronto-Socorro',
   (SELECT id FROM usuario WHERE login = 'charles.oliveira'),
   CURRENT_TIMESTAMP - INTERVAL '8 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'DIP-2601'), 'SAIDA', 20, 'UTI Adulto',
   (SELECT id FROM usuario WHERE login = 'charles.oliveira'),
   CURRENT_TIMESTAMP - INTERVAL '5 days'),
  ((SELECT id FROM lote WHERE numero_lote = 'AMX-2601'), 'SAIDA', 10, 'Pediatria',
   (SELECT id FROM usuario WHERE login = 'charles.oliveira'),
   CURRENT_TIMESTAMP - INTERVAL '3 days');

-- Um estorno, registrado pelo Farmaceutico RT (anderson.silva): desfaz a saida da Amoxicilina.
-- Por isso o lote AMX-2601 continua com 100.
INSERT INTO movimentacao
  (lote_id, tipo, quantidade, movimentacao_origem_id, motivo, registrado_por_id, registrado_em)
VALUES
  ((SELECT id FROM lote WHERE numero_lote = 'AMX-2601'), 'ESTORNO', 10,
   (SELECT id FROM movimentacao
     WHERE tipo = 'SAIDA'
       AND lote_id = (SELECT id FROM lote WHERE numero_lote = 'AMX-2601')),
   'Quantidade digitada errada',
   (SELECT id FROM usuario WHERE login = 'anderson.silva'),
   CURRENT_TIMESTAMP - INTERVAL '2 days');
