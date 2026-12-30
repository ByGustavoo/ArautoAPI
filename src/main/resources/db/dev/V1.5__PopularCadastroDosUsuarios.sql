UPDATE arauto.usuarios SET data_criacao = now() - INTERVAL '300 days';

UPDATE arauto.usuarios SET id_cadastrado_por = '790ed095-a825-4ea0-a19c-127d6a1a7ff6'
WHERE id <> '790ed095-a825-4ea0-a19c-127d6a1a7ff6';

UPDATE arauto.usuarios SET id_desativado_por = '790ed095-a825-4ea0-a19c-127d6a1a7ff6', desativado_em = now() - INTERVAL '80 days'
WHERE id = '0ae1e454-b3af-40e2-8874-3c7f1c5cc61d';

INSERT INTO arauto.nomes_anteriores (id_usuario, nome) VALUES
    ('88120dc5-19bf-418e-9a3e-f0edbeacc821', 'Joana Ramos');