package main.BookReader;

import main.model.QuestPage;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FB2Reader {
    private static final String FB2_NAMESPACE = "http://www.gribuser.ru/xml/fictionbook/2.0";
    private static final String XLINK_NAMESPACE = "http://www.w3.org/1999/xlink";

    private Map<String, String> binaryImages = new HashMap<>();

    public List<QuestPage> parseBook(String filePath) throws Exception {
        List<QuestPage> pages = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new File(filePath));
        doc.getDocumentElement().normalize();

        extractBinaryImages(doc);

        parseSections(doc, pages);

        return pages;
    }

    private void extractBinaryImages(Document doc) {
        NodeList binaryNodes = doc.getElementsByTagNameNS(FB2_NAMESPACE, "binary");

        for (int i = 0; i < binaryNodes.getLength(); i++) {
            Element binary = (Element) binaryNodes.item(i);
            String id = binary.getAttribute("id");
            String contentType = binary.getAttribute("content-type");
            String content = binary.getTextContent().trim();

            if (id != null && !id.isEmpty() && content != null && !content.isEmpty()) {
                String base64Image = "data:" + contentType + ";base64," + content;
                binaryImages.put("#" + id, base64Image);
            }
        }
    }

    private void parseSections(Document doc, List<QuestPage> pages) {
        Element body = (Element) doc.getElementsByTagNameNS(FB2_NAMESPACE, "body").item(0);
        if (body == null) return;

        NodeList sections = body.getElementsByTagNameNS(FB2_NAMESPACE, "section");

        for (int i = 0; i < sections.getLength(); i++) {
            Element section = (Element) sections.item(i);

            if (section.hasAttribute("id")) {
                QuestPage page = parseSection(section);
                if (page != null) {
                    pages.add(page);
                }
            }
        }
    }

    private QuestPage parseSection(Element section) {
        try {
            QuestPage page = new QuestPage();

            // Извлекаем ID
            String idAttr = section.getAttribute("id");
            if (idAttr.startsWith("n_")) {
                try {
                    int id = Integer.parseInt(idAttr.substring(2));
                    page.setId(id);
                } catch (NumberFormatException e) {
                    return null;
                }
            } else {
                return null;
            }

            // Извлекаем изображение
            page.setImageBase64(extractImage(section));

            // Извлекаем основной текст
            page.setText(extractMainText(section));

            // Извлекаем варианты действий
            page.setQuestActionsVariables(extractQuestActions(section));

            return page;

        } catch (Exception e) {
            System.err.println("Ошибка парсинга секции " + section.getAttribute("id") + ": " + e.getMessage());
            return null;
        }
    }


    private String extractImage(Element section) {
        NodeList imageElements = section.getElementsByTagNameNS(FB2_NAMESPACE, "image");
        if (imageElements.getLength() > 0) {
            Element imageElement = (Element) imageElements.item(0);
            String href = imageElement.getAttributeNS(XLINK_NAMESPACE, "href");

            if (href != null && !href.isEmpty()) {
                return binaryImages.get(href);
            }
        }
        return null;
    }

    private String extractMainText(Element section) {
        StringBuilder textBuilder = new StringBuilder();

        // Собираем все параграфы, кроме тех, что внутри <cite>
        NodeList paragraphNodes = section.getElementsByTagNameNS(FB2_NAMESPACE, "p");

        for (int i = 0; i < paragraphNodes.getLength(); i++) {
            Element paragraph = (Element) paragraphNodes.item(i);
            // Проверяем, не находится ли параграф внутри <cite>
            if (!isInsideCite(paragraph)) {
                String paragraphText = paragraph.getTextContent().trim();
                if (!paragraphText.isEmpty()) {
                    // Очищаем текст от лишних пробелов и переносов
                    paragraphText = paragraphText.replaceAll("\\s+", " ");
                    textBuilder.append("<p>").append(paragraphText).append("</p>");
                }
            }
        }

        return textBuilder.toString();
    }

    private boolean isInsideCite(Node node) {
        Node parent = node.getParentNode();
        while (parent != null) {
            if (parent.getNodeType() == Node.ELEMENT_NODE &&
                    parent.getNamespaceURI() != null &&
                    parent.getNamespaceURI().equals(FB2_NAMESPACE) &&
                    "cite".equals(parent.getLocalName())) {
                return true;
            }
            parent = parent.getParentNode();
        }
        return false;
    }

    private QuestPage.QuestAction[] extractQuestActions(Element section) {
        List<QuestPage.QuestAction> actions = new ArrayList<>();

        NodeList citeElements = section.getElementsByTagNameNS(FB2_NAMESPACE, "cite");

        for (int i = 0; i < citeElements.getLength(); i++) {
            Element cite = (Element) citeElements.item(i);
            QuestPage.QuestAction action = parseQuestAction(cite);

            if (action != null) {
                actions.add(action);
            }
        }

        return actions.toArray(new QuestPage.QuestAction[0]);
    }

    private QuestPage.QuestAction parseQuestAction(Element cite) {
        try {
            QuestPage.QuestAction action = new QuestPage.QuestAction();

            // Извлекаем текст действия
            action.setText(extractActionText(cite));

            // Извлекаем следующую страницу
            action.setNextPageId(extractNextPageId(cite));

            // Проверяем, что оба поля заполнены
            if (action.getText() == null || action.getText().isEmpty() || action.getNextPageId() <= 0) {
                return null;
            }

            return action;

        } catch (Exception e) {
            System.err.println("Ошибка парсинга действия: " + e.getMessage());
            return null;
        }
    }

    private String extractActionText(Element cite) {
        StringBuilder textBuilder = new StringBuilder();
        NodeList childNodes = cite.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);

            if (node.getNodeType() == Node.TEXT_NODE) {
                String text = node.getNodeValue().trim();
                if (!text.isEmpty()) {
                    textBuilder.append(text).append(" ");
                }
            } else if (node.getNodeType() == Node.ELEMENT_NODE) {
                // Обрабатываем <p> внутри <cite>
                if ("p".equals(node.getLocalName())) {
                    textBuilder.append(getElementTextContent((Element) node)).append(" ");
                }
                // Пропускаем ссылки <a>
                else if (!"a".equals(node.getLocalName())) {
                    textBuilder.append(getElementTextContent((Element) node)).append(" ");
                }
            }
        }

        return textBuilder.toString().trim();
    }

    private int extractNextPageId(Element cite) {
        // Пытаемся извлечь из ссылки <a>
        NodeList linkNodes = cite.getElementsByTagNameNS(FB2_NAMESPACE, "a");

        for (int i = 0; i < linkNodes.getLength(); i++) {
            Element link = (Element) linkNodes.item(i);
            String href = link.getAttributeNS(XLINK_NAMESPACE, "href");

            if (href != null && href.startsWith("#n_")) {
                try {
                    return Integer.parseInt(href.substring(3));
                } catch (NumberFormatException e) {
                    // Пробуем извлечь числа из строки
                    Matcher matcher = Pattern.compile("\\d+").matcher(href);
                    if (matcher.find()) {
                        try {
                            return Integer.parseInt(matcher.group());
                        } catch (NumberFormatException ex) {
                            continue;
                        }
                    }
                }
            }
        }

        // Если ссылки нет, пытаемся извлечь номер из текста
        String citeText = getElementTextContent(cite);
        Matcher matcher = Pattern.compile("\\d+").matcher(citeText);

        while (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group());
            } catch (NumberFormatException e) {
                continue;
            }
        }

        return 0;
    }

    private String getElementTextContent(Element element) {
        StringBuilder text = new StringBuilder();
        NodeList childNodes = element.getChildNodes();

        for (int i = 0; i < childNodes.getLength(); i++) {
            Node node = childNodes.item(i);

            if (node.getNodeType() == Node.TEXT_NODE) {
                text.append(node.getNodeValue());
            } else if (node.getNodeType() == Node.ELEMENT_NODE) {
                text.append(getElementTextContent((Element) node));
            }
        }

        return text.toString().trim();
    }
}