package br.edu.sentinela;

import jakarta.annotation.PreDestroy;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth/recovery")
public class PasswordRecovery {
  private static final URI BREVO = URI.create("https://api.brevo.com/v3/smtp/email");
  private final Store store;
  private final Crypto crypto;
  private final PasswordEncoder passwords;
  private final String origin, key, sender;
  private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
  private final ExecutorService mail = new ThreadPoolExecutor(
      1, 1, 0L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(32));

  PasswordRecovery(Store store, Crypto crypto, PasswordEncoder passwords,
      @Value("${WEB_ORIGIN:http://localhost:3000}") String origin,
      @Value("${BREVO_API_KEY:}") String key,
      @Value("${BREVO_SENDER_EMAIL:}") String sender) {
    this.store = store;
    this.crypto = crypto;
    this.passwords = passwords;
    this.origin = origin.replaceAll("/+$", "");
    this.key = key;
    this.sender = sender;
  }

  @PreDestroy
  void shutdown() { mail.shutdownNow(); }

  public record RequestReset(@NotBlank @Email @Size(max = 254) String email) {}
  public record Reset(@NotBlank @Size(max = 128) String token,
      @NotNull @Size(min = 8, max = 128) String password) {}

  @PostMapping("/request")
  Map<String, Boolean> request(@Valid @RequestBody RequestReset body, HttpServletRequest request) {
    String email = body.email().trim().toLowerCase(Locale.ROOT);
    store.limit("recovery-ip:" + request.getRemoteAddr(), 15, 900);
    store.limit("recovery-email:" + Crypto.hash(email), 3, 900);
    if (key.isBlank() || sender.isBlank() || !origin.startsWith("https://"))
      throw new ApiError(503, "A recuperação por e-mail está indisponível no momento.");
    try {
      mail.execute(() -> issue(email));
    } catch (RejectedExecutionException ignored) {
      throw new ApiError(503, "A recuperação por e-mail está indisponível no momento.");
    }
    return Map.of("ok", true);
  }

  private void issue(String email) {
    String hash = null;
    try {
      var user = store.one("SELECT id FROM app_users WHERE email=? AND role IN ('USER','ADMIN')", email);
      if (user == null) return;
      long now = System.currentTimeMillis();
      store.jdbc().update("DELETE FROM password_reset_tokens WHERE expires_at<=?", now);
      String token = crypto.token();
      hash = Crypto.hash(token);
      store.jdbc().update("INSERT INTO password_reset_tokens VALUES (?,?,?)",
          hash, user.get("id"), now + Duration.ofMinutes(15).toMillis());
      String link = origin + "/#recuperar=" + token;
      var message = Map.of("sender", Map.of("email", sender, "name", "Sentinela"),
          "to", java.util.List.of(Map.of("email", email)),
          "subject", "Redefinição de senha do Sentinela",
          "textContent", "Para redefinir sua senha, abra este link em até 15 minutos:\n" + link
              + "\n\nSe você não fez o pedido, ignore este e-mail.");
      var outgoing = HttpRequest.newBuilder(BREVO).timeout(Duration.ofSeconds(10))
          .header("api-key", key).header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(store.encode(message))).build();
      int status = http.send(outgoing, HttpResponse.BodyHandlers.discarding()).statusCode();
      if (status >= 200 && status < 300) return;
      org.slf4j.LoggerFactory.getLogger(getClass()).warn("Envio de recuperação recusado pelo Brevo: HTTP {}", status);
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
    } catch (Exception failure) {
      org.slf4j.LoggerFactory.getLogger(getClass()).warn("Falha no envio do e-mail de recuperação.");
    }
    if (hash != null) store.jdbc().update("DELETE FROM password_reset_tokens WHERE token_hash=?", hash);
  }

  @PostMapping("/reset")
  @Transactional
  Map<String, Boolean> reset(@Valid @RequestBody Reset body, HttpServletRequest request) {
    store.limit("reset-ip:" + request.getRemoteAddr(), 15, 900);
    String hash = Crypto.hash(body.token());
    var reset = store.one("SELECT user_id FROM password_reset_tokens WHERE token_hash=?", hash);
    if (reset == null) throw invalid();
    Object user = reset.get("user_id");
    if (store.one("SELECT id FROM app_users WHERE id=? AND role IN ('USER','ADMIN') FOR UPDATE", user) == null)
      throw invalid();
    int consumed = store.jdbc().update(
        "DELETE FROM password_reset_tokens WHERE token_hash=? AND user_id=? AND expires_at>?",
        hash, user, System.currentTimeMillis());
    if (consumed != 1) throw invalid();
    store.jdbc().update("UPDATE app_users SET password_hash=? WHERE id=?", passwords.encode(body.password()), user);
    store.jdbc().update("DELETE FROM password_reset_tokens WHERE user_id=?", user);
    store.jdbc().update("DELETE FROM sessions WHERE user_id=?", user);
    store.audit(user.toString(), "PASSWORD_RECOVERY", "Senha redefinida por e-mail");
    return Map.of("ok", true);
  }

  private ApiError invalid() { return new ApiError(400, "Link inválido ou expirado. Solicite outro link."); }
}
