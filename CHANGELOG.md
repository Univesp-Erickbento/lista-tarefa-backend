# Changelog

Todas as mudanças relevantes deste projeto serão registradas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/).

## [Não publicado]

## [0.1.2] - 2026-12-04

### Adicionado
- Filtros de tarefas por `inicio` e `fim` com suporte a ISO-8601 e fuso horário.
- Validação de autorização de administrador para operações administrativas.
- Exceção dedicada e resposta HTTP 403 para acessos negados.
- Testes para permissões e isolamento entre famílias.

### Corrigido
- Isolamento de tarefas, histórico, catálogo, estatísticas e atribuições entre famílias.
- Listagem de tarefas com filtros SQL compatíveis com valores nulos e ENUM do PostgreSQL.
- Compatibilidade do filtro legado `data` mantida em UTC.

### Segurança
- Criar, editar, excluir e avaliar tarefas agora exige administrador.
- Criar itens do catálogo e adicionar membros agora exige administrador.
- Concluir tarefa exige ser responsável ou administrador.

## [0.1.1] - 2026-12-03

### Adicionado
- Histórico parametrizado de alterações em modelos de tarefas.
- Atualização de parâmetros em modelos de tarefas.
- Ocorrências individuais reutilizando modelos do catálogo.
- Endpoint para criar ocorrências vinculadas a pessoas específicas.
- Recorrência diária, semanal, mensal e anual configurável.
- Scheduler com chave única para impedir duplicação de ocorrências.
- Eventos locais para criação manual e geração recorrente de tarefas.

### Corrigido
- Ajustes no fluxo de atualização e persistência de modelos de tarefas.

### Alterado
- Ajustada a nomenclatura da experiência de atribuição de tarefas no frontend integrado.

## [0.1.0] - 2026-09-21

### Adicionado
- Estrutura inicial da API em Java 21 e Spring Boot 3.3.
- Arquitetura hexagonal com domínio, aplicação e adaptadores.
- Autenticação JWT e segurança com Spring Security.
- Cadastro e autenticação de famílias e usuários.
- Gestão de tarefas, modelos de tarefas, histórico e ranking.
- Recuperação de senha por e-mail e registro de novos usuários.
- Configurações de ambiente para desenvolvimento, homologação e produção.
- Métricas Prometheus, Docker e pipeline de CI/CD.
- Suporte à configuração de desabilitação do health check de e-mail.

### Alterado
- Ajustes gerais de implementação, persistência e regras de negócio.

[Não publicado]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/compare/0.1.2...HEAD
[0.1.2]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.2
[0.1.1]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.1
[0.1.0]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.0
