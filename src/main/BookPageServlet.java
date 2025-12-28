package main;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/books")
public class BookPageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession();
        String playerName = (String) session.getAttribute("playerName");
        // Если имя не введено, возвращаем на страницу ввода
        if (playerName == null || playerName.trim().isEmpty()) {
            resp.sendRedirect("name.jsp");
            return;
        }
        // Получаем список книг
        List<String> bookTitles = getBookTitles(req);
        // Передаем данные в JSP
        req.setAttribute("playerName", playerName);
        req.setAttribute("bookTitles", bookTitles);
        req.getRequestDispatcher("/books.jsp").forward(req, resp);
    }

    private List<String> getBookTitles(HttpServletRequest req) {
        List<String> titles = new ArrayList<>();

        // Путь относительно webapp
        String booksPath = req.getServletContext().getRealPath("/books");
        File booksDir = new File(booksPath);

        if (booksDir.exists() && booksDir.isDirectory()) {
            File[] files = booksDir.listFiles((dir, name) -> name.endsWith(".fb2"));

            if (files != null) {
                for (File file : files) {
                    String title = file.getName().replace(".fb2", "");
                    titles.add(title);
                }
            }
        }

        return titles;
    }
}