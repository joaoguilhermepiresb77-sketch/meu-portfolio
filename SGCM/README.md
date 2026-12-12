# SGCM - Sistema de Gerenciamento de Clínica Médica

Projeto Java desktop com Swing, organizado em camadas e configurado para Apache NetBeans + Maven.

## Banco de dados

A aplicação conecta ao MariaDB:
- Banco: `sgcm_clinica`
- Host/porta: `localhost:3306`
- Driver JDBC: MariaDB `3.5.3`
- Usuário da aplicação: `sgcm_app`

As credenciais ficam em `src/main/resources/config.properties`. Não publique esse arquivo em repositórios públicos.

O arquivo `banco/schema.sql` documenta as tabelas atuais e usa `CREATE TABLE IF NOT EXISTS`; ele não contém comandos DROP e não apaga registros.

## Funcionalidades

- **Login:** autenticação e controle de perfil.
- **Dashboard:** indicadores da clínica.
- **Médicos, pacientes e atendentes:** cadastro, listagem, busca, edição e exclusão, respeitando as regras de relacionamento do banco.
- **Consultas:** agendamento, busca, edição/remarcação enquanto estiver agendada, cancelamento e marcação como realizada.
- **Relatórios:** filtro por período, médico e situação; visualização em tabela e exportação para PDF.
- **PDF:** identificação do SGCM, filtros aplicados, data de emissão, usuário responsável, listagem das consultas e resumo de totais por situação.

O relatório abre inicialmente filtrado para consultas realizadas no mês atual. É possível alterar o período, o médico e a situação antes de visualizar ou gerar o PDF.

## Cadastros alinhados ao banco

- **Médicos:** nome, CRM, especialidade, telefone e e-mail.
- **Pacientes:** nome, CPF, nascimento, telefone, e-mail e endereço. O banco atual não possui coluna de convênio; o sistema mantém “Particular” como valor interno, sem gravá-lo.
- **Atendentes:** nome, CPF, telefone, e-mail e login de acesso. O banco atual não possui matrícula, turno ou data de nascimento.
- **Consultas:** paciente, médico, atendente responsável, data/hora, status e observações.

Os CPFs antigos de teste que já existem no banco são preservados na leitura. Novos CPFs digitados pela interface continuam passando pela validação.

## Abrir no NetBeans

1. Abra Apache NetBeans.
2. Use **File > Open Project**.
3. Selecione `Documentos/NetBeansProjects/SGCM`.
4. Aguarde o Maven baixar as dependências.
5. Execute com **Run Project (F6)**.

## Estrutura Java

- `model`: entidades e enumerações.
- `dao`: acesso JDBC aos dados.
- `service`: regras de negócio e autenticação.
- `view`: interface gráfica Swing.
- `util`: conexão, validação, sessão e relatórios.
- `exception`: exceções do sistema.

## Verificação

A conexão JDBC foi testada no computador. Os módulos DAO de médicos, pacientes, atendentes e consultas passaram por testes de inclusão, busca, atualização e exclusão; os registros temporários de teste foram removidos. O pacote Maven também foi compilado com sucesso após a atualização do relatório PDF.

## Segurança

Troque as senhas iniciais dos usuários antes de utilizar o sistema em produção. Novos cadastros de atendentes feitos pela aplicação armazenam senha com BCrypt.
