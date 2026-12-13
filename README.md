<div align="center">

<img src="app/src/main/ic_launcher-playstore.png" width="120" alt="TaskIO Logo">

# TaskIO

### Organize suas tarefas. Acompanhe seu progresso.

![Version](https://img.shields.io/badge/Versão-1.0.2-brightgreen)
![Platform](https://img.shields.io/badge/Android-API%2024%2B-green)
![Language](https://img.shields.io/badge/Kotlin-2.2.10-purple)
![UI](https://img.shields.io/badge/Jetpack-Compose-blue)
![Database](https://img.shields.io/badge/Database-Room-orange)

Aplicativo Android de gerenciamento de tarefas pessoais,
desenvolvido colaborativamente durante o HackSprint.

[Download do aplicativo](https://github.com/Josanpng/Taskio_App/releases/latest)
•
[Repositório](https://github.com/Josanpng/Taskio_App)

</div>

---

## Sobre o projeto

O TaskIO é um aplicativo de organização pessoal desenvolvido
para facilitar o gerenciamento de atividades, o acompanhamento
de prazos e a visualização do progresso do usuário.

A aplicação centraliza tarefas, prioridades, categorias,
datas de vencimento e indicadores de produtividade em uma
interface intuitiva, com armazenamento local e funcionamento
offline.

O projeto foi desenvolvido durante o HackSprint, utilizando
práticas de desenvolvimento colaborativo, integração de
componentes, versionamento, testes e distribuição de software.

## Funcionalidades

### Gestão de tarefas

- Criação de tarefas.
- Edição de tarefas existentes.
- Exclusão com confirmação.
- Conclusão e reabertura.
- Registro de observações.
- Organização por categorias.
- Classificação por prioridade baixa, média e alta.
- Definição de datas de vencimento.

### Organização e pesquisa

- Pesquisa por título.
- Filtros por situação.
- Identificação visual das prioridades nos cartões.
- Combinação de pesquisa por título com filtros por situação.
- Ordenação por prioridade alta primeiro.
- Ordenação por vencimento mais próximo.
- Classificação automática de tarefas pendentes,
  atrasadas e concluídas.

### Calendário

- Visualização mensal.
- Visualização semanal.
- Seleção de datas.
- Consulta das tarefas relacionadas ao período.
- Acesso à edição e atualização das tarefas.

### Estatísticas

- Quantidade total de tarefas.
- Quantidade de tarefas concluídas.
- Quantidade de tarefas pendentes.
- Quantidade de tarefas atrasadas.
- Taxa percentual de conclusão.
- Distribuição por prioridade.
- Detalhamento por situação.
- Atualização reativa dos indicadores.

### Experiência do usuário

- Interface desenvolvida com Jetpack Compose.
- Componentes Material Design 3.
- Navegação integrada entre as telas.
- Suporte aos modos claro e escuro.
- Identidade visual personalizada.
- Splash Screen e ícone próprios.
- Persistência local dos dados.

## Tecnologias utilizadas

| Tecnologia | Finalidade |
| --- | --- |
| Kotlin | Linguagem principal |
| Jetpack Compose | Interface declarativa |
| Material Design 3 | Componentes visuais |
| Navigation Compose | Navegação entre telas |
| Android ViewModel | Gerenciamento de estado |
| Kotlin Coroutines | Operações assíncronas |
| Kotlin Flow | Atualização reativa |
| Room Database | Persistência local |
| SQLite Bundled | Motor de banco de dados |
| KSP | Processamento de código |
| Gradle | Automação de compilação |
| JUnit | Testes unitários |
| AndroidX Test | Testes instrumentados |
| Android Lint | Análise estática |
| Git e GitHub | Versionamento e colaboração |

## Arquitetura

O TaskIO utiliza uma arquitetura em camadas, organizada
com ViewModel, Repository e persistência local por Room.

```mermaid
flowchart TD
    A["Interface - Jetpack Compose"]
    B["Navigation Compose"]
    C["TaskViewModel"]
    D["TaskRepository"]
    E["TaskDao"]
    F[("Room / SQLite")]

    A --> B
    A --> C
    C --> D
    D --> E
    E --> F
    F -. "Dados reativos" .-> E
    E -. "Flow" .-> D
    D -. "Flow" .-> C
    C -. "Estado da interface" .-> A
```

A interface apresenta o estado disponibilizado pelo ViewModel.
As operações de gerenciamento de tarefas são encaminhadas ao
Repository, que abstrai o acesso ao banco de dados.

A utilização de Flow permite que as alterações persistidas
sejam refletidas na interface e nos indicadores do aplicativo.

## Estrutura do projeto

```text
app/
└── src/
    ├── main/
    │   ├── java/com/example/taskio_app/
    │   │   ├── data/
    │   │   │   ├── local/
    │   │   │   ├── model/
    │   │   │   └── repository/
    │   │   ├── navigation/
    │   │   ├── ui/
    │   │   │   ├── calendar/
    │   │   │   ├── components/
    │   │   │   ├── statistics/
    │   │   │   ├── tasks/
    │   │   │   ├── theme/
    │   │   │   └── viewmodel/
    │   │   └── MainActivity.kt
    │   └── res/
    ├── test/
    └── androidTest/
```

## Qualidade e homologação

O projeto passou por verificações automatizadas, testes
funcionais, análise estática, integração de componentes
e homologação do APK assinado.

| Categoria | Resultado |
| --- | ---: |
| Testes funcionais Debug | 71/71 |
| Testes unitários | 29/29 |
| Testes instrumentados | 28/28 |
| Testes de identidade visual | 8/8 |
| Testes funcionais Release | 24/24 |
| **Total acumulado** | **160/160** |

Os resultados representam verificações aprovadas em diferentes
etapas da homologação, incluindo regressões, e não
necessariamente 160 cenários distintos.

A análise estática final apresentou zero erros de Android
Lint nas variantes Debug e Release.

### Executar testes unitários

```bash
./gradlew :app:testDebugUnitTest
```

### Executar testes instrumentados

Com um dispositivo ou emulador Android de testes conectado:

```bash
./gradlew :app:connectedDebugAndroidTest
```

### Executar análise estática

```bash
./gradlew :app:lintDebug :app:lintRelease
```

No Windows, os comandos podem ser executados utilizando
`gradlew.bat`.

## Instalação

A versão oficial está disponível na seção de Releases
do GitHub.

### Download

[**Baixar a versão mais recente do TaskIO para Android**](https://github.com/Josanpng/Taskio_App/releases/latest)

1. Baixe o APK Release.
2. Abra o arquivo no dispositivo Android.
3. Autorize a instalação pela fonte utilizada, caso solicitado.
4. Conclua a instalação.
5. Abra o TaskIO.

Caso exista uma instalação Debug assinada com outra chave,
o Android poderá impedir sua atualização pelo APK Release.
A desinstalação da versão anterior pode excluir dados locais.

## Compilação a partir do código-fonte

### Pré-requisitos

- Git.
- Android Studio.
- Android SDK.
- JDK compatível com o Android Gradle Plugin do projeto.
- Dispositivo Android ou emulador.

### Clonar o repositório

```bash
git clone https://github.com/Josanpng/Taskio_App.git
cd Taskio_App
```

### Compilar a variante Debug

```bash
./gradlew :app:assembleDebug
```

### Compilar a variante Release

```bash
./gradlew :app:assembleRelease
```

A compilação Release local pode gerar um APK sem assinatura.

O APK oficial de distribuição é assinado separadamente,
utilizando o certificado próprio do projeto. A chave
privada não é disponibilizada no repositório.

## Informações da versão oficial

| Propriedade | Valor |
| --- | --- |
| Release GitHub | v1.0.0 |
| Version Name | 1.0 |
| Version Code | 1 |
| Application ID | com.example.taskio_app |
| Minimum SDK | API 24 |
| Target SDK | API 37 |
| Compile SDK | API 37 |
| APK Release | Assinado |
| Tamanho | 18,82 MiB |
| Assinatura | APK Signature Scheme v2 e v3 |
| Ambiente homologado | Android API 36 |

### Integridade do APK

SHA-256:

```text
FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6
```

O APK publicado foi baixado novamente após a distribuição,
com confirmação de integridade, assinatura e alinhamento.

### Rastreabilidade

- Tag oficial: `v1.0.0`
- Commit oficial: `7cde2a0`
- Commit de referência do build: `bf5ab6a`
- Git Tree: `71dc1ce6f9445b77d6dece5bf9cd544105337f41`

A equivalência entre a árvore do código homologado e a
árvore do commit oficial foi confirmada antes da publicação.

## Documentação

A documentação complementar apresenta os detalhes técnicos,
os procedimentos de homologação e as orientações de utilização.

| Documento | Descrição |
| --- | --- |
| [Arquitetura](docs/ARCHITECTURE.md) | Componentes, camadas, modelos e fluxos da aplicação |
| [Garantia da qualidade](docs/QUALITY_ASSURANCE.md) | Estratégia de testes, resultados e critérios de aceitação |
| [Registro de defeitos](docs/BUG_REPORT.md) | Diagnósticos, correções e lições aprendidas |
| [Processo de distribuição](docs/RELEASE_PROCESS.md) | Compilação, assinatura, homologação e publicação |
| [Manual do usuário](docs/USER_GUIDE.md) | Instalação e utilização das funcionalidades |

## Equipe

O TaskIO foi desenvolvido colaborativamente durante o HackSprint.

| Integrante | Frente principal |
| --- | --- |
| Edgard | Interface, componentes e identidade visual |
| Henrique | Gestão de tarefas, formulários e calendário |
| Jonas Santos | Persistência, banco de dados e estatísticas |
| Raudinei Santos | Navegação, integração, testes e distribuição |

As responsabilidades foram compartilhadas durante as etapas
de integração, revisão e resolução de problemas.

## Limitações conhecidas e melhorias futuras

- Reintroduzir a otimização do build Release após investigação
  das transformações do R8 responsáveis pelo crash identificado
  durante a homologação.
- Ampliar a validação em versões anteriores do Android,
  incluindo API 24.
- Validar o funcionamento em dispositivos com páginas
  de memória de 16 KiB.
- Tratar os warnings não bloqueadores do Android Lint.
- Estruturar uma pipeline automatizada de integração contínua.
- Ampliar a cobertura de testes instrumentados e de interface.

## Projeto

Desenvolvido durante o HackSprint, em dezembro de 2026.

**TaskIO — Organização, produtividade e acompanhamento de tarefas.**

---

## Atualização corretiva v1.0.1

A versão v1.0.1 incorpora as correções homologadas no Pull Request #17.

### Principais alterações

- Correção dos contadores no modo escuro.
- Correção da rolagem do calendário em orientação paisagem.
- Agenda mensal com tarefas de todo o mês exibido.
- Agenda semanal com tarefas da semana selecionada.
- Padronização da identidade textual TaskIO.

### Homologação da versão corretiva

| Categoria | Resultado |
| --- | ---: |
| Testes unitários | 29/29 |
| Testes instrumentados | 28/28 |
| Verificações de atualização Release | 18/18 |
| Total consolidado | 75/75 |

Os resultados correspondem a diferentes etapas da homologação corretiva, sem contabilizar novamente as execuções repetidas.

A atualização sobre a v1.0.0 foi validada sem desinstalação e com preservação dos dados.

Consulte o [histórico de versões](CHANGELOG.md) para mais informações.

[Consultar releases oficiais](https://github.com/Josanpng/Taskio_App/releases)

---

## Atualização v1.0.2

A versão v1.0.2 incorpora as melhorias do PR #19:

- Descrição e categoria nos cartões de tarefas.
- Cores associadas às prioridades.
- Padronização dos cartões e ícones do calendário.
- Simplificação da tela principal.
- Preservação dos filtros por situação e da pesquisa por título.

O painel Refinar lista e seus filtros adicionais foram removidos intencionalmente.

### Resultados da homologação v1.0.2

| Categoria | Resultado |
| --- | ---: |
| Testes unitários | 29/29 |
| Testes instrumentados | 28/28 |
| Testes funcionais Debug | 44/44 |
| Verificações Release | 20/20 |
| Total consolidado | 121/121 |

A atualização sobre a v1.0.1 foi homologada sem desinstalação e com preservação dos dados.

Consulte o [CHANGELOG](CHANGELOG.md) e os [releases oficiais](https://github.com/Josanpng/Taskio_App/releases/latest).
