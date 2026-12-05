package br.edu.sentinela;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Verifies broad routing without a live model or production database. */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:chat-routing;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "sentinela.encryption-key=test-only-encryption-key-not-for-production",
    "sentinela.require-mfa=false"
})
class ChatRoutingTest {
  @Autowired Store store;
  @Autowired AnalysisController analysis;

  @Test
  void sendsUnlistedCybersecurityQuestionsAndFollowUpsToGroq() {
    String userId = UUID.randomUUID().toString();
    store.jdbc().update("INSERT INTO app_users(id,name,email,password_hash,role,created_at)"
            + " VALUES(?,?,?,?,?,?)", userId, "Teste", userId + "@example.org", "test", "USER",
        System.currentTimeMillis());
    var viewer = new SessionFilter.Viewer(userId, "Teste", userId + "@example.org",
        "USER", UUID.randomUUID().toString(), false);
    AtomicInteger modelCalls = new AtomicInteger();
    ChatController chat = new ChatController(store, analysis, "", "", "test-key", "test-model") {
      @Override
      GroqReply askGroq(String ignoredUser, String question, Map<String, Object> ignoredAnalysis) {
        modelCalls.incrementAndGet();
        if (question.toLowerCase(java.util.Locale.ROOT).contains("palmeiras"))
          return new GroqReply(true,
              "Essa pergunta está fora do meu escopo. Posso conversar sobre cibersegurança e o Sentinela.");
        return new GroqReply(false, "É um tema de cibersegurança; posso explicar o conceito.");
      }
    };
    for (String question : new String[] {
        "O que é um ataque em ambiente controlado?",
        "Explica defesa em profundidade sem jargão",
        "Como isso ajuda uma empresa?"
    }) {
      var response = (Map<?, ?>) chat.ask(viewer, new ChatController.Ask(question, null));
      assertEquals("GROQ", response.get("mode"));
      assertTrue(response.get("answer").toString().contains("cibersegurança"));
    }
    var refused = (Map<?, ?>) chat.ask(viewer,
        new ChatController.Ask("O Palmeiras tem Mundial?", null));
    assertEquals("REFUSED", refused.get("mode"));
    assertTrue(refused.get("answer").toString().contains("fora do meu escopo"));
    assertEquals(4, modelCalls.get());
  }
}
