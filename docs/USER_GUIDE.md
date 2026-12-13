<div align="center">

<img src="../app/src/main/ic_launcher-playstore.png" width="120" alt="TaskIO">

# TaskIO — Manual do Usuário

Organize suas tarefas. Acompanhe seu progresso.

**Versão 1.0.0**

</div>

---

## 1. Apresentação

O TaskIO é um aplicativo Android desenvolvido para auxiliar na organização de tarefas e atividades pessoais.

Com o TaskIO, você pode cadastrar atividades, definir prioridades, acompanhar vencimentos, consultar seu calendário e visualizar indicadores de produtividade.

O aplicativo funciona offline e mantém suas tarefas armazenadas localmente no dispositivo.

## 2. Requisitos

| Requisito | Informação |
| --- | --- |
| Sistema operacional | Android |
| Versão mínima declarada | Android 7.0 — API 24 |
| Ambiente homologado | Android 16 — API 36 |
| Conexão com a internet | Necessária para baixar o aplicativo |
| Funcionamento após instalação | Offline |
| Tamanho do instalador | Aproximadamente 18,82 MiB |
| Cadastro de usuário | Não necessário |

A compatibilidade com todas as versões intermediárias do Android ainda não foi homologada individualmente.

O dispositivo deverá possuir espaço livre suficiente para a instalação e o armazenamento das tarefas.

## 3. Instalação

### 3.1. Download

Acesse a página oficial de distribuição:

[Baixar a versão mais recente do TaskIO](https://github.com/Josanpng/Taskio_App/releases/latest)

Também é possível consultar as versões disponíveis em:

[GitHub Releases](https://github.com/Josanpng/Taskio_App/releases)

O arquivo oficial da versão 1.0.0 possui o nome:

`TaskIO-v1.0-release.apk`

### 3.2. Instalação no dispositivo

1. Baixe o arquivo APK oficial.
2. Abra o arquivo utilizando o navegador ou gerenciador de arquivos.
3. Caso solicitado, autorize a instalação de aplicativos provenientes dessa fonte.
4. Confirme a instalação.
5. Aguarde a conclusão do processo.
6. Abra o aplicativo TaskIO.
7. Revogue a autorização de instalação por essa fonte, caso não seja mais necessária.

Utilize exclusivamente o arquivo disponibilizado no repositório oficial do projeto.

Não é necessário desabilitar permanentemente os mecanismos de proteção do Android.

### 3.3. Instalações anteriores

Caso exista uma versão de desenvolvimento instalada, o Android poderá impedir a instalação da versão oficial devido à diferença entre os certificados utilizados.

A desinstalação do aplicativo anterior poderá excluir todas as tarefas armazenadas.

Não desinstale uma versão que contenha informações importantes sem considerar esse risco.

## 4. Primeiro acesso

Ao abrir o TaskIO pela primeira vez, será apresentada a tela inicial do aplicativo.

Em uma instalação nova, ainda não existem tarefas cadastradas.

Os indicadores de tarefas e produtividade serão apresentados inicialmente sem registros.

Não é necessário criar uma conta, informar e-mail ou realizar autenticação em um serviço remoto.

## 5. Navegação principal

O TaskIO está organizado em três áreas principais.

| Área | Finalidade |
| --- | --- |
| Tarefas | Cadastro, consulta e gerenciamento das atividades |
| Calendário | Organização das tarefas por datas |
| Estatísticas | Acompanhamento dos indicadores de produtividade |

A navegação permite alternar entre as áreas sem perder as informações já salvas.

```mermaid
flowchart LR
    A["Tarefas"]
    B["Calendário"]
    C["Estatísticas"]

    A <--> B
    B <--> C
    C <--> A
```

## 6. Criar uma tarefa

Para cadastrar uma atividade:

1. Acesse a área de tarefas.
2. Selecione a opção de criar uma tarefa.
3. Informe o título.
4. Adicione observações, caso necessário.
5. Selecione a prioridade.
6. Informe uma categoria, se desejar.
7. Defina a data de vencimento, se necessário.
8. Salve a tarefa.

### 6.1. Campos disponíveis

| Campo | Descrição | Obrigatório |
| --- | --- | --- |
| Título | Identificação da atividade | Sim |
| Observações | Informações complementares | Não |
| Prioridade | Importância da tarefa | Possui valor padrão |
| Categoria | Organização temática | Não |
| Vencimento | Data prevista para conclusão | Não |

O título não pode estar vazio ou conter somente espaços.

### 6.2. Exemplo de tarefa

| Campo | Exemplo |
| --- | --- |
| Título | Estudar para a avaliação |
| Observações | Revisar os capítulos 1 e 2 |
| Prioridade | Alta |
| Categoria | Estudos |
| Vencimento | Data escolhida pelo usuário |

## 7. Prioridades

As prioridades ajudam a organizar as atividades conforme sua importância.

| Prioridade | Utilização sugerida |
| --- | --- |
| Alta | Atividades importantes ou urgentes |
| Média | Atividades de importância regular |
| Baixa | Atividades que podem ser realizadas posteriormente |

A prioridade pode ser alterada durante a edição da tarefa.

A definição da prioridade não altera automaticamente o vencimento ou a situação da tarefa.

## 8. Situação das tarefas

Cada tarefa pertence a uma das três situações apresentadas pelo aplicativo.

| Situação | Significado |
| --- | --- |
| Pendente | Tarefa ainda não concluída e não atrasada |
| Atrasada | Tarefa não concluída com vencimento anterior ao dia atual |
| Concluída | Tarefa marcada como finalizada |

### 8.1. Vencimento no dia atual

Uma tarefa com vencimento para hoje permanece pendente durante o dia, enquanto não for concluída.

Caso o dia termine sem que a tarefa seja concluída, ela poderá ser classificada como atrasada.

### 8.2. Tarefas sem vencimento

Uma tarefa sem data de vencimento permanece pendente até ser concluída.

### 8.3. Tarefas concluídas

Uma tarefa concluída não é contabilizada simultaneamente como atrasada.

## 9. Editar uma tarefa

Para alterar uma atividade existente:

1. Localize a tarefa.
2. Acesse a opção de edição.
3. Modifique as informações desejadas.
4. Salve as alterações.

É possível atualizar o título, as observações, a prioridade, a categoria e o vencimento.

As alterações salvas são refletidas na listagem e nos indicadores correspondentes.

## 10. Concluir uma tarefa

Quando finalizar uma atividade:

1. Localize a tarefa.
2. Utilize o controle de conclusão.
3. Confirme visualmente sua nova situação.

A tarefa passará a ser contabilizada como concluída.

Os indicadores de produtividade serão atualizados conforme o novo estado.

## 11. Reabrir uma tarefa

Uma tarefa concluída pode voltar a ser considerada não concluída.

Para isso, utilize novamente o controle de conclusão da tarefa.

Após a reabertura, sua situação será determinada pela data de vencimento:

- Pendente, quando não estiver atrasada.
- Atrasada, quando o vencimento for anterior ao dia atual.

## 12. Excluir uma tarefa

Para remover uma atividade:

1. Localize a tarefa.
2. Selecione a opção de exclusão.
3. Confira a confirmação apresentada.
4. Confirme ou cancele a operação.

A confirmação evita exclusões acidentais.

Uma tarefa excluída deixa de participar das listagens e dos indicadores.

A versão atual não disponibiliza uma lixeira para recuperação de tarefas excluídas.

## 13. Pesquisa de tarefas

A pesquisa permite localizar atividades pelo título.

Para utilizar:

1. Acesse a listagem de tarefas.
2. Informe parte ou a totalidade do título no campo de pesquisa.
3. Consulte os resultados encontrados.

A pesquisa pode ser combinada com os filtros disponíveis.

A ausência de resultados não significa necessariamente que não existam tarefas cadastradas. Verifique os critérios de pesquisa e filtragem.

## 14. Filtros

Os filtros permitem visualizar determinados grupos de tarefas.

### 14.1. Filtros por situação

- Todas.
- Pendentes.
- Atrasadas.
- Concluídas.

### 14.2. Filtros por prioridade (histórico até v1.0.1)

> A partir da v1.0.2, o filtro específico por prioridade foi removido da interface. As opções abaixo são mantidas exclusivamente como registro das versões anteriores.

- Todas as prioridades.
- Alta.
- Média.
- Baixa.

Os filtros podem ser combinados para localizar atividades específicas.

Por exemplo, é possível consultar tarefas atrasadas de prioridade alta.

A aplicação dos filtros não modifica os dados armazenados nem os indicadores globais do aplicativo.

## 15. Ordenação

O TaskIO permite organizar a apresentação das tarefas por critérios como prioridade ou vencimento.

A ordenação modifica a sequência de apresentação, sem alterar as informações cadastradas.

Na v1.0.2, a ordenação por prioridade apresenta primeiro as tarefas de prioridade alta, seguidas pelas prioridades média e baixa.

Na v1.0.2, a ordenação por vencimento apresenta os prazos mais próximos primeiro. Tarefas sem vencimento são apresentadas ao final da lista.

## 16. Calendário

O calendário permite acompanhar as tarefas associadas a datas.

### 16.1. Visualização mensal

Apresenta uma visão geral do mês.

Pode ser utilizada para consultar datas e planejar atividades distribuídas ao longo do período.

### 16.2. Visualização semanal

Apresenta as atividades de forma organizada em uma semana.

É útil para acompanhar compromissos e tarefas de curto prazo.

### 16.3. Consulta por data

Navegue entre meses ou semanas para consultar as tarefas com vencimento no período exibido.

As tarefas sem vencimento não possuem uma data específica para apresentação no calendário.

## 17. Estatísticas

O painel de estatísticas apresenta informações sobre as atividades cadastradas.

### 17.1. Indicadores

| Indicador | Significado |
| --- | --- |
| Total | Quantidade de tarefas cadastradas |
| Pendentes | Tarefas não concluídas e não atrasadas |
| Atrasadas | Tarefas não concluídas com prazo vencido |
| Concluídas | Tarefas finalizadas |
| Taxa de conclusão | Percentual de tarefas concluídas |
| Prioridades | Distribuição das tarefas por importância |

### 17.2. Exemplo de produtividade

Considere cinco tarefas cadastradas:

| Situação | Quantidade |
| --- | ---: |
| Pendentes | 2 |
| Atrasadas | 1 |
| Concluídas | 2 |
| Total | 5 |

Nesse exemplo, a taxa de conclusão será de 40%.

Os indicadores são atualizados conforme as tarefas são criadas, editadas, concluídas, reabertas ou excluídas.

### 17.3. Detalhamento

Os indicadores que disponibilizam acesso ao detalhamento permitem consultar as tarefas correspondentes.

## 18. Modo claro e escuro

O TaskIO oferece suporte aos modos claro e escuro.

A aparência acompanha a configuração de tema utilizada pelo dispositivo.

Para modificar o tema, utilize as configurações de aparência do Android.

A alteração do tema não modifica as tarefas cadastradas.

## 19. Armazenamento das informações

As tarefas são armazenadas localmente no dispositivo utilizando um banco de dados.

As informações salvas permanecem disponíveis após o encerramento e a reabertura do aplicativo, desde que os dados da instalação sejam preservados.

A versão atual não possui sincronização própria entre dispositivos ou serviço de armazenamento remoto.

### 19.1. Cuidados com os dados

A exclusão dos dados do aplicativo ou sua desinstalação pode remover as informações cadastradas.

Não utilize a opção Limpar armazenamento do Android sem considerar a perda dos registros.

Não existe, nesta versão, uma funcionalidade própria de exportação ou restauração das tarefas.

## 20. Exemplo de utilização

Uma forma de utilizar o TaskIO no cotidiano é cadastrar três atividades com prioridades diferentes.

| Atividade | Prioridade | Vencimento |
| --- | --- | --- |
| Entregar trabalho acadêmico | Alta | Hoje |
| Revisar conteúdo | Média | Amanhã |
| Organizar materiais | Baixa | Sem vencimento |

Durante o dia:

1. Consulte as atividades pendentes.
2. Organize a lista por prioridade ou vencimento.
3. Conclua as tarefas realizadas.
4. Consulte o calendário.
5. Acompanhe seu progresso no painel de estatísticas.

O aplicativo permite manter uma visão centralizada das atividades pessoais.

## 21. Solução de problemas

| Problema | Orientação |
| --- | --- |
| APK não instala | Verificar a versão do Android, espaço disponível e origem do arquivo |
| Conflito com instalação anterior | Verificar se existe uma versão assinada com outro certificado |
| Nenhuma tarefa aparece | Conferir os filtros e o campo de pesquisa |
| Tarefa não aparece no calendário | Verificar se possui vencimento e se a data pertence ao mês ou à semana exibida |
| Tarefa aparece como atrasada | Conferir sua data de vencimento e estado de conclusão |
| Tema diferente do esperado | Conferir as configurações de aparência do Android |
| Aplicativo não inicia | Confirmar se foi instalada a versão oficial publicada |

Se o problema persistir, registre a versão do Android, a versão do aplicativo, a descrição do comportamento e, quando possível, uma captura de tela sem informações pessoais.

Os problemas podem ser comunicados à equipe pelo repositório oficial:

[TaskIO — GitHub](https://github.com/Josanpng/Taskio_App)

## 22. Segurança e integridade

O APK oficial é assinado digitalmente com o certificado do projeto.

Para usuários com conhecimentos técnicos, o arquivo pode ser verificado utilizando SHA-256.

Hash oficial da versão 1.0.0:

```text
FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6
```

Caso o hash do arquivo baixado seja diferente, não utilize o instalador até confirmar sua origem.

## 23. Limitações da versão atual

- Armazenamento local das tarefas.
- Ausência de sincronização própria entre dispositivos.
- Ausência de exportação de tarefas pela interface.
- Ausência de recuperação de tarefas excluídas.
- Compatibilidade em versões adicionais do Android ainda em avaliação.
- Compatibilidade em dispositivos com páginas de memória de 16 KiB ainda não homologada.

## 24. Sobre o projeto

O TaskIO foi desenvolvido colaborativamente durante o HackSprint, em dezembro de 2026.

O projeto integra interface Android, gerenciamento de tarefas, persistência local, calendário, estatísticas e práticas de desenvolvimento e garantia da qualidade.

---

**TaskIO — Organização, produtividade e acompanhamento de tarefas.**

[Download oficial](https://github.com/Josanpng/Taskio_App/releases/latest)

[Retornar ao README](../README.md)

---

## Atualização do calendário na v1.0.1

A partir da versão v1.0.1, o calendário apresenta as tarefas de acordo com o período exibido.

### Visualização mensal

A agenda mensal apresenta as tarefas com vencimento no mês exibido, inclusive quando pertencem a dias diferentes.

### Visualização semanal

A agenda semanal apresenta as tarefas com vencimento na semana selecionada.

Semanas que atravessam meses ou anos incluem as tarefas pertencentes a todo o intervalo correspondente.

### Indicadores

Os indicadores de tarefas pendentes, concluídas e atrasadas acompanham o período exibido no calendário.

Tarefas sem vencimento permanecem disponíveis na lista principal e nas estatísticas globais, mas não integram a agenda por datas.

### Orientação paisagem

É possível utilizar o calendário em orientação horizontal e realizar a rolagem vertical para acessar o conteúdo.

### Atualização do aplicativo

Usuários da versão v1.0.0 podem instalar o APK v1.0.1 sobre a instalação existente, sem desinstalar o aplicativo anterior.

A atualização foi homologada com preservação das tarefas cadastradas.

---

## Alterações na interface da v1.0.2

Os cartões da tela principal passaram a apresentar a descrição e a categoria da tarefa quando preenchidas.

As cores dos cartões estão associadas às prioridades alta, média e baixa.

O painel Refinar lista foi removido para simplificar a interface.

Na versão atual, utilize:

- Os filtros superiores para selecionar tarefas por situação.
- O campo de pesquisa para localizar tarefas pelo título.
- O controle de ordenação superior para alternar entre prioridade e vencimento.

O filtro específico por prioridade e as opções adicionais de ordenação das versões anteriores não estão disponíveis na v1.0.2.

O calendário mantém as visualizações mensal e semanal, com cartões e ícones de conclusão padronizados.

Usuários da v1.0.1 podem atualizar o aplicativo sem desinstalar a versão anterior.
