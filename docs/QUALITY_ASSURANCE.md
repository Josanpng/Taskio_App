# TaskIO — Relatório de Testes e Garantia da Qualidade

## 1. Objetivo

Este documento apresenta a estratégia de testes, os resultados de homologação e os critérios de qualidade utilizados durante o desenvolvimento, integração e distribuição do TaskIO.

A validação contemplou os componentes individuais, a persistência local, a integração entre telas, as regras de negócio e o comportamento do APK Release assinado.

## 2. Escopo

A homologação contemplou:

- Gerenciamento de tarefas.
- Validação dos modelos de domínio.
- Navegação entre telas.
- Persistência local com Room.
- Pesquisa, filtros e ordenação.
- Classificação de vencimentos.
- Calendário mensal e semanal.
- Estatísticas e indicadores.
- Atualização reativa dos dados.
- Identidade visual.
- Compatibilidade estática com APIs anteriores.
- Compilação Debug e Release.
- Assinatura digital.
- Instalação e execução do APK Release.
- Integridade do artefato distribuído.

## 3. Estratégia de testes

A estratégia foi organizada em níveis complementares de validação.

```mermaid
flowchart TD
    A["Implementação"]
    B["Testes unitários"]
    C["Testes instrumentados"]
    D["Integração das funcionalidades"]
    E["Testes funcionais Debug"]
    F["Análise estática"]
    G["Identidade visual"]
    H["Build Release assinado"]
    I["Homologação Release"]
    J["Publicação"]
    K["Validação pós-publicação"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    G --> H
    H --> I
    I --> J
    J --> K
```

As verificações foram executadas de forma incremental, incluindo regressões após a integração das contribuições dos integrantes.

## 4. Ambiente de homologação

| Componente | Configuração |
| --- | --- |
| Sistema operacional de desenvolvimento | Windows |
| IDE | Android Studio |
| Linguagem | Kotlin 2.2.10 |
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.5.3 |
| Navigation Compose | 2.9.8 |
| Room | 3.0.3 |
| Compile SDK | API 37 |
| Target SDK | API 37 |
| Minimum SDK declarado | API 24 |
| Android utilizado na homologação | API 36 |
| Arquitetura do emulador | x86_64 |
| Página de memória do ambiente Release | 4096 bytes |
| Frameworks de testes | JUnit e AndroidX Test |

### 4.1. Ambientes independentes

Foram utilizados ambientes virtuais independentes para validação das variantes Debug e Release.

| Ambiente | Finalidade |
| --- | --- |
| Medium_Phone_API_36.1 | Desenvolvimento e homologação Debug |
| TaskIO_QA_Release | Homologação do APK Release assinado |

A separação permitiu preservar os dados existentes na instalação Debug e validar a distribuição com sua assinatura própria.

## 5. Resultados consolidados

| Categoria | Executados | Aprovados | Reprovados na etapa consolidada |
| --- | ---: | ---: | ---: |
| Testes funcionais Debug | 71 | 71 | 0 |
| Testes unitários | 29 | 29 | 0 |
| Testes instrumentados | 28 | 28 | 0 |
| Testes de identidade visual | 8 | 8 | 0 |
| Testes funcionais Release | 24 | 24 | 0 |
| **Total acumulado** | **160** | **160** | **0** |

A taxa de aprovação das verificações consolidadas foi de 100%.

Os resultados representam verificações aprovadas em diferentes etapas e configurações de build. Não representam necessariamente 160 cenários distintos nem a totalidade das tentativas realizadas durante o desenvolvimento.

Falhas identificadas em etapas anteriores foram investigadas, corrigidas e submetidas a novas verificações.

## 6. Testes unitários

### 6.1. Organização

Os testes unitários estão localizados em app/src/test.

| Arquivo | Testes aprovados |
| --- | ---: |
| TaskTest.kt | 16 |
| TaskStatusTest.kt | 12 |
| ExampleUnitTest.kt | 1 |
| **Total** | **29** |

### 6.2. Cobertura funcional

Os testes contemplam:

- Criação e inicialização do modelo Task.
- Valores padrão.
- Classificação por prioridade.
- Validação de títulos.
- Alternância do estado de conclusão.
- Atualização dos dados.
- Classificação de tarefas concluídas.
- Classificação de tarefas pendentes.
- Classificação de tarefas atrasadas.
- Datas de vencimento anteriores, atuais e futuras.
- Tarefas sem vencimento.
- Diferenças de fuso horário.

### 6.3. Execução

Linux e macOS:

```bash
./gradlew :app:testDebugUnitTest
```

Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

### 6.4. Evidências

Os resultados XML são disponibilizados pelo Gradle em:

```text
app/build/test-results/testDebugUnitTest/
```

Os relatórios HTML são disponibilizados em:

```text
app/build/reports/tests/testDebugUnitTest/
```

## 7. Testes instrumentados

Os testes instrumentados foram utilizados para validar o comportamento da persistência Room e do Repository em ambiente Android.

O conjunto consolidado de 28 testes de persistência foi aprovado durante a homologação da versão integrada.

### 7.1. Cobertura dos testes de persistência

| ID | Cenário validado | Resultado |
| --- | --- | --- |
| DB01 | Inicialização do banco de dados | PASS |
| DB02 | Inserção de tarefa | PASS |
| DB03 | Geração de identificadores | PASS |
| DB04 | Tarefas com títulos iguais | PASS |
| DB05 | Atualização de tarefa | PASS |
| DB06 | Exclusão de tarefa | PASS |
| DB07 | Conclusão de tarefa | PASS |
| DB08 | Reabertura de tarefa | PASS |
| DB09 | Consulta de tarefas concluídas | PASS |
| DB10 | Consulta de tarefas pendentes | PASS |
| DB11 | Consulta de tarefas atrasadas | PASS |
| DB12 | Taxa de conclusão com banco vazio | PASS |
| DB13 | Cálculo e arredondamento da taxa de conclusão | PASS |
| DB14 | Contagem de prioridades pelo DAO | PASS |
| DB15 | Conversão entre entidade e modelo | PASS |
| DB16 | Persistência após fechamento e reabertura do banco | PASS |
| DB17 | Distribuição por prioridade com banco vazio | PASS |
| DB18 | Distribuição com prioridade baixa | PASS |
| DB19 | Distribuição com prioridade média | PASS |
| DB20 | Distribuição com prioridade alta | PASS |
| DB21 | Distribuição com prioridades variadas | PASS |
| DB22 | Atualização dos indicadores após inserção | PASS |
| DB23 | Atualização dos indicadores após edição | PASS |
| DB24 | Atualização dos indicadores após exclusão | PASS |
| DB25 | Consistência das prioridades após conclusão | PASS |
| DB26 | Indicadores após exclusão do último registro | PASS |
| DB27 | Ordenação das prioridades | PASS |
| DB28 | Atualização reativa em uma coleta contínua de Flow | PASS |

Os identificadores DB01 a DB28 representam os cenários documentados de homologação, não necessariamente os nomes literais dos métodos de teste.

### 7.2. Execução

Utilizar preferencialmente um emulador dedicado aos testes.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

Antes da execução, verificar os dispositivos conectados:

```powershell
adb devices -l
```

Evitar a execução simultânea sobre dispositivos que contenham dados importantes ou instalações Release assinadas com certificados diferentes.

### 7.3. Evidências

Os relatórios dos testes conectados são disponibilizados nos diretórios de saída do Android Gradle Plugin.

## 8. Homologação funcional Debug

A homologação final da versão integrada contemplou 71 verificações funcionais.

| Grupo | Quantidade | Resultado |
| --- | ---: | --- |
| Inicialização e apresentação visual | 6 | PASS |
| Vencimentos e classificação | 8 | PASS |
| Pesquisa, filtros e ordenação | 15 | PASS |
| Gerenciamento de tarefas | 11 | PASS |
| Calendário | 8 | PASS |
| Estatísticas | 9 | PASS |
| Navegação | 5 | PASS |
| Persistência | 4 | PASS |
| Modo escuro | 5 | PASS |
| **Total** | **71** | **71 aprovados** |

As verificações foram realizadas manualmente no emulador Android de desenvolvimento.

## 9. Validação da identidade visual

A etapa de acabamento contemplou oito verificações relacionadas aos recursos de apresentação e à regressão visual do aplicativo.

Foram validados:

- Nome TaskIO.
- Ícone personalizado.
- Inicialização visual.
- Identificação nos aplicativos recentes.
- Preservação das tarefas existentes.
- Tela principal.
- Calendário.
- Estatísticas.

Resultado consolidado: 8/8 verificações aprovadas.

## 10. Homologação funcional Release

A homologação do APK Release assinado foi realizada em ambiente virtual independente.

Após a correção do BUG-007, foram executados os seguintes cenários:

| ID | Cenário | Resultado |
| --- | --- | --- |
| REL01 | Instalação do APK assinado | PASS |
| REL02 | Nome e ícone oficial | PASS |
| REL03 | Inicialização sem crash | PASS |
| REL04 | Banco vazio e indicadores zerados | PASS |
| REL05 | Criação de tarefas | PASS |
| REL06 | Edição de tarefas | PASS |
| REL07 | Conclusão de tarefa | PASS |
| REL08 | Reabertura de tarefa | PASS |
| REL09 | Classificação de vencimento anterior | PASS |
| REL10 | Classificação de vencimento para hoje | PASS |
| REL11 | Pesquisa por título | PASS |
| REL12 | Filtro por situação | PASS |
| REL13 | Filtro por prioridade | PASS |
| REL14 | Ordenação | PASS |
| REL15 | Calendário mensal | PASS |
| REL16 | Calendário semanal | PASS |
| REL17 | Estatísticas reativas | PASS |
| REL18 | Detalhamento das estatísticas | PASS |
| REL19 | Cancelamento da exclusão | PASS |
| REL20 | Confirmação da exclusão | PASS |
| REL21 | Persistência após encerramento | PASS |
| REL22 | Navegação entre telas | PASS |
| REL23 | Modo escuro | PASS |
| REL24 | Consistência após reinicialização | PASS |

Resultado: 24/24 cenários aprovados.

Os resultados funcionais foram registrados mediante execução manual e confirmação do responsável pela homologação.

## 11. Regras de consistência

### 11.1. Classificação das tarefas

As situações são mutuamente exclusivas.

```text
Total = Pendentes + Atrasadas + Concluídas
```

Uma tarefa concluída não deve ser contabilizada simultaneamente como atrasada.

Tarefas com vencimento no dia atual permanecem pendentes enquanto não forem concluídas.

### 11.2. Indicadores globais

A aplicação deve preservar os indicadores globais independentemente dos filtros aplicados na listagem.

### 11.3. Taxa de conclusão

```text
Taxa de conclusão = (Tarefas concluídas / Total de tarefas) x 100
```

O resultado é arredondado para apresentação como percentual inteiro.

Quando o total de tarefas é zero, a taxa de conclusão deve ser zero.

### 11.4. Prioridades

A soma das quantidades por prioridade deve corresponder ao total de tarefas consideradas pelo indicador.

### 11.5. Persistência

As operações confirmadas devem permanecer armazenadas após o encerramento e a reabertura do aplicativo.

## 12. Análise estática

A análise estática foi realizada utilizando Android Lint.

| Variante | Erros | Warnings |
| --- | ---: | ---: |
| Debug | 0 | 29 |
| Release | 0 | 29 |

Execução:

```powershell
.\gradlew.bat :app:lintDebug :app:lintRelease
```

Os warnings foram registrados como melhorias técnicas futuras.

Os relatórios HTML podem ser encontrados em:

```text
app/build/reports/lint-results-debug.html
app/build/reports/lint-results-release.html
```

## 13. Validação do artefato Release

| Verificação | Resultado |
| --- | --- |
| Compilação Release | PASS |
| Assinatura digital | PASS |
| APK Signature Scheme v2 | PASS |
| APK Signature Scheme v3 | PASS |
| Alinhamento do APK | PASS |
| Instalação | PASS |
| Inicialização | PASS |
| Ausência da flag DEBUGGABLE | PASS |
| Homologação funcional | 24/24 |
| Publicação no GitHub | PASS |
| Download pós-publicação | PASS |
| Integridade SHA-256 | PASS |

### 13.1. Identificação do artefato

| Propriedade | Valor |
| --- | --- |
| Nome | TaskIO-v1.0-release.apk |
| Release | v1.0.0 |
| Version Name | 1.0 |
| Version Code | 1 |
| Tamanho | 19.736.125 bytes |
| Tamanho aproximado | 18,82 MiB |
| Algoritmo da chave | RSA |
| Tamanho da chave | 2048 bits |

SHA-256:

```text
FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6
```

O arquivo publicado foi baixado novamente e apresentou o mesmo hash, tamanho e certificado do APK homologado.

## 14. Critérios de aceitação

Os critérios utilizados para liberação da primeira versão incluíram:

- Aprovação dos testes funcionais consolidados.
- Aprovação dos testes automatizados da versão integrada.
- Ausência de erros bloqueadores de análise estática.
- Ausência de defeitos bloqueadores conhecidos no ambiente homologado.
- Integração das contribuições na branch main.
- Equivalência entre a árvore Git homologada e a árvore oficial.
- Assinatura digital válida.
- Integridade do APK distribuído.
- Validação funcional da variante Release.

## 15. Registro de defeitos

Durante o desenvolvimento foram identificadas falhas relacionadas a:

- Contadores globais durante filtragem.
- Ordenação de tarefas.
- Classificação de vencimentos.
- Compatibilidade com APIs anteriores.
- Consistência dos indicadores.
- Integração de recursos visuais.
- Inicialização do APK Release otimizado.

O detalhamento dos defeitos, diagnósticos e correções será apresentado no documento BUG_REPORT.md.

## 16. Limitações da homologação

- Os 160 resultados representam verificações acumuladas.
- Os testes instrumentados não foram repetidos após a última alteração da configuração de otimização Release.
- A compilação dos testes instrumentados foi validada após essa alteração.
- A compatibilidade em runtime com API 24 permanece pendente de validação específica.
- A execução em dispositivos com páginas de memória de 16 KiB permanece pendente.
- A verificação de alinhamento do APK não substitui a homologação em runtime nesses dispositivos.
- Permanecem 29 warnings de Lint por variante.
- A otimização Release permanece desabilitada devido ao BUG-007.
- A cobertura de testes automatizados de interface pode ser ampliada.
- Não foi estabelecida uma métrica percentual de cobertura de código.

## 17. Rastreabilidade

| Referência | Identificador |
| --- | --- |
| Versão integrada homologada em Debug | 7b3a652 |
| Identidade visual | c8304e4 |
| Correção Release | bf5ab6a |
| Commit oficial | 7cde2a0 |
| Git Tree oficial | 71dc1ce6f9445b77d6dece5bf9cd544105337f41 |
| Tag | v1.0.0 |

Os relatórios originais, registros de diagnóstico e evidências de assinatura foram preservados durante o processo de homologação.

## 18. Conclusão

A versão 1.0.0 do TaskIO foi aprovada nos critérios de homologação estabelecidos para a primeira distribuição.

Os resultados demonstram a integração funcional das principais funcionalidades, consistência dos dados, persistência local e funcionamento do APK Release assinado no ambiente validado.

A distribuição oficial foi concluída com confirmação de integridade do artefato disponibilizado.

As limitações identificadas permanecem registradas para evolução futura do projeto.

---

Responsável pela integração e homologação: Raudinei Santos.

HackSprint — Dezembro de 2026.

[Retornar ao README](../README.md)

---

## Homologação complementar da v1.0.1

### Rastreabilidade

| Identificador | Valor |
| --- | --- |
| Pull Request | 17 |
| Commit homologado | 9dcc01a |
| Merge das correções | 1b86e5e |
| Git Tree do PR homologado | 20a6b1e3afa5a9826336a0116c24451277f04c05 |
| Ambiente runtime | Android API 36 |

### Testes automatizados

| Categoria | Executados | Aprovados |
| --- | ---: | ---: |
| Testes unitários | 29 | 29 |
| Testes instrumentados | 28 | 28 |
| Total | 57 | 57 |

### Validações funcionais

- Contadores nos modos claro e escuro.
- Calendário em retrato e paisagem.
- Rolagem vertical.
- Separação mensal e semanal.
- Transição entre dezembro de 2026 e janeiro de 2027.
- Atualização reativa das estatísticas.
- Persistência após encerramento e reabertura.

### Homologação da atualização Release

| ID | Verificação | Resultado |
| --- | --- | --- |
| UPD-01 | Certificado digital preservado | PASS |
| UPD-02 | Atualização sem desinstalação | PASS |
| UPD-03 | Version Code atualizado | PASS |
| UPD-04 | Version Name atualizado | PASS |
| UPD-05 | Inicialização Release | PASS |
| UPD-06 | Preservação das tarefas | PASS |
| UPD-07 | Preservação das prioridades | PASS |
| UPD-08 | Preservação dos vencimentos e categorias | PASS |
| UPD-09 | Preservação das estatísticas | PASS |
| UPD-10 | Contadores no modo escuro | PASS |
| UPD-11 | Calendário em paisagem | PASS |
| UPD-12 | Agenda mensal e semanal | PASS |
| UPD-13 | Criação de tarefa | PASS |
| UPD-14 | Edição de tarefa | PASS |
| UPD-15 | Conclusão e reabertura | PASS |
| UPD-16 | Persistência após reinicialização | PASS |
| UPD-17 | Exclusão de tarefa | PASS |
| UPD-18 | Pesquisa e filtros | PASS |

Resultado: 18/18 verificações aprovadas, com base nos registros automatizados e na confirmação dos testes manuais.

### Resultado consolidado

- 57 testes automatizados do PR #17.
- 18 verificações de atualização Release.
- 75 verificações aprovadas nesta consolidação.

O total não representa 75 novos casos de teste distintos em relação à versão anterior.

### Limitações

- Compatibilidade em runtime com API 24 ainda não homologada.
- Compatibilidade em runtime com páginas de memória de 16 KiB ainda não homologada.
- Permanecem oportunidades de melhoria de contraste visual.
- Não foi estabelecida uma métrica percentual de cobertura de código.

---

## Homologação da v1.0.2

### Rastreabilidade

- Pull Request: #19.
- Commit homologado: 68228f1.
- Merge na main: 5c26f0c.
- Git Tree: 58b5ca830c40d6a9b935f07c94db000af122e809.

### Resultados

| Categoria | Aprovados |
| --- | ---: |
| Testes unitários | 29/29 |
| Testes instrumentados | 28/28 |
| Apresentação dos cartões | 12/12 |
| Pesquisa, filtros e ordenação | 10/10 |
| Gerenciamento de tarefas | 7/7 |
| Calendário | 9/9 |
| Regressão visual e integração | 6/6 |
| Verificações Release | 20/20 |
| Total | 121/121 |

Android Lint: 29 ocorrências em cada variante, sem novos tipos de ocorrência identificados na homologação do PR #19.

A atualização Release foi realizada sobre a v1.0.1, preservando os dados e o certificado digital.

Os testes funcionais foram registrados mediante confirmação manual.

### Balanço acumulado

| Etapa | Verificações aprovadas |
| --- | ---: |
| v1.0.0 | 160 |
| v1.0.1 | 75 |
| v1.0.2 | 121 |
| Total acumulado | 356 |

O total inclui regressões realizadas em diferentes versões e não representa 356 casos de teste distintos.
