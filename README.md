# 📋 Lista de Faltas

Aplicativo Android simples para **registrar e analisar as faltas** de participantes em reuniões recorrentes.

Diferente de uma lista de presença tradicional, aqui você marca **apenas quem faltou**. Depois, o app mostra quem tem faltas recorrentes, com percentual, sequência de ausências e as datas de cada falta.

![Android 11+](https://img.shields.io/badge/Android-11%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

---

## ✨ Funcionalidades

- **Participantes (CRUD):** cadastrar, editar e excluir. É possível marcar um participante como *inativo*: ele deixa de aparecer na lista de lançamento, mas o histórico é mantido.
- **Lançamento por calendário:** escolha a data da reunião e marque somente quem faltou.
  - Os dias com reunião lançada ficam **destacados em verde** no calendário.
  - O calendário funciona como uma **gaveta**: toque ou arraste o cabeçalho para recolhê-lo e liberar espaço na tela.
  - É possível reabrir uma data, corrigir as faltas ou excluir a lista.
- **Análise de faltas recorrentes:**
  - Períodos de **30, 60 ou 90 dias**.
  - Ranking por quantidade de faltas, com o percentual em relação às reuniões lançadas.
  - Contagem de **faltas seguidas** nas últimas reuniões.
  - Selo de **recorrente** para quem atinge os critérios definidos.
  - Toque no cartão para ver **as datas das reuniões em que a pessoa faltou**.
- **Backup e restauração:** exporte todos os dados para um arquivo `.json` e importe-o depois (por exemplo, ao trocar de celular).
- **100% local e privado:** sem login, sem internet, sem servidor e sem permissões especiais. Os dados ficam no aparelho.

## 📱 Telas

| Lançar faltas | Participantes | Análise | Backup |
|:---:|:---:|:---:|:---:|
| ![Lançar faltas](docs/screenshots/lancar-faltas.png) | ![Participantes](docs/screenshots/participantes.png) | ![Análise](docs/screenshots/analise.png) | ![Backup](docs/screenshots/backup.png) |

> As imagens ficam na pasta `docs/screenshots/`.

## 🧰 Tecnologias

| Item | Versão / Tecnologia |
|---|---|
| Linguagem | Kotlin 2.0.20 |
| Interface | Jetpack Compose + Material 3 (Compose BOM 2024.09.00) |
| Banco de dados | Room 2.6.1 (SQLite local) + KSP |
| Arquitetura | ViewModel + StateFlow |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.9 |
| JDK | 17 |
| Android mínimo | 11 (API 30) |
| Android alvo | 14 (API 34) |

## 🗂️ Estrutura do projeto

```
app/src/main/java/com/example/faltas/
├── MainActivity.kt              # Tela principal com a barra de navegação
├── data/
│   ├── Entidades.kt             # Tabelas: Participante, Reuniao, Falta
│   ├── Daos.kt                  # Consultas ao banco
│   ├── AppDatabase.kt           # Configuração do Room
│   └── Backup.kt                # Exportação e importação (JSON)
└── ui/
    ├── FaltasViewModel.kt       # Lógica do app e cálculo da análise
    ├── CalendarioScreen.kt      # Calendário em gaveta e lançamento de faltas
    ├── ParticipantesScreen.kt   # CRUD de participantes
    ├── AnaliseScreen.kt         # Análise de faltas recorrentes
    └── BackupScreen.kt          # Exportar e importar backup
```

### Modelo de dados

- **Participante** → `id`, `nome`, `ativo`
- **Reuniao** → `id`, `data` (dia em formato *epoch day*, único por dia)
- **Falta** → `id`, `reuniaoId`, `participanteId`

O app guarda **apenas as faltas**. Uma reunião é considerada realizada quando a lista daquele dia é salva, mesmo sem nenhuma falta. É isso que torna o percentual correto.

## 🚀 Como compilar

### Pré-requisitos

- [Android Studio](https://developer.android.com/studio) (versão recente)
- JDK 17 (já incluído no Android Studio)
- SDK do Android 34 (o Android Studio oferece a instalação automaticamente)

### Passo a passo

1. Clone o repositório:

   ```bash
   git clone https://github.com/SEU_USUARIO/SEU_REPOSITORIO.git](https://github.com/brunovcunha/gerencia_presencas.git
   ```

2. No Android Studio, escolha **File → Open** e selecione a pasta do projeto.
3. Aguarde a sincronização do Gradle (**Sync**). Aceite a instalação de componentes do SDK, se solicitado.
4. Para rodar no emulador ou em um celular conectado, clique em ▶ **Run**.

### Gerar o APK

**Versão de testes (debug):**

**Build → Build Bundle(s) / APK(s) → Build APK(s)**

O arquivo é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

**Versão assinada (release):**

**Build → Generate Signed Bundle / APK → APK**, e siga o assistente para criar ou escolher sua chave de assinatura. **Guarde sua chave em local seguro e não a envie ao repositório.**

### Instalar o APK no celular

1. Copie o `.apk` para o aparelho.
2. Abra o arquivo e permita a instalação de fontes desconhecidas, se solicitado.

## 📖 Como usar

1. **Participantes:** cadastre as pessoas que participam das reuniões.
2. **Lançar faltas:** escolha a data no calendário, marque quem faltou e toque em **Salvar lista**.
3. **Análise:** escolha o período e veja quem tem faltas recorrentes. Toque em um cartão para ver as datas das faltas.
4. **Backup:** exporte um arquivo de tempos em tempos e guarde-o fora do celular.

### Critérios de "falta recorrente"

Uma pessoa é marcada como recorrente quando tem:

- **3 ou mais faltas** no período, **ou**
- **2 ou mais faltas seguidas** nas últimas reuniões lançadas.

Para ajustar esses valores, edite as constantes no topo de `ui/FaltasViewModel.kt`:

```kotlin
const val LIMITE_FALTAS = 3
const val LIMITE_SEQUENCIA = 2
```

## 💾 Formato do backup

O backup é um arquivo JSON legível, compatível entre aparelhos:

```json
{
  "app": "faltas",
  "versao": 1,
  "exportadoEm": "2026-12-07T10:30:00",
  "participantes": [
    { "id": 1, "nome": "Maria", "ativo": true }
  ],
  "reunioes": [
    { "id": 1, "data": 20794 }
  ],
  "faltas": [
    { "id": 1, "reuniaoId": 1, "participanteId": 1 }
  ]
}
```

- `data` é o número de dias desde 01/01/1970.
- **Importar um backup substitui todos os dados atuais.** O arquivo é validado antes e, se algo falhar, nada é alterado.

## 🔒 Privacidade

- Nenhum dado sai do aparelho, e o app não usa internet.
- O arquivo de backup contém os **nomes dos participantes**. Armazene e compartilhe esse arquivo com cuidado, de acordo com a legislação de proteção de dados aplicável (como a LGPD).

## 🤝 Como contribuir

Contribuições são bem-vindas!

1. Faça um *fork* do projeto.
2. Crie uma branch para sua alteração: `git checkout -b minha-melhoria`
3. Faça o *commit*: `git commit -m "Descreve a melhoria"`
4. Envie para o seu fork: `git push origin minha-melhoria`
5. Abra um *Pull Request*.

Também é possível abrir uma *issue* para relatar erros ou sugerir melhorias.

### Ideias para contribuir

- Exportar a análise em CSV ou PDF
- Filtro de período personalizado na análise
- Lembrete nos dias de reunião
- Backup automático
- Traduções para outros idiomas

## ⚙️ Usando em outro projeto ou publicando na Play Store

O identificador do app é `com.example.faltas`. Se você for publicar sua própria versão, altere o `applicationId` e o `namespace` em `app/build.gradle.kts` e renomeie o pacote das classes para um identificador único seu.

## 📄 Licença

Distribuído sob a licença **MIT**. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
