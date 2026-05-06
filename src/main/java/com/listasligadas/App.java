package com.listasligadas;

import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

public class App extends Application {

    private final DoublyLinkedList list = new DoublyLinkedList();

    private enum State { EMPTY, TAB_VIEW, MENU, CREATE }

    private State state     = State.EMPTY;
    private State prevState = State.EMPTY;
    private int menuIndex   = 0;

    private StackPane root;
    private VBox emptyPane;
    private HBox tabViewPane;
    private VBox createPane;
    private VBox menuPanel;
    private VBox menuItemsBox;

    private Label     tabNameLabel;
    private Label     tabDescLabel;
    private TextField nameField;
    private TextField descField;
    private TextField indexField;

    @Override
    public void start(Stage stage) {
        root = new StackPane();
        root.setStyle("-fx-background-color: #ffffff;");

        StackPane contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #ffffff;");

        emptyPane    = buildEmptyPane();
        tabViewPane  = buildTabViewPane();
        createPane   = buildCreatePane();

        contentArea.getChildren().addAll(emptyPane, tabViewPane, createPane);

        menuPanel = buildMenuPanel();
        StackPane.setAlignment(menuPanel, Pos.CENTER_LEFT);

        root.getChildren().addAll(contentArea, menuPanel);

        Scene scene = new Scene(root, 860, 520);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.TAB) {
                e.consume();
                onTabPressed();
            } else if (e.getCode() == KeyCode.ENTER && state == State.MENU) {
                e.consume();
                confirmMenuSelection();
            } else if (e.getCode() == KeyCode.ESCAPE && state == State.MENU) {
                e.consume();
                closeMenu();
            }
        });

        stage.setTitle("Tab Navigator");
        stage.setScene(scene);
        stage.show();

        switchTo(State.EMPTY);
        root.requestFocus();
    }

    private VBox buildEmptyPane() {
        VBox pane = new VBox(8);
        pane.setAlignment(Pos.CENTER);

        Label main = new Label("Press Tab to change tabs");
        main.getStyleClass().add("empty-main");

        Label sub = new Label("No tabs open yet");
        sub.getStyleClass().add("empty-sub");

        pane.getChildren().addAll(main, sub);
        return pane;
    }

    private HBox buildTabViewPane() {
        HBox pane = new HBox(16);
        pane.setAlignment(Pos.CENTER);
        pane.setVisible(false);

        tabNameLabel = new Label();
        tabNameLabel.getStyleClass().add("tab-name");

        Label sep = new Label("/");
        sep.getStyleClass().add("tab-sep");

        tabDescLabel = new Label();
        tabDescLabel.getStyleClass().add("tab-desc");

        pane.getChildren().addAll(tabNameLabel, sep, tabDescLabel);
        return pane;
    }

    private VBox buildCreatePane() {
        VBox pane = new VBox(12);
        pane.setAlignment(Pos.CENTER);
        pane.setMaxWidth(380);
        pane.setVisible(false);

        Label title = new Label("New Tab");
        title.getStyleClass().add("form-title");
        VBox.setMargin(title, new Insets(0, 0, 4, 0));

        nameField = new TextField();
        nameField.setPromptText("Tab Name");
        nameField.getStyleClass().add("field");
        nameField.setMaxWidth(340);

        descField = new TextField();
        descField.setPromptText("Tab Description");
        descField.getStyleClass().add("field");
        descField.setMaxWidth(340);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER);

        Button insertBtn = new Button("Insert");
        insertBtn.getStyleClass().add("btn-main");
        insertBtn.setOnAction(e -> doInsert());

        indexField = new TextField();
        indexField.setPromptText("i");
        indexField.setPrefWidth(52);
        indexField.getStyleClass().add("field");

        Button insertAtBtn = new Button("Insert at i");
        insertAtBtn.getStyleClass().add("btn-outline");
        insertAtBtn.setOnAction(e -> doInsertAt());

        actions.getChildren().addAll(insertBtn, indexField, insertAtBtn);

        Label hint = new Label("Press Tab to open the tab menu");
        hint.getStyleClass().add("form-hint");
        VBox.setMargin(hint, new Insets(4, 0, 0, 0));

        pane.getChildren().addAll(title, nameField, descField, actions, hint);
        return pane;
    }

    private VBox buildMenuPanel() {
        VBox panel = new VBox();
        panel.getStyleClass().add("menu-panel");
        panel.setPrefWidth(240);
        panel.setMaxHeight(Double.MAX_VALUE);
        panel.setVisible(false);

        Label title = new Label("Tabs");
        title.getStyleClass().add("menu-title");
        title.setPadding(new Insets(24, 20, 4, 20));

        Label hint = new Label("Tab · Enter · Esc");
        hint.getStyleClass().add("menu-hint");
        hint.setPadding(new Insets(0, 20, 16, 20));

        menuItemsBox = new VBox(2);
        menuItemsBox.setPadding(new Insets(4, 0, 0, 0));

        panel.getChildren().addAll(title, hint, menuItemsBox);
        return panel;
    }

    private void onTabPressed() {
        if (state == State.MENU) {
            menuIndex = (menuIndex + 1) % (list.size() + 1);
            refreshMenuItems();
        } else {
            prevState = state;
            openMenu();
        }
    }

    private void openMenu() {
        state = State.MENU;
        menuIndex = 0;
        refreshMenuItems();
        menuPanel.setVisible(true);
        root.requestFocus();
    }

    private void closeMenu() {
        menuPanel.setVisible(false);
        State target = prevState == State.CREATE
            ? State.CREATE
            : (list.isEmpty() ? State.EMPTY : State.TAB_VIEW);
        switchTo(target);
        root.requestFocus();
    }

    private void confirmMenuSelection() {
        menuPanel.setVisible(false);
        if (menuIndex == list.size()) {
            switchTo(State.CREATE);
        } else {
            list.setCurrentIndex(menuIndex);
            switchTo(State.TAB_VIEW);
        }
    }

    private void refreshMenuItems() {
        menuItemsBox.getChildren().clear();
        List<TabData> tabs = list.getAll();
        for (int i = 0; i < tabs.size(); i++) {
            final int idx = i;
            HBox row = menuRow(tabs.get(i).getName(), i == menuIndex, false);
            row.setOnMouseClicked(e -> { menuIndex = idx; confirmMenuSelection(); });
            menuItemsBox.getChildren().add(row);
        }
        HBox newRow = menuRow("+ New Tab", menuIndex == list.size(), true);
        newRow.setOnMouseClicked(e -> { menuIndex = list.size(); confirmMenuSelection(); });
        menuItemsBox.getChildren().add(newRow);
    }

    private HBox menuRow(String text, boolean selected, boolean accent) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 20, 9, selected ? 17 : 20));

        if (selected) {
            row.getStyleClass().add("menu-row-selected");
        } else {
            row.getStyleClass().add("menu-row");
            row.setOnMouseEntered(e -> row.setStyle("-fx-background-color: #f3f4f6;"));
            row.setOnMouseExited(e  -> row.setStyle("-fx-background-color: transparent;"));
        }

        Label lbl = new Label(text);
        if (selected)      lbl.getStyleClass().add("row-label-selected");
        else if (accent)   lbl.getStyleClass().add("row-label-accent");
        else               lbl.getStyleClass().add("row-label");

        row.getChildren().add(lbl);
        return row;
    }

    private void switchTo(State next) {
        state = next;
        emptyPane.setVisible(next == State.EMPTY);
        tabViewPane.setVisible(next == State.TAB_VIEW);
        createPane.setVisible(next == State.CREATE);

        if (next == State.TAB_VIEW) {
            TabData cur = list.getCurrent();
            if (cur != null) {
                tabNameLabel.setText("Tab name: " + cur.getName());
                tabDescLabel.setText("Tab desc: " + cur.getDescription());
            }
        }

        if (next == State.CREATE) {
            nameField.clear();
            descField.clear();
            indexField.clear();
            nameField.requestFocus();
        }
    }

    private void doInsert() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { flash(nameField); return; }
        list.insertAtEnd(new TabData(name, descField.getText().trim()));
        list.setCurrentIndex(list.size() - 1);
        switchTo(State.TAB_VIEW);
    }

    private void doInsertAt() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { flash(nameField); return; }
        int idx;
        try {
            idx = Integer.parseInt(indexField.getText().trim());
        } catch (NumberFormatException e) {
            flash(indexField);
            return;
        }
        if (idx < 0 || idx > list.size()) { flash(indexField); return; }
        list.insertAt(idx, new TabData(name, descField.getText().trim()));
        list.setCurrentIndex(idx);
        switchTo(State.TAB_VIEW);
    }

    private void flash(TextField field) {
        field.setStyle("-fx-border-color: #ef4444;");
        PauseTransition pt = new PauseTransition(Duration.seconds(1));
        pt.setOnFinished(e -> field.setStyle(""));
        pt.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
