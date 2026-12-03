package ua.edu.spring.shop;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@WebServlet("/shop")
public final class ShopServlet extends HttpServlet {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ROOT);

    private ShopStore store;

    @Override
    public void init() throws ServletException {
        store = new ShopStore();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        logRequest("GET", request);
        response.setContentType("text/html;charset=UTF-8");

        PrintWriter out = response.getWriter();
        out.println("<!doctype html>");
        out.println("<html lang=\"uk\"><head><meta charset=\"UTF-8\">");
        out.println("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        out.println("<title>Інтернет-магазин</title>");
        out.println("<style>");
        out.println(".purchase-table { border-collapse: collapse; }");
        out.println(".purchase-table th, .purchase-table td { padding: 0.5rem 0.75rem; text-align: center; }");
        out.println("</style></head><body>");
        out.println("<h1>Каталог інтернет-магазину</h1>");
        out.println("<p><a href=\"" + request.getContextPath() + "/index.html\">Головна</a> | "
                + "<a href=\"" + request.getContextPath() + "/add.html\">Оформити покупку</a></p>");

        List<ShopStore.Product> products = store.getProducts();
        out.println("<h2>Товари</h2>");
        if (products.isEmpty()) {
            out.println("<p>Каталог поки що порожній.</p>");
        } else {
            out.println("<table><thead><tr><th>Товар</th><th>Ціна</th><th>Залишок</th></tr></thead><tbody>");
            for (ShopStore.Product product : products) {
                out.println("<tr><td>" + escapeHtml(product.getName()) + "</td><td>"
                        + formatPrice(product.getPrice()) + "</td><td>"
                        + product.getAvailable() + "</td></tr>");
            }
            out.println("</tbody></table>");
        }

        List<ShopStore.Purchase> purchases = store.getPurchases();
        out.println("<h2>Історія покупок</h2>");
        if (purchases.isEmpty()) {
            out.println("<p>Покупок ще немає.</p>");
        } else {
            out.println("<table class=\"purchase-table\"><thead><tr><th>№</th><th>Покупець</th><th>Товар</th>"
                    + "<th>Кількість</th><th>Сума</th><th>Час</th></tr></thead><tbody>");
            for (ShopStore.Purchase purchase : purchases) {
                out.println("<tr><td>" + purchase.getId() + "</td><td>"
                        + escapeHtml(purchase.getCustomerName()) + "</td><td>"
                        + escapeHtml(purchase.getProductName()) + "</td><td>"
                        + purchase.getQuantity() + "</td><td>"
                        + formatPrice(purchase.getTotal()) + "</td><td>"
                        + purchase.getCreatedAt().format(DATE_FORMAT) + "</td></tr>");
            }
            out.println("</tbody></table>");
        }

        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        request.setCharacterEncoding("UTF-8");
        logRequest("POST", request);

        String customerName = request.getParameter("customer");
        String productIdValue = request.getParameter("productId");
        String quantityValue = request.getParameter("quantity");
        if (customerName == null || customerName.trim().isEmpty() || customerName.trim().length() > 100) {
            sendErrorPage(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Вкажіть ім'я покупця");
            return;
        }

        int productId;
        int quantity;
        try {
            productId = parsePositiveInteger(productIdValue);
            quantity = parsePositiveInteger(quantityValue);
        } catch (IllegalArgumentException e) {
            sendErrorPage(response, HttpServletResponse.SC_BAD_REQUEST,
                    "Оберіть товар і вкажіть цілу кількість, більшу за нуль.");
            return;
        }

        try {
            store.purchase(customerName, productId, quantity);
        } catch (ShopStore.UnknownProductException e) {
            sendErrorPage(response, HttpServletResponse.SC_NOT_FOUND,
                    "Товар із таким номером не знайдено.");
            return;
        } catch (ShopStore.InsufficientStockException e) {
            sendErrorPage(response, HttpServletResponse.SC_CONFLICT,
                    "Недостатньо товару на складі. Зараз доступно: " + e.getAvailable() + ".");
            return;
        } catch (IllegalArgumentException e) {
            sendErrorPage(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }

        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/shop"));
    }

    private int parsePositiveInteger(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Missing integer parameter.");
        }

        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1) {
                throw new IllegalArgumentException("Value must be positive.");
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Value must be an integer.", e);
        }
    }

    private void sendErrorPage(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<!doctype html><html lang=\"uk\"><head><meta charset=\"UTF-8\">");
        out.println("<title>Помилка покупки</title></head><body>");
        out.println("<h1>Не вдалося оформити покупку</h1><p>" + escapeHtml(message) + "</p>");
        out.println("<p><a href=\"" + getServletContext().getContextPath() + "/add.html\">Повернутися до форми</a> | "
                + "<a href=\"" + getServletContext().getContextPath() + "/shop\">До магазину</a></p>");
        out.println("</body></html>");
    }

    private void logRequest(String method, HttpServletRequest request) {
        System.out.printf(
                "%s %s handled by %s%n",
                method,
                request.getRequestURI(),
                Thread.currentThread().getName()
        );
    }

    private String formatPrice(BigDecimal price) {
        return String.format(Locale.ROOT, "%.2f ₴", price);
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
