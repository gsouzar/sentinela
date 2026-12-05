# Sentinela — projeto nativo Java para Android Studio

Abra esta pasta pelo botão **Open** do Android Studio: nela estão `settings.gradle`, `build.gradle` e `gradlew.bat`. Não importe o APK como projeto.

1. Instale Android SDK 35 e aceite o Gradle Sync; use JDK 17/21 compatível com AGP 8.9.3.
2. Inicie a API Java do projeto completo no computador, na porta 8080.
3. Crie um emulador API 35 e execute o módulo `app` pelo botão Run. O debug padrão acessa `http://10.0.2.2:8080/api/v1`.
4. Cadastre/entre na conta; USER pode ativar 2FA em Sua segurança. ADMIN exige o fator; REQUIRE_MFA=true o exige de todos.
5. Em **Conta**, escolha um avatar pela galeria ou tire uma foto. O app copia uma miniatura para armazenamento privado e não pede permissão ampla para fotos/câmera; o seletor do Android concede apenas o item escolhido.
6. Em **Histórico**, resultados recebidos da API são guardados localmente em SQLite (até 100 itens) para consulta no aparelho. A cópia local e o avatar são removidos ao sair ou voltar à tela de autenticação, para não aparecerem em outra conta. Excluir uma análise pelo app também a remove da cópia local; exclusões feitas em outro dispositivo não são sincronizadas automaticamente.

Para aparelho USB, execute `adb reverse tcp:8080 tcp:8080` e gere com `gradlew.bat assembleDebug -PapiBase=http://127.0.0.1:8080/api/v1`. Instale o APK em `app/build/outputs/apk/debug`. O APK padrão do pacote usa IP do emulador.

Release exige endpoint HTTPS e assinatura configurada no Studio: `gradlew.bat assembleRelease -PapiBase=https://api.seu-dominio.example/api/v1`. Nunca versionar keystore ou senha. HTTP é bloqueado no release. Sessões são criptografadas com Android Keystore, backup/transferência são excluídos e capturas da janela são bloqueadas.

O layout centraliza o conteúdo em telas largas (600 dp ou mais) e mantém rolagem em telas compactas. Verifique o emulador de tablet e um telefone durante a apresentação. Recurso de hardware: câmera do aparelho para capturar avatar; a galeria também pode ser usada. A câmera é opcional e o app funciona em dispositivos sem ela. Não há acesso a contatos, SMS ou número telefônico.

Persistência remota do histórico continua na API PostgreSQL; SQLite mantém apenas cópia local dos 100 resultados mais recentes consultados. Sessões continuam criptografadas com Android Keystore. O app depende da API Java do projeto completo. Após alterações, valide com `gradlew.bat assembleDebug lintDebug` e execute no emulador/celular e tablet; nenhum teste de dispositivo é declarado apenas pelo build. Veja COMO-RODAR.md fornecido junto ao ZIP para detalhes.
