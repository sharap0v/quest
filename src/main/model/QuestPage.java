package main.model;

import lombok.Data;

import java.util.Arrays;

@Data
public class QuestPage {
    private int id;
    private String imageBase64;
    private String text;
    private QuestAction[] questActionsVariables;

    @Data
    public static class QuestAction {
        private String text;
        private int nextPageId;
    }

}
