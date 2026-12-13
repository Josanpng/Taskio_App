# Arquitetura do TaskIO

## 1. Visão geral

O TaskIO é uma aplicação Android nativa desenvolvida em Kotlin, utilizando Jetpack Compose para a construção da interface e Room para persistência local dos dados.

A arquitetura está organizada em camadas, com separação entre apresentação, gerenciamento de estado, navegação, modelos de domínio e acesso aos dados.

A solução utiliza os padrões ViewModel e Repository, associados à programação reativa com Kotlin Flow.

## 2. Objetivos arquiteturais

- Separar responsabilidades entre componentes.
- Reduzir o acoplamento entre interface e persistência.
- Centralizar o gerenciamento do estado das tarefas.
- Garantir consistência entre as telas.
- Permitir persistência local e funcionamento offline.
- Facilitar testes e manutenção.
- Possibilitar evolução incremental das funcionalidades.

## 3. Visão arquitetural

```mermaid
flowchart TD
    A["MainActivity"]
    B["TaskioNavHost"]
    C["Telas Compose"]
    D["TaskViewModel"]
    E["TaskUiState"]
    F["TaskRepository"]
    G["TaskMapper"]
    H["TaskDao"]
    I[("Room / SQLite")]

    A --> B
    B --> C
    B --> D
    C -->|"Eventos do usuário"| D
    D -->|"Operações"| F
    D --> E
    E -->|"Estado"| C
    F --> G
    F --> H
    H --> I
    H -.->|"Flow"| F
    F -.->|"Dados reativos"| D
```

O diagrama apresenta uma visão lógica dos principais componentes e do fluxo de comunicação da aplicação.

## 4. Camadas da aplicação

### 4.1. Apresentação

Responsável pela interface visual e interação com o usuário.

Principais componentes:

| Componente | Responsabilidade |
| --- | --- |
| TaskListScreen | Listagem, pesquisa, filtros e ordenação |
| TaskForm | Criação de tarefas |
| TaskEditForm | Edição de tarefas |
| TaskCard | Representação visual de uma tarefa |
| CalendarScreen | Visualizações mensal e semanal |
| StatisticsPlaceholder | Painel de estatísticas |
| StatisticsDetailScreen | Detalhamento dos indicadores |
| FilterSection | Controles de filtragem |
| SummaryCard | Resumo visual das tarefas |
| TaskioBottomBar | Navegação inferior |
| SplashScreen | Apresentação visual de inicialização |

Os componentes são construídos com Jetpack Compose e Material Design 3.

### 4.2. Navegação

A navegação é implementada utilizando Navigation Compose.

Arquivos principais:

- Screen.kt
- TaskioNavHost.kt

O NavHost organiza os destinos da aplicação e conecta as telas às operações necessárias.

A navegação principal contempla:

- Tarefas.
- Calendário.
- Estatísticas.

Os formulários de criação e edição e as telas de detalhamento são acessados a partir dos fluxos de navegação correspondentes.

```mermaid
flowchart LR
    A["Lista de tarefas"]
    B["Calendário"]
    C["Estatísticas"]
    D["Criação"]
    E["Edição"]
    F["Detalhamento"]

    A <--> B
    A <--> C
    B <--> C
    A --> D
    A --> E
    B --> E
    C --> F
    F --> E
```

O diagrama representa os fluxos funcionais de navegação, e não necessariamente os nomes literais das rotas internas.

### 4.3. Gerenciamento de estado

O gerenciamento de estado está organizado nos componentes:

| Arquivo | Responsabilidade |
| --- | --- |
| TaskViewModel.kt | Coordenação das operações e gerenciamento do estado |
| TaskUiState.kt | Representação do estado apresentado à interface |
| TaskViewModelFactory.kt | Construção do ViewModel com suas dependências |

O ViewModel recebe os eventos da interface e encaminha as operações ao Repository.

Os dados observados são utilizados para atualizar as telas de forma reativa, reduzindo a necessidade de sincronização manual entre componentes.

### 4.4. Modelos de domínio

Os modelos representam os dados e conceitos utilizados pelas funcionalidades do aplicativo.

| Modelo | Finalidade |
| --- | --- |
| Task | Representação de uma tarefa |
| Priority | Classificação de prioridade |
| PriorityCount | Quantidade de tarefas por prioridade |
| TaskFilter | Critérios de filtragem |
| TaskStatus | Classificação de situação |
| Ordenacao | Critérios de ordenação |

### 4.5. Repository

O TaskRepository abstrai o acesso aos dados persistidos.

Entre suas responsabilidades estão:

- Inclusão de tarefas.
- Atualização de tarefas.
- Exclusão de tarefas.
- Consulta das tarefas.
- Consulta de tarefas por situação.
- Disponibilização de indicadores.
- Contagem por prioridade.
- Conversão entre entidades persistidas e modelos de domínio.

A utilização do Repository evita que as telas tenham acesso direto ao banco de dados.

### 4.6. Persistência local

A persistência é implementada utilizando Room e SQLite.

| Arquivo | Responsabilidade |
| --- | --- |
| AppDatabase.kt | Configuração e disponibilização do banco de dados |
| TaskDao.kt | Operações e consultas persistentes |
| TaskEntity.kt | Representação persistente de uma tarefa |
| TaskMapper.kt | Conversão entre entidade e modelo de domínio |

O banco de dados é armazenado localmente no dispositivo.

A aplicação não depende de um serviço remoto para as operações principais de gerenciamento de tarefas.

## 5. Modelo de dados

A entidade principal representa as tarefas cadastradas pelo usuário.

| Campo | Tipo | Finalidade |
| --- | --- | --- |
| id | Int | Identificador da tarefa |
| title | String | Título |
| notes | String | Observações |
| priority | Priority | Prioridade |
| dueDate | Long? | Data de vencimento opcional |
| category | String | Categoria |
| isCompleted | Boolean | Indicador de conclusão |
| createdAt | Long | Data de criação |

O identificador é gerenciado pela camada de persistência.

As datas são representadas por valores temporais que permitem comparação e formatação conforme a necessidade da interface.

## 6. Fluxo de criação de tarefas

```mermaid
sequenceDiagram
    participant U as Usuário
    participant UI as TaskForm
    participant VM as TaskViewModel
    participant R as TaskRepository
    participant D as TaskDao
    participant DB as Room

    U->>UI: Preencher e salvar tarefa
    UI->>VM: Solicitar criação
    VM->>R: Adicionar tarefa
    R->>D: Inserir entidade
    D->>DB: Persistir registro
    DB-->>D: Alteração dos dados
    D-->>R: Flow atualizado
    R-->>VM: Lista atualizada
    VM-->>UI: Atualizar estado
```

Esse fluxo representa conceitualmente a interação entre as camadas.

As operações de edição, conclusão, reabertura e exclusão seguem o mesmo princípio de atualização persistente e propagação reativa.

## 7. Classificação das tarefas

A classificação considera a conclusão da tarefa e sua data de vencimento.

A regra de classificação utilizada pela interface é centralizada em TaskStatus.kt.

| Condição | Situação |
| --- | --- |
| Tarefa concluída | COMPLETED |
| Tarefa não concluída com vencimento anterior ao dia atual | OVERDUE |
| Tarefa não concluída sem vencimento | PENDING |
| Tarefa não concluída com vencimento no dia atual ou futuro | PENDING |

Uma tarefa com vencimento no dia atual não deve ser considerada atrasada apenas porque o horário atual ultrapassou o horário armazenado.

A classificação considera o dia civil no fuso horário utilizado.

A conclusão possui precedência sobre o vencimento.

## 8. Estatísticas reativas

Os indicadores apresentados ao usuário incluem:

- Total de tarefas.
- Tarefas concluídas.
- Tarefas pendentes.
- Tarefas atrasadas.
- Taxa de conclusão.
- Distribuição por prioridade.

A taxa de conclusão é calculada pela proporção entre tarefas concluídas e o total de tarefas.

Quando não existem registros, a taxa de conclusão é igual a zero.

A interface utiliza uma visão consistente das tarefas para produzir os indicadores, evitando divergências entre os totais apresentados.

A pesquisa e os filtros da listagem não devem modificar indevidamente os indicadores globais.

## 9. Tratamento de operações

A aplicação utiliza operações assíncronas para o acesso aos dados.

O gerenciamento de estado permite representar condições relacionadas ao carregamento, operações de gravação e tratamento de falhas.

As operações destrutivas realizadas pela interface, como exclusão de tarefas, possuem confirmação do usuário.

O título da tarefa é validado antes da gravação.

## 10. Estratégia de testes

O projeto inclui testes unitários e instrumentados.

### Testes unitários

- Validação do modelo de tarefas.
- Verificação de valores padrão.
- Classificação de prioridades.
- Validação de títulos.
- Alternância de conclusão.
- Classificação de situação e vencimentos.

### Testes instrumentados

- Operações de persistência.
- Criação, atualização e exclusão.
- Recuperação de tarefas.
- Consultas por situação.
- Indicadores de conclusão.
- Distribuição por prioridade.
- Atualização reativa dos dados.
- Persistência após reabertura do banco.

Os testes funcionais complementam as verificações automatizadas, contemplando a integração das telas e o comportamento do APK Release.

## 11. Distribuição

A versão oficial do TaskIO é disponibilizada pelo GitHub Releases.

A distribuição utiliza um APK Release assinado com certificado próprio do projeto.

A otimização Release está desabilitada na versão 1.0.0 devido a uma falha de inicialização identificada durante a homologação do APK otimizado.

A alteração foi validada por nova compilação, assinatura, instalação e execução dos testes funcionais.

## 12. Limitações arquiteturais e técnicas

- A persistência é local, sem sincronização remota.
- A compatibilidade em runtime com API 24 ainda requer validação específica.
- A execução em dispositivos com páginas de memória de 16 KiB ainda requer homologação.
- As consultas dependentes da data podem exigir tratamento adicional para atualização contínua durante mudanças de dia.
- A otimização Release precisa ser investigada antes de sua reintrodução.
- A cobertura de testes automatizados de interface pode ser ampliada.
- A análise estática final apresentou 29 warnings em cada variante.

## 13. Rastreabilidade

| Identificador | Valor |
| --- | --- |
| Versão oficial | v1.0.0 |
| Commit oficial | 7cde2a0e1188ffe9a46b7894e1770b794042ea55 |
| Commit de referência do build | bf5ab6aa6dc5153334e01204b6b9afef3534c980 |
| Git Tree | 71dc1ce6f9445b77d6dece5bf9cd544105337f41 |

A documentação descreve a arquitetura da versão oficial publicada em dezembro de 2026.

---

[Retornar ao README](../README.md)

---

## Evolução arquitetural na v1.0.1

As alterações do Pull Request #17 foram concentradas na camada de apresentação.

### Componentes envolvidos

- CalendarScreen.
- SummaryCard.
- TaskListScreen.
- OrdemTopBar.
- SplashScreen.

A atualização modificou a apresentação da agenda por períodos e o comportamento visual relacionado ao tema e à orientação do dispositivo.

Não foram introduzidas alterações na estrutura do banco de dados, nas entidades, nos DAOs ou no Repository.

A arquitetura de persistência e integração reativa permaneceu preservada.

A atualização Release sobre a versão anterior foi homologada sem perda de dados.

---

## Evolução arquitetural na v1.0.2

O PR #19 introduziu alterações na camada de apresentação:

- TaskCard: descrição, categoria, cores e ícones.
- TaskListScreen: simplificação dos controles de filtragem e ordenação.
- CalendarScreen: padronização dos cartões da agenda.

Não foram introduzidas mudanças na estrutura do banco de dados, entidades, DAOs, Repository, ViewModel ou navegação.

A persistência e a integração reativa foram preservadas.
