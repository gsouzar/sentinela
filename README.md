# Sentinela

Projeto acadêmico de análise de links e acompanhamento de sites cadastrados. O site é feito em Next.js; a API, em Java 21 com Spring Boot; e o aplicativo Android, em Java nativo. O site e o app usam a mesma API. A análise produz indicadores e pontuação por critérios; ela não garante que um endereço seja seguro nem prova que houve ataque.

Este repositório contém o código necessário para executar **site, API e Android**, além dos testes e arquivos de implantação. Não contém banco de produção, senhas, chaves, contas prontas ou APK compilado.

## O que abrir

| Parte | Pasta/arquivo | Função |
| --- | --- | --- |
| Site | `apps/web` | Interface do cliente, administração, análises, dashboard, segurança e assistente |
| API | `services/api` | Login, 2FA, banco, análise de URL, monitoramento e conversa |
| Android | `apps/android` | App nativo importável no Android Studio |
| Início local | `1-INICIAR-API.cmd` e `2-INICIAR-WEB.cmd` | Executam API e site no Windows |
| Docker | `compose.yaml` e `.env.example` | Alternativa local com PostgreSQL |

## 1. Rodar o site no Windows

**Instale antes:** JDK 21, Node.js 24 LTS e acesso à internet na primeira execução. Confira no PowerShell: `java -version`, `node --version` e `npm --version`. Para o JDK, `JAVA_HOME` deve apontar para a pasta da versão 21. Se receber o projeto em ZIP, extraia tudo para uma pasta gravável, como `C:\Projetos\sentinela`; não execute diretamente dentro do ZIP.

1. Na raiz do projeto, abra `1-INICIAR-API.cmd`. Ele cria uma chave local em `.runtime/encryption.key`, compila o JAR com Maven Wrapper quando ainda não existe e inicia a API na porta 8080. Espere a mensagem de que o Spring iniciou; deixe a janela aberta.
2. Abra `2-INICIAR-WEB.cmd`. Na primeira execução, ele instala as dependências com `npm ci`, compila o Next.js e inicia o site na porta 3000. Deixe a segunda janela aberta.
3. No navegador, abra **http://localhost:3000**. Escolha **Criar conta**. A senha deve ter pelo menos 8 caracteres. O cadastro público cria uma conta de usuário comum.
4. Entre e teste **Analisar link** com `https://example.org`. Veja o resultado em **Histórico** e **Visão geral**. Em **Meus sites**, o acompanhamento de um domínio próprio requer confirmação de propriedade por DNS.
5. Em **Minha segurança**, é possível configurar o segundo fator com um aplicativo autenticador. Ler o QR code cadastra o segredo no aplicativo; conclua a ativação informando o código no Sentinela. Guarde os códigos de recuperação.
6. Para encerrar, pressione Ctrl+C em cada janela.

O script da API habilita `DEMO_MODE=true` para o exemplo sintético `banc0-seguranca-login.test`. Ele é identificado como demonstração, não como prova de ameaça real. Sem configuração de PostgreSQL, a API usa H2 persistente em `services/api/data/`. Preserve **essa pasta e `.runtime/encryption.key` juntos** enquanto houver contas com 2FA; perder a chave impede verificar os códigos dessas contas. Esses arquivos são ignorados pelo Git.

**Administração:** não existe senha fixa de ADMIN. Em um banco local novo, quem precisar demonstrar a central administrativa deve definir `ADMIN_EMAIL` e `ADMIN_PASSWORD` (mínimo 16 caracteres) como variáveis de ambiente **antes do primeiro início da API**. O bootstrap não promove um email já cadastrado. Após criar a conta, retire a senha do ambiente e configure o 2FA. Para testar o fluxo comum, não é preciso criar ADMIN.

## 2. Rodar o aplicativo Android

1. Instale o Android Studio e, no SDK Manager, o **Android SDK Platform 35** e as ferramentas de compilação solicitadas. Use o JDK do Android Studio ou JDK 21 compatível.
2. Na tela inicial do Android Studio, clique **Open** e selecione a pasta **`apps/android`** (a que contém `settings.gradle` e `gradlew.bat`). Espere o Gradle Sync.
3. Inicie a API local pelo passo 1. No Device Manager, crie e ligue um emulador de celular com API 35. Selecione o módulo **app** e clique **Run ▶**.
4. O debug padrão chama `http://10.0.2.2:8080/api/v1`; `10.0.2.2` é o endereço do computador visto pelo emulador. Use a mesma conta local criada no site. Teste login, análise, histórico, perfil e avatar. O app usa a câmera para tirar a foto do avatar e SQLite para manter uma cópia local do histórico.
5. Para mostrar a adaptação de layout, execute também em um emulador de tablet. A compilação sozinha não substitui esse teste visual.

**Celular físico por USB:** habilite depuração USB, conecte e autorize o aparelho; depois, na pasta `apps/android`, execute:

```powershell
adb reverse tcp:8080 tcp:8080
.\gradlew.bat assembleDebug -PapiBase=http://127.0.0.1:8080/api/v1
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

O `adb` vem das Platform Tools do Android SDK. Repita `adb reverse` após reconectar o aparelho. Para um APK de release, informe uma URL pública HTTPS com `-PapiBase=https://sua-api.example/api/v1` e configure assinatura própria; não publique keystore ou senha.

## 3. Assistente, recuperação e fontes externas

O assistente do site faz perguntas sobre cibersegurança e pode analisar links. A API Java calcula a pontuação; quando configurada, a Groq gera explicações. Para ativar a conversa por IA, defina `GROQ_API_KEY` e `GROQ_MODEL` **na API** antes de iniciá-la. Escolha um modelo disponível na sua conta Groq. Sem essas variáveis, o site e a análise ainda podem funcionar, mas a conversa usa respostas locais ou informa indisponibilidade. Nunca coloque a chave em `NEXT_PUBLIC_*` nem no GitHub.

A recuperação de senha por email depende de `BREVO_API_KEY` e `BREVO_SENDER_EMAIL` válidos na API. As fontes de reputação são opcionais: `GOOGLE_SAFE_BROWSING_KEY` e `URLHAUS_KEY`. Sem elas, o resultado deve indicar cobertura parcial. O segundo fator de uma conta não é recuperado pelo email de redefinição de senha.

**Importante:** os scripts `.cmd` herdam variáveis de ambiente do terminal que os inicia; eles não leem `.env` automaticamente. `.env.example` é modelo para o Docker Compose. As contas e análises criadas localmente não aparecem automaticamente na instalação publicada, que usa outro banco.

## 4. Alternativa com Docker Compose

Instale Docker Desktop, copie `.env.example` para `.env`, preencha `POSTGRES_PASSWORD` e uma `ENCRYPTION_KEY` aleatória e persistente de pelo menos 32 caracteres. Opcionalmente, preencha as chaves das integrações. Na raiz, execute:

```powershell
docker compose up --build
```

Abra **http://localhost:3000**. O Compose sobe PostgreSQL, API e site; expõe apenas o site no computador. Para testar o Android no emulador contra uma API local na porta 8080, use o caminho com `1-INICIAR-API.cmd`, pois o Compose não publica essa porta no host. Não rode os dois caminhos ao mesmo tempo na porta 3000.

## 5. Verificar o código

```powershell
cd services/api
.\mvnw.cmd test
cd ..\..\apps\web
npm ci
npm test
npm run build
cd ..\android
.\gradlew.bat assembleDebug lintDebug
```

Os testes Java usam banco isolado. Não aponte testes para o PostgreSQL de produção. O GitHub Actions executa as três verificações em `.github/workflows/ci.yml`.

## Problemas comuns

| Sintoma | Conferência |
| --- | --- |
| O site abre, mas login/análise falha | Veja se a janela da API terminou de iniciar e se a porta 8080 está livre. |
| Primeiro início demora | Maven, npm e Gradle baixam dependências na primeira vez; mantenha a internet ligada. |
| Android mostra falha em `10.0.2.2:8080` | Inicie a API local. Esse IP funciona no emulador; para aparelho físico use `adb reverse` e o build indicado acima. |
| Código 2FA é recusado | Ative data/hora automáticas no autenticador e use um código ainda não consumido. |
| Uma conta da produção não entra no projeto local | O H2 local e o banco publicado são instalações independentes. Crie uma conta local. |
| Porta 3000 ou 8080 ocupada | Encerre a instância anterior com Ctrl+C antes de reiniciar. |

**Limites:** monitoramento é por amostragem e exige confirmação do domínio; eventos reais dependem de integração do site do cliente. O score é uma avaliação por evidências, não uma garantia de segurança.
