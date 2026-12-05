# Sentinela — roteiro do vídeo da aplicação web (até 4 minutos)

**Destinatários:** integrantes que vão gravar pela primeira vez. **Duração alvo:** 3min30s a 3min40s, com margem para o limite de 4 minutos. **Atualizado em:** 03/12/2026. **Endereço:** https://sentinela-woad.vercel.app/

Este vídeo mostra a **área do cliente**. Cadastro público cria uma conta `USER`; não libera a central administrativa. A gravação não exige Android Studio, Colab, Telegram ou acesso ao banco. O site e a API precisam estar disponíveis no momento da gravação.

## 1. O que preparar antes de apertar “Gravar”

1. Abra o endereço acima em um navegador atualizado, no computador, com internet. Confira que a página de entrada aparece e que um login de teste funciona. Um `200` na página inicial sozinho não confirma a API ou o banco.
2. Escolha **uma** pessoa da equipe para operar o mouse e **uma** para narrar. Faça um ensaio cronometrado. Grave a janela do navegador em 1080p, com zoom de 100% e notificações pessoais desativadas.
3. Separe um **e-mail da própria equipe** ao qual o operador tenha acesso e uma senha **nova, exclusiva, com pelo menos 8 caracteres**. Crie a conta `USER` antes do ensaio ou no próprio vídeo. Não use a conta administrativa nem compartilhe senha, códigos de recuperação ou QR de 2FA com os gravadores.
4. Se usar uma conta já existente com 2FA, o dono da conta deve estar presente com seu autenticador. Para uma conta nova, o segundo fator é opcional; mostre a tela de configuração sem exibir o QR, o segredo ou os códigos na gravação.
5. Deixe copiado o link de demonstração **`http://example.org/login`**. Ele serve para mostrar os indicadores; o Sentinela **não abre** a URL na análise pontual. Prepare a pergunta **“O que é phishing e por que devo desconfiar de links de login?”**. Não use URLs maliciosas ativas ou dados pessoais de clientes.
6. **Monitoramento:** para mostrar gráficos de um site, é necessário que a equipe controle um domínio, tenha cadastrado esse domínio **na mesma conta** e tenha confirmado o registro TXT no DNS antes da gravação. Isso pode levar tempo; nunca dependa de fazer a prova DNS durante os quatro minutos. Se não houver domínio próprio confirmado, mostre a tela “Meus sites”, clique em “Adicionar site”, explique os campos e **não salve um domínio de terceiros**. Não invente ataques ou medições.
7. Feche abas e extensões com informações pessoais. Deixe à mão este roteiro e faça uma gravação de teste completa. Se a primeira requisição demorar, espere a API responder antes de iniciar o vídeo definitivo.

## 2. Sequência de gravação e fala sugerida

| Tempo | O que fazer na tela | O que dizer (pode adaptar à voz da equipe) |
|---|---|---|
| **0:00–0:15** | Mostrar a página inicial e o endereço do Sentinela. | “Este é o Sentinela, nosso projeto de apoio à segurança digital. Ele analisa sinais de risco em links e permite acompanhar sites que pertencem ao cliente.” |
| **0:15–0:45** | Abrir **Criar conta**, preencher nome, e-mail da equipe e senha preparada; entrar. Se a conta já existir, usar **Entrar**. Oculte o preenchimento da senha na edição. | “Um cliente cria sua própria conta. O cadastro comum dá acesso apenas à área de usuário; a administração é separada. Quem já tem conta entra com e-mail, senha e, se ativou, o código do autenticador.” |
| **0:45–1:20** | No menu, abrir **Analisar link**. Colar `http://example.org/login`, clicar **Analisar link** e mostrar score, nível de risco e indicadores. | “Aqui o usuário envia uma URL. O motor Java valida o endereço e aplica regras explícitas. O resultado mostra a pontuação e os motivos encontrados. O endereço enviado não é aberto, e a pontuação não é uma garantia de segurança.” |
| **1:20–1:45** | Mostrar **Histórico** e **Visão geral**; abrir a análise gravada, se necessário. | “Cada análise fica no histórico da própria conta. A visão geral resume os resultados, e podemos voltar aos detalhes para entender cada indicador.” |
| **1:45–2:20** | Na página do resultado, clicar **Entender com o assistente**, ou abrir **Assistente**. Perguntar: “O que é phishing e por que devo desconfiar de links de login?”. Esperar a resposta. | “O assistente responde dúvidas de cibersegurança e pode explicar a análise. A pontuação é calculada pelo motor Java, sem depender da resposta do assistente. Perguntas fora do tema devem ser recusadas.” |
| **2:20–3:00** | Abrir **Meus sites**. **Com domínio próprio já confirmado:** abrir o painel e apontar disponibilidade por amostragem, certificado, achados e eventos. **Sem domínio confirmado:** abrir **Adicionar site**, mostrar nome e URL e explicar a prova DNS, sem salvar domínio alheio. | “Para acompanhar um site próprio, o cliente cadastra a URL e confirma o domínio pelo DNS. Depois, o painel mostra verificações externas e, se houver integração, eventos enviados pelo sistema do cliente. Esses dados não comprovam automaticamente um ataque.” |
| **3:00–3:30** | Abrir **Minha segurança**. Mostrar apenas os títulos de 2FA, troca de senha e sessões; não abrir QR ou códigos. | “Na conta, a pessoa pode configurar autenticação em dois fatores por aplicativo, trocar a senha e revisar sessões. As regras de acesso são aplicadas pela API.” |
| **3:30–3:40** | Voltar à visão geral ou à logo e encerrar. | “O Sentinela reúne análise, histórico, conversa e monitoramento com limites claros. Ele apoia a decisão do usuário, sem prometer proteção absoluta.” |

**Duração total prevista: 3min40s.** Fale em ritmo natural, corte esperas de carregamento na edição e mantenha visível o resultado real. Não acelere a fala para caber no tempo.

## 3. Se algo não aparecer

- **Cadastro não conclui:** confirme que a API terminou de iniciar; não clique várias vezes nem crie contas repetidas. Use uma conta de demonstração previamente testada.
- **Assistente indisponível:** grave apenas após conferir a resposta no ensaio. Não substitua por uma resposta escrita à mão nem afirme que Groq respondeu sem observar o resultado.
- **Sem domínio confirmado:** use a variante “Adicionar site”. O formulário por si só não produz métricas.
- **Sem amostras ou eventos:** mostre a indicação de ausência de dados e diga que o monitoramento depende de domínio confirmado, API ativa e tempo para novas coletas. Não chame evento simulado de ataque real.
- **Querem mostrar o ADMIN:** isso requer uma conta administrativa já provisionada e com MFA. O cadastro público não cria ADMIN. A demonstração da central administrativa deve ser uma gravação separada ou substituir um trecho, com o titular da conta presente e sem expor credenciais ou informações privadas.

## 4. Conferência antes de enviar o vídeo

- Duração **menor que 4:00**; áudio compreensível, texto legível e tela inteira sem notificações.
- Mostra uma entrada real de dados: cadastro/login, envio de URL e pergunta ao assistente.
- Distingue análise pontual de monitoramento de domínio próprio; não promete “site 100% seguro”.
- Não exibe senha, e-mail pessoal de terceiros, QR TOTP, códigos de recuperação, chaves de API ou dados reais de clientes.
- Nomeie o arquivo, por exemplo, `Sentinela_Demonstracao_Web_Equipe.mp4` e confira se ele abre antes de compartilhar.

**Referências internas:** [guia do usuário](GUIA-DO-USUARIO.md), [monitoramento](MONITORAMENTO.md), [2FA](QR-CODE-2FA.md), [contexto técnico](CONTEXTO-COMPLETO.md).
