-- Dados iniciais da Loja de Suplementos Proteicos (executado em dev e test).
-- Senha de todos os usuarios: senha123

insert into estado (nome, sigla, idregiao, version) values('Tocantins', 'TO', 3, 0);
insert into estado (nome, sigla, idregiao, version) values('Goias', 'GO', 1, 0);
insert into estado (nome, sigla, idregiao, version) values('Sao Paulo', 'SP', 4, 0);
insert into estado (nome, sigla, idregiao, version) values('Bahia', 'BA', 2, 0);
insert into estado (nome, sigla, idregiao, version) values('Parana', 'PR', 5, 0);

insert into municipio (nome, id_estado, version) values ('Palmas', 1, 0);
insert into municipio (nome, id_estado, version) values ('Araguaina', 1, 0);
insert into municipio (nome, id_estado, version) values ('Gurupi', 1, 0);
insert into municipio (nome, id_estado, version) values ('Porto Nacional', 1, 0);
insert into municipio (nome, id_estado, version) values ('Goiania', 2, 0);
insert into municipio (nome, id_estado, version) values ('Anapolis', 2, 0);
insert into municipio (nome, id_estado, version) values ('Sao Paulo', 3, 0);
insert into municipio (nome, id_estado, version) values ('Campinas', 3, 0);
insert into municipio (nome, id_estado, version) values ('Salvador', 4, 0);
insert into municipio (nome, id_estado, version) values ('Curitiba', 5, 0);

-- Marcas (ficticias)
insert into marca (nome, paisOrigem, site, version) values ('ProForce Nutrition', 'Brasil', 'www.proforce.example', 0);
insert into marca (nome, paisOrigem, site, version) values ('Titan Labs', 'Estados Unidos', 'www.titanlabs.example', 0);
insert into marca (nome, paisOrigem, site, version) values ('VegPower', 'Brasil', 'www.vegpower.example', 0);
insert into marca (nome, paisOrigem, site, version) values ('Muscle Prime', 'Brasil', 'www.muscleprime.example', 0);

-- Produtos (tipo de proteina: 1 concentrado, 2 isolado, 3 hidrolisado, 4 caseina, 5 albumina, 6 vegetal, 7 blend)
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Whey Protein Concentrado 900g', 'Whey concentrado de alta qualidade para o dia a dia.', 129.90, 50, 900, 'Chocolate', 30, 21.0, 1, 1, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Whey Protein Concentrado 900g', 'Whey concentrado de alta qualidade para o dia a dia.', 129.90, 35, 900, 'Baunilha', 30, 21.0, 1, 1, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Whey Isolado Zero Lactose 900g', 'Whey isolado com baixo teor de carboidratos e gorduras.', 219.90, 20, 900, 'Morango', 30, 26.0, 2, 2, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Whey Hidrolisado 450g', 'Rapida absorcao, ideal para o pos-treino.', 189.90, 4, 450, 'Cookies', 30, 25.0, 3, 2, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Caseina Micelar 600g', 'Liberacao lenta, indicada para antes de dormir.', 149.90, 15, 600, 'Chocolate', 30, 24.0, 4, 4, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Albumina 500g', 'Proteina da clara do ovo desidratada.', 59.90, 40, 500, 'Natural', 30, 24.0, 5, 4, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Proteina Vegana Ervilha e Arroz 500g', 'Blend vegetal sem lactose e sem gluten.', 139.90, 25, 500, 'Cacau', 35, 22.0, 6, 3, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Blend 3W 1,8kg', 'Mistura de whey concentrado, isolado e hidrolisado.', 249.90, 0, 1800, 'Chocolate', 40, 28.0, 7, 1, true, 0);
insert into produto (nome, descricao, preco, estoque, pesoGramas, sabor, doseGramas, proteinaPorDose, idTipoProteina, id_marca, ativo, version)
values ('Whey Edicao Limitada 900g', 'Produto descontinuado (inativo).', 99.90, 10, 900, 'Pacoca', 30, 20.0, 1, 4, false, 0);

-- Pessoas
insert into pessoa (nome, cpf, email, version) values ('Administrador da Loja', '11111111111', 'admin@suplementos.example', 0);
insert into pessoa (nome, cpf, email, version) values ('Carlos Funcionario Souza', '22222222222', 'carlos@suplementos.example', 0);
insert into pessoa (nome, cpf, email, version) values ('Ana Cliente Lima', '33333333333', 'ana.cliente@email.example', 0);
insert into pessoa (nome, cpf, email, version) values ('Bruno Cliente Rocha', '44444444444', 'bruno.cliente@email.example', 0);

-- Enderecos (classificacao: 1 casa, 2 trabalho, 3 outro)
insert into endereco (logradouro, numero, complemento, bairro, cep, classificacao, id_municipio, id_pessoa, version)
values ('Quadra 104 Sul, Rua SE 5', '10', 'Apto 201', 'Plano Diretor Sul', '77020018', 1, 1, 3, 0);
insert into endereco (logradouro, numero, complemento, bairro, cep, classificacao, id_municipio, id_pessoa, version)
values ('Avenida JK', '1500', 'Sala 3', 'Centro', '77001002', 2, 1, 3, 0);
insert into endereco (logradouro, numero, complemento, bairro, cep, classificacao, id_municipio, id_pessoa, version)
values ('Rua 7', '88', null, 'Setor Oeste', '74110010', 1, 5, 4, 0);

insert into funcionario (matricula, cargo, dataAdmissao, id_pessoa, version) values ('F0001', 'Vendedor', '2025-02-10', 2, 0);

insert into cliente (telefone, dataNascimento, id_pessoa, version) values ('63991234567', '1998-05-20', 3, 0);
insert into cliente (telefone, dataNascimento, id_pessoa, version) values ('62992345678', '2001-11-02', 4, 0);

-- Usuarios (senha: senha123)
insert into usuario (login, senha, id_pessoa, version) values ('admin', '$2a$12$9u/4I9NLg1lVKIlugabDQeATGIXzsISnIbtATXo09gIPa7W4FWiPW', 1, 0);
insert into usuario (login, senha, id_pessoa, version) values ('funcionario', '$2a$12$9u/4I9NLg1lVKIlugabDQeATGIXzsISnIbtATXo09gIPa7W4FWiPW', 2, 0);
insert into usuario (login, senha, id_pessoa, version) values ('cliente', '$2a$12$9u/4I9NLg1lVKIlugabDQeATGIXzsISnIbtATXo09gIPa7W4FWiPW', 3, 0);
insert into usuario (login, senha, id_pessoa, version) values ('bruno', '$2a$12$9u/4I9NLg1lVKIlugabDQeATGIXzsISnIbtATXo09gIPa7W4FWiPW', 4, 0);

-- Perfis (1 ADM, 2 FUNCIONARIO, 3 CLIENTE)
insert into usuario_perfil (id_usuario, id_perfil) values (1, 1);
insert into usuario_perfil (id_usuario, id_perfil) values (2, 2);
insert into usuario_perfil (id_usuario, id_perfil) values (3, 3);
insert into usuario_perfil (id_usuario, id_perfil) values (4, 3);

-- Lista de desejos da cliente Ana
insert into lista_desejo (id_cliente, id_produto) values (1, 3);
insert into lista_desejo (id_cliente, id_produto) values (1, 5);
