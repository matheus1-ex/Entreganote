<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_entreganote_round.webp" alt="Logomarca_do_Entreganote" width="192"/>

  # Entreganote

  **Aplicativo Android nativo para gerenciamento rápido de rotina, disponibilidade e status de entregas.**

  ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
  ![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
  ![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
  ![SQLite](https://img.shields.io/badge/Room%20%2F%20SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
  ![Material Design 3](https://img.shields.io/badge/Material%20Design%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white)
</div>

---

## Sobre o Projeto

O **Entreganote** foi desenvolvido para simplificar a rotina diária de quem trabalha nas ruas realizando entregas. Com interface moderna e persistência local no próprio aparelho, o entregador consegue acessar sua conta com um código de 6 dígitos, cadastrar seus dados e atualizar sua disponibilidade e status de pedidos mesmo sem conexão constante com a internet.

---

## Funcionalidades Principais

* **Acesso Rápido (`LoginActivity`):** entrada direta utilizando o código identificador único de 6 dígitos do entregador.
* **Cadastro Simples (`CadastroActivity`):** registro de nome, telefone, observação, tipo de veículo e disponibilidade inicial, gerando automaticamente o ID de 6 dígitos e redirecionando ao painel.
* **Painel Operacional (`MainActivity`):** saudação dinâmica conforme o horário do dia, visualização do status atual do pedido, disponibilidade em tempo real, avisos e menu lateral (`ModalNavigationDrawer`) com os dados do perfil.
* **Persistência Offline (Room + SQLite):** armazenamento seguro e assíncrono no dispositivo (`AppDatabase`, `EntregadorEntity`, `EntregadorDao` e `Converters`), mantendo os registros salvos ao fechar ou reiniciar o aplicativo.

---

## Tecnologias Utilizadas

| Tecnologia | Finalidade no Projeto |
| :--- | :--- |
| **Kotlin** | Linguagem principal de desenvolvimento Android |
| **Jetpack Compose** | Construção declarativa das interfaces e componentes visuais |
| **Material Design 3** | Padrões de layout, navegação lateral, cartões e tipografia |
| **Room & SQLite** | Banco de dados relacional local e persistência offline |
| **Android Studio** | Ambiente de desenvolvimento, depuração e geração de build |

---

## Como Instalar e Executar o `.apk` no Celular

Para testar o aplicativo diretamente em um dispositivo Android sem precisar compilar o código:

1. **Baixe o arquivo `.apk`:** faça o download do arquivo de instalação disponibilizado pelo link do projeto: https://www.mediafire.com/file/bsoznrmo60vvsj0/app-debug.apk/file 
2. **Localize o arquivo:** abra o aplicativo **Meus Arquivos** (ou **Downloads**) no seu celular Android e toque no arquivo `.apk` baixado.
3. **Conclua a instalação:** toque em **Instalar** e aguarde a finalização.
4. **Abra o aplicativo:** toque em **Abrir** (ou localize o ícone **Entreganote** na tela inicial), crie um cadastro para gerar seu código de 6 dígitos e acesse o painel.

### ⚠️ Aviso de Segurança / Bloqueio do Google Play Protect

Como este aplicativo está em fase de testes e é instalado diretamente via `.apk` (fora da Google Play Store), o Android pode exibir um alerta de segurança. Isso é um comportamento padrão do sistema para aplicativos independentes:

* **Se aparecer "App bloqueado pelo Play Protect":**
  1. Na própria janela do aviso, toque em **Mais detalhes** (ou na setinha para baixo).
  2. Toque em **Instalar mesmo assim** e confirme com a senha ou digital do celular, se solicitado.
* **Se aparecer "Por segurança, seu smartphone não tem permissão para instalar apps desconhecidos":**
  1. Toque em **Configurações** direto na mensagem de aviso.
  2. Ative a chave **Permitir desta fonte** (para o navegador ou gerenciador de arquivos usado para abrir o `.apk`).
  3. Volte uma tela e toque em **Instalar**.

---

## Como Rodar o Projeto no Android Studio (Desenvolvimento)

```bash
# 1. Clone este repositório
git clone https://github.com/seu-usuario/Entreganote.git

# 2. Abra a pasta do projeto no Android Studio
# 3. Aguarde a sincronização do Gradle (Gradle Sync)
# 4. Conecte um celular Android (via USB ou Depuração sem fio) ou inicie um Emulador
# 5. Clique em Run (Shift + F10)
```

---

## Estrutura Básica do Código

```text
app/src/main/
├── java/.../
│   ├── LoginActivity.kt        # Tela inicial de autenticação por ID de 6 dígitos
│   ├── CadastroActivity.kt     # Tela de registro e geração de ID único
│   ├── MainActivity.kt         # Painel principal, status e menu lateral
│   └── data/                   # Entidades, DAO, Converters e AppDatabase (Room)
└── res/
    ├── drawable/               # Logomarca e recursos visuais
    ├── mipmap-*/               # Ícones adaptativos do aplicativo
    └── values/                 # strings.xml e temas do aplicativo
```
