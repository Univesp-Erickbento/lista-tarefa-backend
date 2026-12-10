# Changelog

Todas as mudanças relevantes deste projeto serão registradas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/).

## [Não publicado]

## [0.1.5] - 2026-12-09

### Adicionado
- Endpoints REST `PUT /users/{id}` e `DELETE /users/{id}` (`UserController`, `UserUpdateRequest`) para editar e excluir membros da família.
- Casos de uso `editarMembro` e `excluirMembro` (`UserUseCase`, `UserService`) com redefinição opcional de senha, alteração de grau de parentesco e permissão administrativa.
- Método `deleteById` em `UserRepository` e `UserRepositoryAdapter`.
- Método `findAll` em `TaskTemplateRepository` e `TaskTemplateRepositoryAdapter` para consulta global do catálogo.

### Alterado
- Catálogo de tarefas (`TaskTemplateService`) passou a retornar todos os modelos ativos globalmente (`listarCatalogo`) e permitir edição/configuração de recorrência compartilhada.
- Cadastro e edição de membros (`UserService`) agora normalizam o e-mail (`trim().toLowerCase()`), validam duplicidade e exigem senha inicial sempre que um e-mail é informado.
- Adicionadas proteções contra autoexclusão, remoção da própria permissão de administrador e exclusão de membros que já possuem tarefas ou histórico registrados.

## [0.1.4] - 2026-12-08

### Adicionado
- Busca de família pelo código identificador para prévia antes da vinculação.
- Campo opcional `rotuloRamo` para identificar o relacionamento do ramo.
- Persistência do rótulo ao vincular ou editar uma família/ramo.
- Resposta de famílias e ramos agora inclui `rotuloRamo`.

## [0.1.3] - 2026-12-07

### Adicionado
- Endpoints REST para buscar, listar, editar e excluir famílias e ramos.
- Validação administrativa e de pertencimento à hierarquia nas operações de gerenciamento.
- Proteções contra exclusão de famílias ou ramos que possuem membros ou ramos descendentes.
- Testes unitários para listagem, busca, edição e exclusão segura.

## [0.1.2] - 2026-12-07

### Adicionado
- Novo endpoint para vincular uma família existente como ramo por código identificador.
- DTO dedicado para solicitação e resposta do vínculo de ramo.
- Validação de administrador, família existente, auto-vínculo, ciclos hierárquicos e vínculo duplicado.
- Busca de família por código sem considerar espaços extras ou diferenças entre maiúsculas e minúsculas.
- Testes unitários para os principais cenários de vinculação de ramos.

### Alterado
- Exceções de requisição inválida passam a retornar HTTP 400 pelo tratamento global da API.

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

[Não publicado]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/compare/0.1.5...HEAD
[0.1.5]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.5
[0.1.4]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.4
[0.1.3]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.3
[0.1.2]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.2
[0.1.1]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.1
[0.1.0]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/releases/tag/0.1.0