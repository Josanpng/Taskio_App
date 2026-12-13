# TaskIO — Registro de Defeitos e Resolução de Problemas

## 1. Objetivo

Este documento consolida os principais defeitos identificados durante o desenvolvimento, integração e homologação do TaskIO.

O registro contempla os sintomas observados, impactos, diagnósticos, ações corretivas, resultados de validação e referências de versionamento.

O objetivo é preservar o conhecimento técnico adquirido durante o projeto e facilitar futuras atividades de manutenção.

## 2. Classificação de severidade

| Severidade | Definição |
| --- | --- |
| Crítica | Impede a execução ou distribuição do aplicativo |
| Alta | Compromete funcionalidades essenciais ou a consistência dos dados |
| Média | Afeta funcionalidades específicas sem impedir a utilização geral |
| Baixa | Problemas visuais ou técnicos de impacto limitado |

## 3. Processo de tratamento

O tratamento dos defeitos seguiu uma abordagem incremental.

```mermaid
flowchart TD
    A["Identificação do defeito"]
    B["Reprodução"]
    C["Coleta de evidências"]
    D["Diagnóstico"]
    E["Isolamento da alteração"]
    F["Implementação da correção"]
    G["Testes de regressão"]
    H["Revisão e integração"]
    I["Registro documental"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
    F --> G
    G -->|"Aprovado"| H
    G -->|"Reprovado"| D
    H --> I
```

Sempre que necessário, foram utilizadas branches independentes, ambientes de homologação e backups dos artefatos envolvidos.

## 4. Resumo dos defeitos

| ID | Descrição | Severidade | Situação |
| --- | --- | --- | --- |
| BUG-001 | Contadores globais durante filtragem | Média | Resolvido |
| BUG-002 | Ordenação incorreta por prioridade | Média | Resolvido |
| BUG-003 | Classificação incorreta de vencimentos | Alta | Resolvido |
| BUG-004 | Compatibilidade com APIs anteriores | Alta | Corrigido estaticamente |
| BUG-005 | Inconsistência no detalhamento das estatísticas | Alta | Resolvido |
| BUG-006 | Uso não observável de Locale | Média | Tratado durante integração |
| BUG-007 | Crash na inicialização Release | Crítica | Resolvido no ambiente homologado |

Os identificadores são referências internas adotadas durante o acompanhamento do projeto.

---

## 5. BUG-001 — Contadores globais inconsistentes

### Descrição

Os indicadores gerais de tarefas eram alterados indevidamente quando filtros eram aplicados à listagem.

### Impacto

A interface poderia apresentar totais incompatíveis com a quantidade real de tarefas armazenadas.

O usuário poderia interpretar o resultado filtrado como a situação global de suas atividades.

### Diagnóstico

Os indicadores estavam associados ao conjunto de tarefas resultante da filtragem, quando deveriam considerar a coleção global.

### Correção

Separar o conjunto de tarefas utilizado nos indicadores globais do conjunto utilizado para apresentação dos resultados filtrados.

### Critérios de aceitação

- Alterar os filtros sem modificar os indicadores globais.
- Preservar a consistência entre os totais.
- Manter a atualização dos indicadores após criação, edição e exclusão.

### Rastreabilidade

| Referência | Identificador |
| --- | --- |
| Commit corretivo | bdb0b26 |
| Pull Request | 5 |
| Merge commit | c5070eb |

### Resultado

Correção incorporada e validada durante os testes de integração.

---

## 6. BUG-002 — Ordenação incorreta por prioridade

### Descrição

A ordenação das tarefas por prioridade não apresentava inicialmente a sequência esperada.

### Impacto

Tarefas de menor prioridade poderiam ser apresentadas antes de tarefas de maior relevância.

### Correção

Adequação da ordenação para respeitar a sequência funcional de prioridades.

```text
Alta > Média > Baixa
```

### Validação

- Criar tarefas com prioridades diferentes.
- Selecionar ordenação por prioridade.
- Verificar a sequência apresentada.
- Confirmar a consistência após edição das prioridades.

### Resultado

Comportamento corrigido na integração final das funcionalidades.

A versão integrada foi aprovada nos testes funcionais de pesquisa, filtros e ordenação.

---

## 7. BUG-003 — Classificação incorreta de vencimentos

### Descrição

A classificação de tarefas atrasadas poderia considerar inadequadamente o horário armazenado na data de vencimento.

Uma tarefa com vencimento no dia atual poderia ser apresentada como atrasada antes do encerramento daquele dia.

### Impacto

- Classificação incorreta das tarefas.
- Divergência entre listagem, calendário e estatísticas.
- Indicadores inconsistentes.

### Diagnóstico

A comparação de valores temporais absolutos não representava corretamente a regra de negócio baseada no dia civil.

### Correção

Centralizar a classificação de situação em TaskStatus.kt.

A regra considera a data local, o fuso horário e o estado de conclusão.

| Condição | Situação esperada |
| --- | --- |
| Tarefa concluída | COMPLETED |
| Vencimento anterior ao dia atual e não concluída | OVERDUE |
| Vencimento no dia atual e não concluída | PENDING |
| Vencimento futuro e não concluída | PENDING |
| Sem vencimento e não concluída | PENDING |

A conclusão possui precedência sobre a classificação de vencimento.

### Validação

Foram adicionados 12 testes unitários relacionados à classificação de situação, incluindo datas anteriores, atuais e futuras, ausência de vencimento e diferenças de fuso horário.

As verificações funcionais também contemplaram a consistência entre as telas.

### Rastreabilidade

| Referência | Identificador |
| --- | --- |
| Commit corretivo | a564e8c |
| Pull Request | 12 |

### Resultado

Correção incorporada e aprovada nos testes automatizados e funcionais.

---

## 8. BUG-004 — Compatibilidade com APIs anteriores

### Descrição

A análise estática identificou incompatibilidades entre determinadas APIs utilizadas pelo aplicativo e o Minimum SDK declarado.

### Impacto

A aplicação poderia apresentar incompatibilidades em versões anteriores do Android.

### Diagnóstico

Foram identificados 98 erros da categoria NewApi em uma etapa anterior da integração.

Os problemas estavam associados ao uso de APIs e recursos que exigiam versões superiores ao Minimum SDK configurado.

### Correção

Foram realizadas adequações relacionadas a:

- Configuração de core library desugaring.
- Compatibilidade das APIs utilizadas pelo aplicativo.
- Separação de recursos específicos por versão do Android.
- Ajustes nos recursos de tema.

### Validação

| Verificação | Resultado |
| --- | --- |
| Compilação Debug | PASS |
| Análise estática após correção | PASS |
| Erros NewApi | 0 |
| Testes funcionais em API 36 | PASS |

### Rastreabilidade

| Referência | Identificador |
| --- | --- |
| Commit corretivo | 3773bcf |
| Pull Request | 12 |

### Resultado

Os erros de compatibilidade identificados pela análise estática foram eliminados.

A compatibilidade em runtime com Android API 24 ainda necessita de homologação específica.

---

## 9. BUG-005 — Inconsistência nas estatísticas

### Descrição

O detalhamento das estatísticas poderia apresentar classificações diferentes das utilizadas pelos indicadores gerais.

### Impacto

O usuário poderia visualizar quantidades divergentes entre os indicadores e as tarefas apresentadas nas telas de detalhamento.

### Correção

Utilizar critérios consistentes de classificação e uma visão compartilhada dos dados.

A integração das estatísticas passou a considerar a atualização reativa das tarefas e a classificação centralizada de situação.

### Critérios de aceitação

- Correspondência entre indicadores e detalhamento.
- Atualização após criação de tarefas.
- Atualização após edição.
- Atualização após conclusão e reabertura.
- Atualização após exclusão.
- Consistência das quantidades por prioridade.

### Referências técnicas

| Commit | Contribuição |
| --- | --- |
| 9e39bf9 | Integração reativa das estatísticas |
| d309243 | Ampliação da cobertura de testes de prioridades |
| a564e8c | Unificação da classificação de situação |

### Resultado

Indicadores e detalhamento aprovados durante a homologação integrada.

---

## 10. BUG-006 — Uso não observável de Locale

### Descrição

Durante uma etapa de integração paralela da interface, a análise estática identificou a utilização de Locale sem observação adequada das mudanças de configuração.

### Impacto

A apresentação de datas e informações dependentes da configuração regional poderia não acompanhar corretamente determinadas mudanças do ambiente.

### Tratamento

Na integração experimental, foi utilizada a configuração regional disponibilizada por LocalConfiguration.

A versão integrada posteriormente adotada pela equipe foi novamente submetida à análise estática.

### Resultado

O problema não foi observado como erro bloqueador na análise estática da versão integrada final.

A alteração experimental não deve ser interpretada como um commit corretivo independente incorporado à versão oficial.

---

## 11. BUG-007 — Crash na inicialização do APK Release

### 11.1. Identificação

| Propriedade | Valor |
| --- | --- |
| Severidade | Crítica |
| Prioridade | Bloqueador de distribuição |
| Variante afetada | Release |
| Variante Debug | Operacional |
| Data da identificação | 12/12/2026 |
| Ambiente | TaskIO_QA_Release |
| Android | API 36 |
| Arquitetura | x86_64 |
| Página de memória | 4096 bytes |

### 11.2. Sintoma

O APK Release era compilado, assinado e instalado corretamente.

Entretanto, durante a inicialização, a aplicação era encerrada pelo Android.

A interface do sistema apresentava a mensagem:

```text
TaskIO keeps stopping
```

A falha impedia a utilização do aplicativo e bloqueava sua distribuição oficial.

### 11.3. Diagnóstico

A investigação foi realizada por meio do Android Debug Bridge e da análise do Logcat.

Comando utilizado:

```powershell
adb -s emulator-5556 logcat -d -b crash
```

A exceção principal estava associada ao AndroidX Startup:

```text
java.lang.RuntimeException:
Unable to get provider androidx.startup.InitializationProvider
```

A causa imediata identificada foi:

```text
java.lang.IllegalAccessError:
Class kotlin.collections.e extended by class ml is inaccessible
```

A falha ocorria durante a inicialização relacionada ao AndroidX Lifecycle.

### 11.4. Análise do mapeamento R8

O build Release utilizava otimização de código.

Os arquivos de mapeamento foram preservados antes de qualquer nova compilação.

| Classe obfuscada | Classe original |
| --- | --- |
| cc | androidx.startup.AppInitializer |
| el1 | androidx.startup.StartupException |
| kotlin.collections.e | kotlin.collections.CollectionsKt__IterablesKt |
| ml | kotlin.collections.CollectionsKt__MutableCollectionsJVMKt |

Versão do compilador identificada:

```text
R8 9.5.29
```

O mapeamento permitiu identificar as classes originais envolvidas na violação de acesso.

### 11.5. Hipótese técnica

A configuração de otimização Release estava associada à falha de acesso entre classes.

A transformação específica responsável pelo comportamento não foi determinada.

Foram preservadas as dependências, a arquitetura, os recursos visuais e as regras de negócio durante a investigação.

### 11.6. Correção experimental

Foi criada uma branch independente:

```text
fix/release-runtime
```

Configuração anterior:

```kotlin
buildTypes {
    release {
        optimization {
            enable = true
            packageScope = setOf(
                "androidx.**",
                "kotlin.**",
                "kotlinx.**"
            )
        }
    }
}
```

Configuração corrigida:

```kotlin
buildTypes {
    release {
        optimization {
            enable = false
        }
    }
}
```

A alteração ficou restrita ao arquivo:

```text
app/build.gradle.kts
```

Não foram realizadas alterações nas dependências ou nas funcionalidades.

### 11.7. Preservação das evidências

Antes da correção foram preservados:

- APK Release defeituoso.
- Logcat de crashes.
- Logcat completo.
- Configuração original do Gradle.
- Arquivo mapping.txt.
- Arquivos complementares produzidos pelo R8.
- Hash SHA-256 do APK defeituoso.

O APK defeituoso foi retirado do diretório destinado à distribuição.

### 11.8. Validação da correção

Após a alteração, foram realizadas nova compilação, assinatura digital e instalação.

| Verificação | Resultado |
| --- | --- |
| Compilação Release | PASS |
| Alinhamento | PASS |
| Assinatura digital | PASS |
| Instalação | PASS |
| Inicialização | PASS |
| Processo em execução | PASS |
| Novos crashes durante a validação | Nenhum observado |
| Flag DEBUGGABLE | Ausente |
| Testes funcionais Release | 24/24 |
| Android Lint Debug | 0 erros |
| Android Lint Release | 0 erros |

A versão corrigida permaneceu em execução sem reproduzir a falha anterior.

### 11.9. Impacto da correção

| Propriedade | RC1 otimizada | RC2 sem otimização |
| --- | ---: | ---: |
| Tamanho do APK assinado em bytes | 8531098 | 19736125 |
| Tamanho aproximado em MiB | 8,14 | 18,82 |
| Inicialização | FAIL | PASS |
| Homologação funcional Release | Bloqueada | 24/24 |

O aumento do tamanho do APK foi aceito para priorizar a estabilidade da primeira versão.

A assinatura digital foi preservada mediante utilização do mesmo certificado do projeto.

### 11.10. Integridade dos artefatos

APK defeituoso:

```text
D5142AF0B691B3F3806F4B85982ECD5877BE1E81E7FA698680F1C925F9050D90
```

APK corrigido e publicado:

```text
FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6
```

Os valores correspondem aos hashes SHA-256 dos respectivos APKs assinados.

### 11.11. Rastreabilidade Git

| Referência | Identificador |
| --- | --- |
| Commit de branding | c8304e4 |
| Commit corretivo | bf5ab6a |
| Pull Request corretivo | 15 |
| Merge na branch de branding | 256ea71 |
| Pull Request de integração final | 14 |
| Merge na main | 7cde2a0 |
| Tag oficial | v1.0.0 |

A equivalência entre a árvore Git homologada e a árvore oficial foi confirmada antes da publicação.

### 11.12. Resultado

O defeito foi resolvido no ambiente de homologação mediante desabilitação da configuração de otimização Release.

O APK corrigido foi aprovado nos testes funcionais, publicado no GitHub e baixado novamente para validação de integridade.

A transformação específica do R8 que provocou a violação de acesso permanece como objeto de investigação futura.

---

## 12. Lições aprendidas

- A aprovação do build Debug não garante o funcionamento da variante Release.
- A compilação bem-sucedida não garante a execução correta em runtime.
- A validação de assinatura digital não substitui a homologação funcional.
- O Logcat é essencial para diagnóstico de falhas de inicialização.
- Os arquivos de mapeamento devem ser preservados quando existe obfuscação.
- A utilização de branches independentes facilita o isolamento das correções.
- A equivalência das árvores Git facilita a rastreabilidade da distribuição.
- A validação pós-publicação confirma a integridade do artefato distribuído.
- A integração incremental reduz riscos durante o desenvolvimento colaborativo.

## 13. Dívida técnica

As seguintes atividades permanecem recomendadas para versões futuras:

| Atividade | Finalidade |
| --- | --- |
| Investigar as transformações do R8 | Reintroduzir otimização de forma segura |
| Validar Android API 24 em runtime | Confirmar a compatibilidade mínima declarada |
| Validar páginas de memória de 16 KiB | Ampliar a compatibilidade com dispositivos |
| Configurar exportação de schemas Room | Facilitar futuras migrações |
| Tratar warnings do Android Lint | Melhorar a manutenção do código |
| Ampliar testes automatizados de interface | Reduzir regressões visuais e funcionais |
| Configurar integração contínua | Automatizar verificações do projeto |

## 14. Conclusão

O tratamento dos defeitos identificados permitiu consolidar a integração das funcionalidades e viabilizar a distribuição oficial do TaskIO.

A versão 1.0.0 foi publicada sem defeitos bloqueadores conhecidos no ambiente homologado.

Os resultados e limitações permanecem registrados para orientar futuras evoluções do aplicativo.

---

HackSprint — Dezembro de 2026.

[Relatório de qualidade](QUALITY_ASSURANCE.md)

[Documentação de arquitetura](ARCHITECTURE.md)

[Retornar ao README](../README.md)

---

## Defeitos identificados após a distribuição v1.0.0

| ID | Descrição | Severidade | Situação |
| --- | --- | --- | --- |
| BUG-008 | Baixa legibilidade dos contadores no modo escuro | Média | Resolvido na v1.0.1 |
| BUG-009 | Calendário sem rolagem adequada em paisagem | Média | Resolvido na v1.0.1 |
| BUG-010 | Fundo branco do logotipo no modo escuro | Baixa | Pendente |
| BUG-011 | Baixo contraste em componentes das estatísticas | Média | Pendente |
| BUG-012 | Baixo contraste em componentes do calendário | Média | Pendente |

### BUG-008 — Contadores no modo escuro

O componente SummaryCard utilizava uma cor de fundo fixa incompatível com determinados elementos do tema escuro.

A correção utilizou cores provenientes do MaterialTheme.colorScheme.

Resultado: legibilidade validada nos temas claro e escuro.

### BUG-009 — Calendário em paisagem

O conteúdo do calendário não podia ser acessado integralmente em determinadas configurações de orientação horizontal.

A estrutura de layout foi alterada para permitir rolagem vertical do conteúdo.

Resultado: rolagem e acesso à agenda validados em paisagem.

### BUG-010 a BUG-012 — Contraste visual

Os problemas foram identificados por inspeção visual durante a homologação do PR #17.

Não foram realizadas medições quantitativas de contraste ou auditorias completas de acessibilidade.

Esses itens permanecem como melhorias pendentes e não bloquearam os cenários funcionais homologados.

### Rastreabilidade das correções

- Pull Request: #17.
- Commit homologado: 9dcc01a.
- Merge das correções: 1b86e5e.
- Versão corretiva: v1.0.1.

---

## Revisão visual na v1.0.2

O PR #19 introduziu melhorias nos cartões da tela principal e do calendário, incluindo novas cores e ícones.

Os testes funcionais nos modos claro e escuro foram aprovados.

Os BUG-010, BUG-011 e BUG-012 permanecem registrados como oportunidades de melhoria, pois não foi realizada uma auditoria quantitativa de acessibilidade.

A inicialização Release foi aprovada sem reincidência observada do BUG-007.
