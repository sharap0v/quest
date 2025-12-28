package main;

import main.BookReader.FB2Reader;
import main.model.QuestPage;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/quest")
public class QuestServlet extends HttpServlet {
    private Map<String, List<QuestPage>> booksCache = new HashMap<>();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String bookTitle = req.getParameter("book");
        String pageParam = req.getParameter("page");
        int pageId = (pageParam != null) ? Integer.parseInt(pageParam) : 1;

        if (bookTitle == null) {
            resp.sendRedirect("book.jsp");
            return;
        }
        List<QuestPage> pages = booksCache.get(bookTitle);
        try {
            // Загружаем книгу если не загружена (кешируем)
            if (pages == null) {
                String filePath = req.getServletContext().getRealPath("/books/" + bookTitle + ".fb2");
                System.out.println("filePath" + filePath);
                FB2Reader parser = new FB2Reader();
                pages = parser.parseBook(filePath);
                booksCache.put(bookTitle, pages);
            }
        } catch (Exception e) {
            throw new ServletException("Ошибка загрузки книги", e);
        }

        QuestPage currentPage = pages.stream()
                .filter(p -> p.getId() == pageId)
                .findFirst()
                .orElse(pages.get(0));

        req.setAttribute("page", currentPage);
        req.setAttribute("totalPages", pages.size());
        System.out.println("currentPage" + currentPage);

        req.getRequestDispatcher("/quest.jsp").forward(req, resp);
    }

}
