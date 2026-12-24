-- V2: seed de locais iniciais (idempotente)
INSERT INTO locais (nome, tipo, detalhes, criador)
VALUES
  ('ISPTEC - DTI', 'GPS', 'Campus ISPTEC, Talatona, Luanda', 'Sistema'),
  ('ISPTEC - Biblioteca', 'GPS', 'Campus ISPTEC, Talatona, Luanda', 'Sistema'),
  ('Rede ISPTEC-Admin', 'Wi-Fi', 'SSID: ISPTEC-Admin', 'Sistema')
ON CONFLICT (nome) DO NOTHING;
