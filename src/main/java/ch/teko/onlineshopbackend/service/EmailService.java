package ch.teko.onlineshopbackend.service;

import ch.teko.onlineshopbackend.config.properties.EmailProperties;
import ch.teko.onlineshopbackend.domain.Article;
import ch.teko.onlineshopbackend.domain.Order;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

@Service
@AllArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailProperties props;

    @Async
    public void sendOrderConfirmationHtml(String toEmail, String subject, String htmlBody) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, "UTF-8");
            helper.setFrom(props.getFrom());
            helper.setTo(toEmail != null ? toEmail : props.getTo());
            helper.setSubject(subject);
            helper.setText(htmlBody, true); // HTML
            mailSender.send(mime);
        } catch (Exception e) {
            log.error("HTML-E-Mail konnte nicht versendet werden: {}", e.getMessage());
        }
    }

    public String buildOrderHtml(Order order, double total) {
        var user = order.getUser();
        String customerName = esc(nullToDash(user.getFullName()));
        String address = esc(nullToDash(user.getAddress()))
                .replace("\n", "<br/>")
                .replace("\r", "");
        String orderId = String.valueOf(order.getId());
        String orderDate = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
                .withLocale(Locale.GERMAN)
                .withZone(ZoneId.of("Europe/Zurich"))
                .format(order.getOrderDate());
        String status = order.getOrderStatus() == null ? "Bestätigt" : order.getOrderStatus();

        String[] statusColors = new String[]{"#e0f2fe", "#bae6fd", "#075985"};
        StringBuilder rows = new StringBuilder();
        for (Map.Entry<Article, Integer> e : order.getArticles().entrySet()) {
            var a = e.getKey();
            int qty = e.getValue() == null ? 0 : e.getValue();
            double unit = a.getPrice() == null ? 0d : a.getPrice();
            double line = unit * qty;

            rows.append("""
                <tr>
                  <td style="padding:10px 12px;border-top:1px dashed #f2cbd8;">%s</td>
                  <td style="padding:10px 12px;border-top:1px dashed #f2cbd8;text-align:center;">%d</td>
                  <td style="padding:10px 12px;border-top:1px dashed #f2cbd8;text-align:right;">CHF %s</td>
                  <td style="padding:10px 12px;border-top:1px dashed #f2cbd8;text-align:right;font-weight:600;">CHF %s</td>
                </tr>
            """.formatted(esc(nullToDash(a.getName())), qty, money(unit), money(line)));
        }

        return """
            <!doctype html>
            <html lang="de">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width">
              <title>Bestellbestätigung #%1$s</title>
            </head>
            <body style="margin:0;padding:0;background:#fffaf6;color:#46352b;">
              <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="background:#fffaf6;padding:24px 12px;">
                <tr>
                  <td align="center">
                    <table role="presentation" width="640" cellspacing="0" cellpadding="0" style="max-width:640px;background:#ffffff;border:1px solid #f8d7e3;border-radius:14px;box-shadow:0 8px 24px rgba(100,72,60,.08);overflow:hidden;">
                      <tr>
                        <td style="padding:20px 24px;border-bottom:1px solid #f8d7e3;background:linear-gradient(180deg,#ffffff,#fff3f7);">
                          <h1 style="margin:0;font-family:Georgia, 'Times New Roman', serif;font-size:22px;letter-spacing:.3px;">Marktplatz – Bestellbestätigung</h1>
                          <p style="margin:6px 0 0 0;font-family:Arial, Helvetica, sans-serif;color:#8b6f60;font-size:14px;">
                            Bestellung <strong>#%1$s</strong> vom %2$s
                            <span style="display:inline-block;margin-left:8px;padding:2px 10px;border-radius:999px;background:%5$s;border:1px solid %6$s;color:%7$s;font-weight:600;">%4$s</span>
                          </p>
                        </td>
                      </tr>

                      <tr>
                        <td style="padding:18px 24px;">
                          <p style="margin:0 0 8px 0;font-family:Arial, Helvetica, sans-serif;font-size:15px;">
                            Liebe/r %3$s,
                          </p>
                          <p style="margin:0 0 14px 0;font-family:Arial, Helvetica, sans-serif;color:#8b6f60;font-size:14px;">
                            Gerne bestätigen wir deine Bestellung:
                          </p>

                          <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" style="border-collapse:collapse;border:1px solid #f2cbd8;border-radius:10px;overflow:hidden;">
                            <thead>
                              <tr style="background:#fff7fb;">
                                <th align="left"   style="padding:10px 12px;font-family:Arial, Helvetica, sans-serif;font-size:13px;color:#8b6f60;border-bottom:1px solid #f2cbd8;">Artikel</th>
                                <th align="center" style="padding:10px 12px;font-family:Arial, Helvetica, sans-serif;font-size:13px;color:#8b6f60;border-bottom:1px solid #f2cbd8;">Menge</th>
                                <th align="right"  style="padding:10px 12px;font-family:Arial, Helvetica, sans-serif;font-size:13px;color:#8b6f60;border-bottom:1px solid #f2cbd8;">Stückpreis</th>
                                <th align="right"  style="padding:10px 12px;font-family:Arial, Helvetica, sans-serif;font-size:13px;color:#8b6f60;border-bottom:1px solid #f2cbd8;">Summe</th>
                              </tr>
                            </thead>
                            <tbody>
                              %8$s
                              <tr>
                                <td colspan="4" style="padding:10px 12px;border-top:1px dashed #f2cbd8;text-align:right;">
                                  <span style="display:inline-block;margin-top:6px;padding:6px 10px;background:#d9ead7;border:1px solid #cfe3d1;border-radius:10px;font-weight:700;">
                                    Gesamt: CHF %9$s
                                  </span>
                                </td>
                              </tr>
                            </tbody>
                          </table>

                          <div style="margin-top:16px;padding:12px;border:1px solid #f2cbd8;border-radius:10px;background:#fff7fb;">
                            <div style="font-family:Georgia, 'Times New Roman', serif;font-weight:700;font-size:15px;margin-bottom:6px;">Lieferadresse</div>
                            <div style="font-family:Arial, Helvetica, sans-serif;font-size:14px;color:#46352b;line-height:1.4;">
                              %10$s
                            </div>
                          </div>

                          <p style="margin:16px 0 0 0;font-family:Arial, Helvetica, sans-serif;color:#8b6f60;font-size:13px;">
                            Die der Bestellung beiliegende Rechnung bitte innerhalb von 30 Tagen bezahlen.
                          </p>
                        </td>
                      </tr>

                      <tr>
                        <td style="padding:14px 24px;border-top:1px solid #f8d7e3;background:#fffaf6;color:#8b6f60;font-family:Arial, Helvetica, sans-serif;font-size:12px;">
                          <em>Danke, dass du bei uns erinkaufst 🌸</em>
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
            </html>
        """.formatted(
                orderId,
                orderDate,
                customerName,
                esc(status),
                statusColors[0],
                statusColors[1],
                statusColors[2],
                rows.toString(),
                money(total),
                address
        );
    }

    private static String money(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String nullToDash(String s) {
        return (s == null || s.isBlank()) ? "-" : s;
    }
}
