# TaskIO — Histórico de versões

Este documento registra as principais alterações realizadas nas versões distribuídas do aplicativo.

## v1.0.2 — 13/12/2026 (homologada)

### Melhorias

- Exibição de descrição e categoria nos cartões de tarefas.
- Campos opcionais exibidos somente quando preenchidos.
- Cores de fundo associadas às prioridades.
- Padronização dos cartões da lista e do calendário.
- Padronização dos ícones de conclusão.
- Descrições de acessibilidade dos ícones em português.

### Simplificação da interface

- Remoção intencional do painel Refinar lista.
- Remoção do filtro específico por prioridade.
- Remoção das opções adicionais de ordenação.
- Preservação dos filtros por situação, pesquisa por título e ordenação simplificada por prioridade ou vencimento.

### Homologação

| Categoria | Resultado |
| --- | ---: |
| Testes unitários do PR #19 | 29/29 |
| Testes instrumentados do PR #19 | 28/28 |
| Testes funcionais Debug | 44/44 |
| Verificações Release | 20/20 |
| Total consolidado | 121/121 |

Os resultados correspondem a diferentes etapas de homologação.

### Distribuição

- Version Code: 3.
- Version Name: 1.0.2.
- Application ID preservado.
- Certificado digital original preservado.
- Estrutura do banco de dados preservada.
- Atualização sobre a v1.0.1 sem desinstalação.
- Preservação dos dados existentes.
- Nenhum registro encontrado no crash buffer ao final da homologação.

### Artefato homologado

- APK: TaskIO-v1.0.2-release.apk.
- Tamanho: 19.736.125 bytes.
- SHA-256: `4E540F329DA9DBD5AEA24B0C1E23DD24D936D0994EF8DEF9DBF6BE7B5DF975F4`.

### Rastreabilidade

- Pull Request de melhorias: #19.
- Commit homologado: 68228f1.
- Merge das melhorias: 5c26f0c.
- Git Tree homologada: 58b5ca830c40d6a9b935f07c94db000af122e809.

### Limitações conhecidas

- Melhorias adicionais de contraste visual permanecem documentadas.
- API 24 ainda não homologada em runtime.
- Páginas de memória de 16 KiB ainda não homologadas em runtime.
- Otimização Release permanece desabilitada.

---

## v1.0.1 — 13/12/2026 (homologada)

### Correções

- BUG-008: correção da legibilidade dos contadores da tela principal no modo escuro.
- BUG-009: correção da rolagem vertical do calendário em orientação paisagem.
- Padronização do nome TaskIO em componentes da interface.

### Melhorias

- Agenda mensal apresenta as tarefas de todo o mês exibido.
- Agenda semanal apresenta somente as tarefas da semana selecionada.
- Indicadores do calendário acompanham o período exibido.
- Navegação entre meses e semanas, incluindo a transição entre anos.

### Homologação das alterações do PR #17

- 29 testes unitários aprovados.
- 28 testes instrumentados aprovados.
- 57 testes automatizados aprovados.
- Android Lint sem novos erros identificados.
- Validação dos modos claro e escuro.
- Validação da orientação paisagem.
- Validação da persistência de tarefas.
- Validação dos indicadores estatísticos reativos.

### Compatibilidade

- Application ID preservado.
- Version Code atualizado para 2.
- Version Name atualizado para 1.0.1.
- Estrutura do banco de dados preservada.
- Otimização Release mantida desabilitada.

### Limitações conhecidas

- Oportunidades de melhoria no contraste de alguns componentes no modo escuro.
- Fundo do logotipo da tela principal no modo escuro.
- Compatibilidade em runtime com Android API 24 ainda não homologada.
- Compatibilidade com páginas de memória de 16 KiB ainda não homologada.

### Rastreabilidade

- Pull Request: #17.
- Commit homologado: 9dcc01a.
- Merge das correções: 1b86e5e.

### Homologação Release

- 18/18 verificações de atualização aprovadas.
- Atualização sobre a v1.0.0 sem desinstalação.
- Certificado digital original preservado.
- Tarefas, prioridades, vencimentos e estatísticas preservados.
- Inicialização Release sem reincidência observada do BUG-007.
- Nenhum registro encontrado no crash buffer ao final da homologação.
- Integridade SHA-256 confirmada após os testes.

### Artefato homologado

- APK: TaskIO-v1.0.1-release.apk.
- Tamanho: 19.736.125 bytes.
- SHA-256: `5FEE1F0A8045018A762362D0865ED8D9B5A9AB7F846FB9CB12C012548AD5F157`.

Versão homologada e preparada para publicação no GitHub Releases.

## v1.0.0 — 12/12/2026

Primeira distribuição oficial do TaskIO.

### Funcionalidades

- Criação, edição e exclusão de tarefas.
- Conclusão e reabertura de tarefas.
- Prioridades, categorias e vencimentos.
- Pesquisa, filtros e ordenação.
- Calendário mensal e semanal.
- Estatísticas de produtividade.
- Persistência local utilizando Room.
- Suporte aos modos claro e escuro.
- Distribuição de APK assinado digitalmente.

### Distribuição

- APK: TaskIO-v1.0-release.apk.
- Commit oficial: 7cde2a0.
- Version Code: 1.
- Version Name: 1.0.

[Versão oficial v1.0.0](https://github.com/Josanpng/Taskio_App/releases/tag/v1.0.0)

---

[Retornar ao README](README.md)
