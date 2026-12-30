INSERT INTO arauto.usuarios (id, nome, usuario, senha, senha_provisoria, perfil, cargo, turno, ativo, ultimo_acesso) VALUES
    ('a1f04668-5a75-4b95-aa95-253ac3c35725', 'Marcos Ribeiro', 'marcos.ribeiro', '$2a$10$7L/.WF6QiEZad6HKpN2bjOUO8i54qJe9DBytgSWX9AA.HxjrRK4SC', FALSE, 'PORTEIRO', 'Porteiro', '06h às 18h', TRUE, now()),
    ('88120dc5-19bf-418e-9a3e-f0edbeacc821', 'Joana Melo', 'joana.melo', '$2a$10$7L/.WF6QiEZad6HKpN2bjOUO8i54qJe9DBytgSWX9AA.HxjrRK4SC', FALSE, 'PORTEIRO', 'Porteira', '18h às 06h', TRUE, now() - INTERVAL '18 hours'),
    ('a8aa6dbb-39ce-466e-a6d2-7bf9ca65d6d9', 'Antônio Farias', 'antonio.farias', '$2a$10$7L/.WF6QiEZad6HKpN2bjOUO8i54qJe9DBytgSWX9AA.HxjrRK4SC', FALSE, 'PORTEIRO', 'Porteiro', NULL, TRUE, now() - INTERVAL '9 hours'),
    ('790ed095-a825-4ea0-a19c-127d6a1a7ff6', 'Helena Prado', 'helena.prado', '$2a$10$7L/.WF6QiEZad6HKpN2bjOUO8i54qJe9DBytgSWX9AA.HxjrRK4SC', FALSE, 'SINDICO', 'Síndica', NULL, TRUE, now()),
    ('0ae1e454-b3af-40e2-8874-3c7f1c5cc61d', 'Otto Lins', 'otto.lins', '$2a$10$7L/.WF6QiEZad6HKpN2bjOUO8i54qJe9DBytgSWX9AA.HxjrRK4SC', FALSE, 'PORTEIRO', 'Porteiro', NULL, FALSE, now() - INTERVAL '87 days'),
    ('86161a3e-2690-4ed2-9144-787447a37d6e', 'Bruno Teles', 'bruno.teles', '$2a$10$RsdG9PAmhcVO.t9AUMWsV.jodGE5eVcLhhySTduW9Za86LSn069S2', TRUE, 'PORTEIRO', 'Porteiro', NULL, TRUE, NULL);
