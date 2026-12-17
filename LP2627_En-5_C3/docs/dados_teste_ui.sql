-- =============================================================================
-- Dados de teste completos para validação visual da interface JavaFX (C3)
-- Base de dados configurada em application.properties: perdidos_achados_c2
--
-- Como executar (MySQL Workbench / CLI):
--   1. Garantir que a Componente 2 já arrancou pelo menos uma vez (Hibernate ddl-auto=update)
--      para que todas as tabelas estejam criadas.
--   2. Executar este script sobre a base de dados perdidos_achados_c2.
--   3. Não altera o arranque automático da aplicação Spring Boot.
-- =============================================================================

USE perdidos_achados_c2;

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE agendamento;
TRUNCATE TABLE locky;
TRUNCATE TABLE reclamacao;
TRUNCATE TABLE objeto;
TRUNCATE TABLE ponto_locky;
TRUNCATE TABLE prateleira;
TRUNCATE TABLE armazem;
TRUNCATE TABLE utilizador;
TRUNCATE TABLE locais;

SET FOREIGN_KEY_CHECKS = 1;

-- =============================================================================
-- 1. LOCAIS (EDIFÍCIOS)
-- =============================================================================
INSERT INTO locais (id, nome_edificio, descricao_local, hora_inicio, hora_fim) VALUES
(1, 'Edifício Principal',  'Receção central e secretaria académica (Piso 0)', '08:30', '20:00'),
(2, 'Biblioteca Central',  'Balcão de atendimento e apoio ao estudo',         '09:00', '19:00'),
(3, 'Pavilhão Desportivo', 'Portaria do complexo desportivo',                 '08:00', '22:00');

-- =============================================================================
-- 2. UTILIZADORES (3 perfis + isolamento por local de trabalho)
--    Passwords em texto simples (validação direta em UtilizadorService.fazerLogin)
-- =============================================================================
INSERT INTO utilizador (id, tipo_utilizador, password, nome_utilizador, email, contacto, local_id) VALUES
(1, 'Administrador', 'admin123',   'Inês Santos',    'admin@upt.pt',           910000001, NULL),
(2, 'Funcionario',   'func123',    'Daniel Costa',   'func.principal@upt.pt',  910000002, 1),
(3, 'Funcionario',   'func123',    'Rita Moreira',   'func.biblioteca@upt.pt', 910000003, 2),
(4, 'Cliente',       'cliente123', 'Ana Ferreira',   'ana.cliente@upt.pt',     910000004, NULL),
(5, 'Cliente',       'cliente123', 'Bruno Martins',  'bruno.cliente@upt.pt',   910000005, NULL),
(6, 'Funcionario',   'func123',    'Carla Oliveira', 'carla.principal@upt.pt', 910000006, 1);

-- =============================================================================
-- 3. ARMAZÉNS E PRATELEIRAS
--    Armazém #1 e #3 têm objetos armazenados (DELETE devolve 409 Conflict).
--    Armazém #2 e #4 estão vazios (DELETE devolve 204 No Content).
-- =============================================================================
INSERT INTO armazem (id, nome_armazem, local_id) VALUES
(1, 'Armazém Central Piso 0',    1),
(2, 'Armazém Temporário (Vazio)', 1),
(3, 'Armazém Biblioteca',        2),
(4, 'Armazém Pavilhão (Vazio)',  3);

INSERT INTO prateleira (id, codigo_prateleira, lotacao_prateleira, armazem_id) VALUES
(1, 'P-A01', 10, 1),
(2, 'P-A02',  5, 1),
(3, 'P-V01',  5, 2),
(4, 'B-01',   8, 3),
(5, 'B-02',   4, 3),
(6, 'D-01',   6, 4);

-- =============================================================================
-- 4. PONTOS LOCKY
-- =============================================================================
INSERT INTO ponto_locky (id, nome, descricao, local_id) VALUES
(1, 'Locky Entrada Principal', 'Junto à receção principal, acesso 24h', 1),
(2, 'Locky Átrio Sul',         'Corredor sul junto ao bar',           1),
(3, 'Locky Biblioteca Piso 1', 'À entrada da sala de leitura',        2),
(4, 'Locky Pavilhão Entrada',  'Hall de entrada dos balneários',      3);

-- =============================================================================
-- 5. OBJETOS (vários estados: Em Armazém, Perdido, Autorizado, Em Cacifo,
--             Agendado, Concluído e Arquivado)
-- =============================================================================
INSERT INTO objeto (id, data_hora_perda, marca, tipo, cor, estado, utilizador_id, prateleira_id, associado_id, local_recolha_id) VALUES
-- Disponíveis em armazém (Edifício Principal)
(1,  DATE_SUB(NOW(), INTERVAL 5 DAY),  'Apple',    'Portátil',         'Cinzento',     'Em Armazém',                   2, 1,    NULL, 1),
(9,  DATE_SUB(NOW(), INTERVAL 2 DAY),  'Xiaomi',   'Powerbank',        'Preto',        'Em Armazém',                   2, 2,    NULL, 1),

-- Reservado para Locky L02 (Edifício Principal — pronto para "Preparar cacifos" do func.principal)
(2,  DATE_SUB(NOW(), INTERVAL 4 DAY),  'Sony',     'Auscultadores',    'Preto',        'Autorizado para Levantamento', 4, 1,    NULL, 1),

-- Depositados em cacifos OCUPADOS (Edifício Principal — L03 bloqueado c/ 5 tentativas; L04 normal c/ 1 tentativa)
(3,  DATE_SUB(NOW(), INTERVAL 6 DAY),  'Samsung',  'Telemóvel',        'Azul',         'Em Cacifo',                    4, NULL, NULL, 1),
(4,  DATE_SUB(NOW(), INTERVAL 3 DAY),  'Casio',    'Relógio',          'Prateado',     'Em Cacifo',                    5, NULL, NULL, 1),

-- Reservado para Locky B02 (Biblioteca Central — pronto para "Preparar cacifos" do func.biblioteca)
(5,  DATE_SUB(NOW(), INTERVAL 3 DAY),  'Eastpak',  'Mochila',          'Verde',        'Autorizado para Levantamento', 5, 4,    NULL, 2),

-- Presencial com agendamento futuro (Edifício Principal, Ana)
(6,  DATE_SUB(NOW(), INTERVAL 7 DAY),  'Ray-Ban',  'Óculos de Sol',    'Preto',        'Agendado para Levantamento',   4, 2,    NULL, 1),

-- Presencial aprovado ainda sem agendamento (Biblioteca Central, Bruno — pronto para criar agendamento)
(7,  DATE_SUB(NOW(), INTERVAL 2 DAY),  'Logitech', 'Rato Sem Fios',    'Branco',       'Autorizado para Levantamento', 5, 4,    NULL, 2),

-- Objeto perdido reportado pela cliente Ana (para "Os meus objetos" e "Correspondências")
(8,  DATE_SUB(NOW(), INTERVAL 1 DAY),  'Nike',     'Casaco',           'Azul Marinho', 'Perdido',                      4, NULL, NULL, 1),

-- Objetos arquivados (para testar o ecrã "Arquivo" do Administrador)
(10, DATE_SUB(NOW(), INTERVAL 20 DAY), 'HP',       'Carregador',       'Preto',        'Arquivado',                    4, NULL, NULL, 1),
(11, DATE_SUB(NOW(), INTERVAL 15 DAY), 'JBL',      'Coluna Bluetooth', 'Vermelho',     'Arquivado',                    5, NULL, NULL, 2),

-- Objeto concluído (para estatísticas de entregas e teste de arquivamento)
(12, DATE_SUB(NOW(), INTERVAL 10 DAY), 'Totto',    'Estojo',           'Cinzento',     'Concluído',                    4, NULL, NULL, 1);

-- =============================================================================
-- 6. RECLAMAÇÕES (Pendente, Aprovada LOCKY, Aprovada PRESENCIAL e Rejeitada)
-- =============================================================================
INSERT INTO reclamacao (id, data_reclamacao, detalhes, estado, motivo_rejeicao, utilizador_id, objeto_id, tipo_levantamento, local_levantamento_id, ponto_locky_id) VALUES
(1, DATE_SUB(NOW(), INTERVAL 2 DAY), 'Esqueci o portátil na sala 204, tem autocolante azul.',           'Pendente',  NULL,                                          4, 1, NULL,         NULL, NULL),
(2, DATE_SUB(NOW(), INTERVAL 3 DAY), 'Auscultadores Sony pretos perdidos no átrio principal.',          'Aprovada',  NULL,                                          4, 2, 'LOCKY',      1,    1),
(3, DATE_SUB(NOW(), INTERVAL 4 DAY), 'Telemóvel Samsung azul com capa transparente.',                   'Aprovada',  NULL,                                          4, 3, 'LOCKY',      1,    1),
(4, DATE_SUB(NOW(), INTERVAL 2 DAY), 'Relógio Casio prateado deixado junto à cantina.',                 'Aprovada',  NULL,                                          5, 4, 'LOCKY',      1,    1),
(5, DATE_SUB(NOW(), INTERVAL 2 DAY), 'Mochila Eastpak verde esquecida na sala de estudo.',              'Aprovada',  NULL,                                          5, 5, 'LOCKY',      2,    3),
(6, DATE_SUB(NOW(), INTERVAL 5 DAY), 'Óculos de sol Ray-Ban pretos com estojo castanho.',               'Aprovada',  NULL,                                          4, 6, 'PRESENCIAL', 1,    NULL),
(7, DATE_SUB(NOW(), INTERVAL 1 DAY), 'Rato Logitech branco perdido na mesa da biblioteca.',             'Aprovada',  NULL,                                          5, 7, 'PRESENCIAL', 2,    NULL),
(8, DATE_SUB(NOW(), INTERVAL 6 DAY), 'Powerbank preto perdido no parque de estacionamento.',            'Rejeitada', 'Descrição não corresponde ao objeto guardado.', 5, 9, NULL,         NULL, NULL);

-- =============================================================================
-- 7. CACIFOS LOCKY (LIVRE, RESERVADO, OCUPADO bloqueado e OCUPADO normal)
--    L03: OCUPADO + porta fechada + prazo futuro + 5 tentativas falhadas ->
--         Desbloqueio administrativo devolve 204 No Content!
--    L04: OCUPADO + porta fechada + prazo futuro + 1 tentativa falhada ->
--         Desbloqueio administrativo devolve 409 Conflict (permite testar alerta de erro).
-- =============================================================================
INSERT INTO locky (id, codigo_cacifo, estado, ponto_locky_id, reclamacao_id, objeto_id, codigo_acesso, prazo_levantamento, tentativas_falhadas, porta_aberta) VALUES
(1,  'L01', 'LIVRE',     1, NULL, NULL, NULL,       NULL,                                 0, 0),
(2,  'L02', 'RESERVADO', 1, 2,    NULL, NULL,       NULL,                                 0, 0),
(3,  'L03', 'OCUPADO',   1, 3,    3,    '48291035', DATE_ADD(NOW(), INTERVAL 36 HOUR),    5, 0),
(4,  'L04', 'OCUPADO',   1, 4,    4,    '73910462', DATE_ADD(NOW(), INTERVAL 24 HOUR),    1, 0),
(5,  'S01', 'LIVRE',     2, NULL, NULL, NULL,       NULL,                                 0, 0),
(6,  'S02', 'LIVRE',     2, NULL, NULL, NULL,       NULL,                                 0, 0),
(7,  'B01', 'LIVRE',     3, NULL, NULL, NULL,       NULL,                                 0, 0),
(8,  'B02', 'RESERVADO', 3, 5,    NULL, NULL,       NULL,                                 0, 0),
(9,  'D01', 'LIVRE',     4, NULL, NULL, NULL,       NULL,                                 0, 0),
(10, 'D02', 'LIVRE',     4, NULL, NULL, NULL,       NULL,                                 0, 0);

-- =============================================================================
-- 8. AGENDAMENTOS (agendamento futuro para testar Cliente e Funcionário)
-- =============================================================================
INSERT INTO agendamento (id, data_hora, utilizador_id, objeto_id) VALUES
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY) + INTERVAL 14 HOUR + INTERVAL 30 MINUTE, 4, 6);
