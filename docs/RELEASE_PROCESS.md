# TaskIO — Processo de Compilação e Distribuição

## 1. Objetivo

Este documento descreve o processo de preparação, compilação, assinatura digital, homologação e distribuição oficial do aplicativo TaskIO.

O procedimento estabelece critérios para publicação de novas versões, preservando a integridade dos artefatos, a rastreabilidade do código-fonte e a segurança dos materiais de assinatura.

## 2. Visão geral do processo

```mermaid
flowchart TD
    A["Código-fonte"]
    B["Integração das contribuições"]
    C["Testes automatizados"]
    D["Homologação Debug"]
    E["Análise estática"]
    F["Compilação Release"]
    G["Alinhamento do APK"]
    H["Assinatura digital"]
    I["Homologação Release"]
    J["Validação da main"]
    K["Tag Git"]
    L["GitHub Release"]
    M["Validação pós-publicação"]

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
    K --> L
    L --> M
```

A publicação somente deve ocorrer após o atendimento dos critérios de qualidade estabelecidos.

## 3. Identificação da versão oficial

| Propriedade | Valor |
| --- | --- |
| Aplicativo | TaskIO |
| Release | v1.0.0 |
| Version Name | 1.0 |
| Version Code | 1 |
| Application ID | com.example.taskio_app |
| Minimum SDK declarado | 24 |
| Target SDK | 37 |
| Compile SDK | 37 |
| Distribuição | GitHub Releases |
| Data da publicação | 12/12/2026 |

O versionamento externo utiliza a tag Git v1.0.0, enquanto o versionamento interno do aplicativo utiliza Version Name 1.0 e Version Code 1.

Em versões futuras, o Version Code deverá ser incrementado para permitir atualizações compatíveis no Android.

## 4. Pré-requisitos

| Componente | Finalidade |
| --- | --- |
| Git | Versionamento |
| Android Studio | Desenvolvimento e configuração |
| JDK compatível | Execução do Gradle |
| Android SDK | Compilação e ferramentas Android |
| Gradle Wrapper | Compilação reproduzível |
| Android Build Tools | Alinhamento e assinatura |
| ADB | Instalação e diagnóstico |
| Android Emulator | Homologação |
| Keystore do projeto | Assinatura digital |

O processo da versão 1.0.0 utilizou Gradle 9.6.0 e Android Build Tools 36.1.0.

Os exemplos de comandos deste documento utilizam PowerShell.

## 5. Preparação do código-fonte

Antes de iniciar a preparação de uma versão:

```powershell
git fetch origin --prune
git status
git switch main
git pull --ff-only origin main
```

Verificar:

- Working tree limpo.
- Sincronização com a branch remota.
- Integração das funcionalidades previstas.
- Ausência de alterações não revisadas.
- Versionamento interno do aplicativo.
- Atendimento aos critérios de homologação.

A distribuição não deve ser preparada a partir de alterações locais desconhecidas ou não rastreáveis.

## 6. Estratégia de integração

O projeto utiliza branches independentes e Pull Requests para integração das contribuições.

As alterações devem ser revisadas antes de sua incorporação à main.

```mermaid
flowchart LR
    A["Feature / Fix"]
    B["Pull Request"]
    C["Revisão"]
    D["Merge"]
    E["Main"]
    F["Tag de distribuição"]

    A --> B
    B --> C
    C --> D
    D --> E
    E --> F
```

Os commits de merge permitem preservar o histórico das contribuições e das integrações realizadas.

## 7. Verificações anteriores à distribuição

Executar as verificações automatizadas:

```powershell
.\gradlew.bat :app:assembleDebug `
    :app:testDebugUnitTest `
    :app:assembleDebugAndroidTest `
    :app:lintDebug `
    :app:lintRelease
```

Os testes instrumentados devem ser executados em ambiente dedicado.

Antes da execução, conferir os dispositivos conectados e desconectar aqueles que não serão utilizados:

```powershell
adb devices -l
```

Com somente o emulador de testes pretendido conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

A execução de testes conectados pode modificar instalações ou dados do aplicativo.

Consultar QUALITY_ASSURANCE.md para informações sobre a estratégia e os critérios de homologação.

## 8. Compilação Release

Executar:

```powershell
.\gradlew.bat :app:assembleRelease --stacktrace
```

O APK não assinado é disponibilizado no diretório:

```text
app/build/outputs/apk/release/
```

Na configuração utilizada pelo TaskIO v1.0.0, o nome do artefato gerado é:

```text
app-release-unsigned.apk
```

A compilação bem-sucedida não garante a execução correta da aplicação.

O artefato precisa ser alinhado, assinado e homologado em runtime antes da distribuição.

## 9. Configuração de otimização

Na versão 1.0.0, a otimização Release encontra-se desabilitada:

```kotlin
buildTypes {
    release {
        optimization {
            enable = false
        }
    }
}
```

Essa configuração foi adotada após a identificação do BUG-007, relacionado à inicialização do APK Release otimizado.

A reintrodução da otimização deverá ser acompanhada de investigação técnica e nova homologação.

Consultar BUG_REPORT.md para detalhes do incidente.

## 10. Segurança da assinatura digital

O APK oficial utiliza um certificado próprio do projeto TaskIO.

| Propriedade | Valor |
| --- | --- |
| Tipo de armazenamento | PKCS12 |
| Algoritmo da chave | RSA |
| Tamanho da chave | 2048 bits |
| Certificado | TaskIO |
| APK Signature Scheme v2 | Validado |
| APK Signature Scheme v3 | Validado |

Fingerprint SHA-256 do certificado público:

```text
3CAC21C13CFB72E31D0EBB2541754521B854062614FB2F1FBDCD64527C41396C
```

O fingerprint do certificado não deve ser confundido com o hash SHA-256 do arquivo APK.

### 10.1. Proteção dos materiais de assinatura

- Manter a chave privada fora do repositório Git.
- Não publicar o arquivo keystore.
- Não incluir senhas em scripts ou commits.
- Restringir o acesso aos responsáveis autorizados.
- Manter backup protegido da chave de assinatura.
- Preservar a chave para futuras atualizações.

A perda da chave pode impedir a atualização de instalações existentes assinadas com o certificado original.

A exposição da chave pode comprometer a confiança na distribuição do aplicativo.

## 11. Alinhamento do APK

O alinhamento é realizado antes da assinatura.

Configurar as ferramentas:

```powershell
$buildTools = Join-Path $env:ANDROID_HOME "build-tools\36.1.0"

$zipalign = Join-Path $buildTools "zipalign.exe"

$apksigner = Join-Path $buildTools "apksigner.bat"

$unsignedApk = Join-Path $PWD `
    "app\build\outputs\apk\release\app-release-unsigned.apk"

$alignedApk = Join-Path $PWD `
    "app\build\outputs\apk\release\app-release-aligned.apk"
```

Executar:

```powershell
& $zipalign -P 16 -f 4 $unsignedApk $alignedApk

if ($LASTEXITCODE -ne 0) {
    throw "Falha no alinhamento do APK."
}
```

A opção de alinhamento de bibliotecas nativas em páginas de 16 KiB não comprova, isoladamente, a compatibilidade em runtime com dispositivos que utilizam esse tamanho de página.

## 12. Assinatura do APK

Utilizar o keystore oficial do projeto.

O caminho da chave deverá ser informado pelo responsável autorizado.

```powershell
$keystore = Read-Host "Caminho do keystore"

$keyAlias = Read-Host "Alias da chave"

$signedApk = Join-Path $PWD `
    "app\build\outputs\apk\release\TaskIO-release.apk"

& $apksigner sign `
    --ks $keystore `
    --ks-key-alias $keyAlias `
    --out $signedApk `
    $alignedApk

if ($LASTEXITCODE -ne 0) {
    throw "Falha na assinatura digital."
}
```

As credenciais devem ser informadas de maneira interativa, sem armazenamento no código-fonte.

Não modificar o conteúdo do APK após sua assinatura.

## 13. Verificação criptográfica

Verificar a assinatura:

```powershell
& $apksigner verify --verbose --print-certs $signedApk

if ($LASTEXITCODE -ne 0) {
    throw "Assinatura invalida."
}
```

Conferir o fingerprint do certificado com o certificado oficial do projeto.

Verificar o alinhamento:

```powershell
& $zipalign -c -P 16 4 $signedApk

if ($LASTEXITCODE -ne 0) {
    throw "Alinhamento invalido."
}
```

Calcular o hash SHA-256:

```powershell
Get-FileHash $signedApk -Algorithm SHA256 |
    Format-List
```

O hash deverá ser registrado como referência para validação posterior do artefato distribuído.

## 14. Homologação Release

A homologação deve ocorrer em ambiente independente da instalação Debug.

Verificar os dispositivos disponíveis:

```powershell
adb devices -l
```

Selecionar explicitamente o dispositivo de homologação:

```powershell
$releaseDevice = Read-Host "Serial do emulador Release"

adb -s $releaseDevice emu avd name
```

Confirmar que o ambiente selecionado corresponde ao emulador destinado à homologação Release.

Instalar o APK:

```powershell
adb -s $releaseDevice install $signedApk
```

Iniciar o aplicativo:

```powershell
adb -s $releaseDevice shell am start -W `
    -n "com.example.taskio_app/.MainActivity"
```

Verificar o processo:

```powershell
adb -s $releaseDevice shell pidof com.example.taskio_app
```

Verificar registros de crash:

```powershell
adb -s $releaseDevice logcat -d -b crash
```

Conferir os atributos da instalação:

```powershell
adb -s $releaseDevice shell dumpsys package `
    com.example.taskio_app |
    Select-String `
    -Pattern 'versionCode=|versionName=|minSdk=|targetSdk=|pkgFlags='
```

O APK Release não deve apresentar a flag DEBUGGABLE.

Executar a matriz de homologação funcional descrita em QUALITY_ASSURANCE.md.

Na versão 1.0.0 foram aprovados 24 cenários funcionais Release.

## 15. Rastreabilidade do código homologado

Antes da publicação, é necessário confirmar a correspondência entre o código homologado e o código oficial da distribuição.

A versão 1.0.0 utilizou as seguintes referências:

| Identificador | Valor |
| --- | --- |
| Commit de referência do build | bf5ab6aa6dc5153334e01204b6b9afef3534c980 |
| Commit oficial da distribuição | 7cde2a0e1188ffe9a46b7894e1770b794042ea55 |
| Git Tree homologada | 71dc1ce6f9445b77d6dece5bf9cd544105337f41 |

A equivalência foi confirmada por comparação das árvores Git.

```powershell
$validatedTree = git rev-parse "bf5ab6a^{tree}"

$officialTree = git rev-parse "7cde2a0^{tree}"

Write-Host "Arvores identicas: $($validatedTree -eq $officialTree)"

git diff --stat bf5ab6a 7cde2a0
```

Na versão 1.0.0, as árvores foram consideradas idênticas e não foram identificadas diferenças no conteúdo versionado.

Isso permitiu preservar o APK previamente homologado, evitando a substituição do artefato por uma nova compilação não testada.

A equivalência das árvores não implica, por si só, que novas compilações produzirão arquivos binariamente idênticos.

## 16. Versionamento com Git Tag

A versão oficial foi identificada por uma tag anotada.

Antes de criar novas tags:

```powershell
git fetch origin --tags

git tag --list

git ls-remote --tags origin
```

Para uma nova distribuição, utilizar uma tag inédita e o commit previamente validado.

Exemplo da publicação realizada para v1.0.0:

```powershell
git tag -a v1.0.0 `
    7cde2a0e1188ffe9a46b7894e1770b794042ea55 `
    -m "TaskIO v1.0.0 - HackSprint official release"
```

Publicação da tag:

```powershell
git push origin v1.0.0
```

Verificação:

```powershell
git rev-parse "v1.0.0^{commit}"

git rev-parse "v1.0.0^{tree}"

git ls-remote --tags origin "refs/tags/v1.0.0*"
```

Os comandos acima registram o procedimento histórico da primeira distribuição.

A tag v1.0.0 já existe e não deve ser recriada ou movida.

## 17. Publicação no GitHub Releases

A publicação deve conter:

- Tag correspondente à versão.
- Título da versão.
- Descrição das funcionalidades.
- Resultados de homologação.
- Informações de compatibilidade.
- Instruções de instalação.
- Limitações conhecidas.
- Hash SHA-256.
- APK Release assinado.

Não devem ser publicados:

- Keystore.
- Senhas.
- APKs defeituosos.
- APK Debug de desenvolvimento.
- Logs internos completos.
- Arquivos locais de diagnóstico contendo dados pessoais.
- Materiais privados de assinatura.

A versão 1.0.0 está disponível em:

https://github.com/Josanpng/Taskio_App/releases/tag/v1.0.0

## 18. Validação pós-publicação

Após a publicação, baixar novamente o APK disponibilizado no GitHub.

Exemplo:

```powershell
$releaseUrl = "https://github.com/Josanpng/Taskio_App/releases/download/v1.0.0/TaskIO-v1.0-release.apk"

$downloadedApk = Join-Path $env:TEMP `
    "TaskIO-v1.0-release.apk"

Invoke-WebRequest `
    -Uri $releaseUrl `
    -OutFile $downloadedApk
```

Comparar o hash:

```powershell
$expectedHash = "FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6"

$downloadedHash = (
    Get-FileHash $downloadedApk -Algorithm SHA256
).Hash

if ($downloadedHash -ne $expectedHash) {
    throw "Artefato distribuido apresenta divergencia."
}

Write-Host "Integridade confirmada."
```

Repetir as verificações de assinatura e alinhamento:

```powershell
& $apksigner verify --verbose --print-certs $downloadedApk

& $zipalign -c -P 16 4 $downloadedApk
```

Registrar os resultados.

A validação pós-publicação da versão 1.0.0 foi concluída com sucesso.

## 19. Identificação do artefato oficial

| Propriedade | Valor |
| --- | --- |
| Arquivo | TaskIO-v1.0-release.apk |
| Release | v1.0.0 |
| Tamanho em bytes | 19736125 |
| Tamanho aproximado | 18,82 MiB |
| Assinatura digital | Validada |
| Alinhamento | Validado |
| Homologação funcional | 24/24 |
| Integridade pós-publicação | Confirmada |

SHA-256:

```text
FFC035B2B6046B78C4F8DE4B5DEA138E5A5C6305401C30120CF3C7D3654A79C6
```

## 20. Checklist para futuras distribuições

- [ ] Definir a versão.
- [ ] Atualizar Version Name e Version Code quando necessário.
- [ ] Revisar as alterações.
- [ ] Executar os testes automatizados.
- [ ] Executar a análise estática.
- [ ] Homologar as funcionalidades.
- [ ] Compilar a variante Release.
- [ ] Alinhar o APK.
- [ ] Assinar com a chave oficial.
- [ ] Verificar a assinatura.
- [ ] Registrar o SHA-256.
- [ ] Homologar o APK Release.
- [ ] Confirmar o código-fonte oficial.
- [ ] Criar uma tag inédita.
- [ ] Elaborar as notas da versão.
- [ ] Publicar o APK.
- [ ] Baixar o artefato publicado.
- [ ] Confirmar a integridade do download.
- [ ] Preservar as evidências.

## 21. Limitações e evolução

O processo de distribuição da primeira versão foi executado manualmente, com verificações controladas.

São recomendadas para versões futuras:

- Automação dos builds.
- Integração contínua.
- Publicação automatizada mediante aprovação.
- Gestão protegida dos materiais de assinatura.
- Investigação da otimização Release.
- Homologação em versões adicionais do Android.
- Validação em dispositivos com páginas de memória de 16 KiB.
- Ampliação dos testes automatizados.

## 22. Conclusão

A versão 1.0.0 do TaskIO foi distribuída após integração, homologação, assinatura digital e verificação de integridade.

A correspondência entre o código homologado e a versão oficial foi confirmada pelo Git.

A integridade do artefato disponibilizado foi comprovada mediante download e comparação do hash SHA-256.

O processo estabelece uma referência para futuras distribuições do aplicativo.

---

Responsável pela preparação e validação da distribuição: Raudinei Santos.

HackSprint — Dezembro de 2026.

[Relatório de qualidade](QUALITY_ASSURANCE.md)

[Registro de defeitos](BUG_REPORT.md)

[Documentação de arquitetura](ARCHITECTURE.md)

[Retornar ao README](../README.md)

---

## Atualização corretiva v1.0.1

A segunda distribuição foi preparada preservando a identidade e o certificado digital da primeira versão.

| Propriedade | v1.0.0 | v1.0.1 |
| --- | --- | --- |
| Version Name | 1.0 | 1.0.1 |
| Version Code | 1 | 2 |
| Application ID | com.example.taskio_app | Inalterado |
| Minimum SDK | 24 | 24 |
| Target SDK | 37 | 37 |
| Certificado | TaskIO | Mesmo certificado |
| Otimização Release | Desabilitada | Desabilitada |

### Artefato homologado

- Arquivo: TaskIO-v1.0.1-release.apk.
- Tamanho: 19.736.125 bytes.
- Assinatura: APK Signature Scheme v2 e v3.
- SHA-256: `5FEE1F0A8045018A762362D0865ED8D9B5A9AB7F846FB9CB12C012548AD5F157`.

### Certificado

Fingerprint SHA-256:

`3CAC21C13CFB72E31D0EBB2541754521B854062614FB2F1FBDCD64527C41396C`

### Validação da atualização

O APK foi instalado sobre a versão anterior utilizando adb install -r, sem desinstalação ou limpeza dos dados.

Foram confirmados:

- Novo versionamento interno.
- Inicialização bem-sucedida.
- Preservação dos dados existentes.
- Ausência de novos registros de crash ao final dos testes.
- Integridade do artefato após a homologação.

A versão anterior e sua tag devem permanecer preservadas.

---

## Distribuição v1.0.2

| Propriedade | Valor |
| --- | --- |
| Version Code | 3 |
| Version Name | 1.0.2 |
| Application ID | com.example.taskio_app |
| Minimum SDK | 24 |
| Target SDK | 37 |
| Certificado | Original preservado |
| Assinatura | APK Signature Scheme v2/v3 |
| Otimização Release | Desabilitada |
| APK | TaskIO-v1.0.2-release.apk |
| Tamanho | 19.736.125 bytes |

SHA-256:

`4E540F329DA9DBD5AEA24B0C1E23DD24D936D0994EF8DEF9DBF6BE7B5DF975F4`

A atualização sobre a v1.0.1 foi aprovada em 20/20 verificações Release.

O artefato foi compilado a partir do merge 5c26f0c, com a alteração de versionamento posteriormente registrada no commit de distribuição.

As versões anteriores permanecem preservadas.
