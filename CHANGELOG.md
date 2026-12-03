# Changelog

Todas as mudanças relevantes deste projeto serão registradas neste arquivo.

O formato é baseado em [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/).

## [Não publicado]

### Adicionado
- Histórico parametrizado de alterações em modelos de tarefas.
- Atualização de parâmetros em modelos de tarefas.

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

[Não publicado]: https://github.com/Univesp-Erickbento/lista-tarefa-backend/compare/6094bed...HEAD
[0.1.0]: https://github.com/Univesp-Erickbento/lista-tarefa-backend
