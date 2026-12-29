package art.merls.sessiontoolmaven.ui;

import art.merls.sessiontoolmaven.SessionToolController;
import art.merls.sessiontoolmaven.data.Campaign;
import art.merls.sessiontoolmaven.util.ResourceLocation;
import art.merls.sessiontoolmaven.util.SceneSetupUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Opens and manages the Stats dialog window for a Campaign.
 * Follows the programmatic UI pattern (like PowerDialog).
 */
public class StatsDialog {

    private final Stage stage;
    private final SessionToolController controller;
    private CampaignStats currentStats;
    private BorderPane root;

    // Chart type toggle groups
    private ToggleGroup tagChartToggleGroup;
    private ToggleGroup activityChartToggleGroup;
    private ToggleGroup notesPerSessionChartToggleGroup;

    // Activity granularity toggle
    private ToggleGroup activityGranularityGroup;

    // Chart content areas (for swapping chart types)
    private VBox tagChartContent;
    private VBox activityChartContent;
    private VBox notesPerSessionChartContent;

    // Overview cards
    private Label sessionsCardValue;
    private Label notesCardValue;
    private Label tagsCardValue;
    private Label wordsCardValue;
    private Label untaggedCardValue;

    // Details labels (value labels for updating)
    private Label avgNotesValue;
    private Label avgWordsValue;
    private Label firstSessionValue;
    private Label lastSessionValue;
    private Label firstNoteValue;
    private Label lastNoteValue;
    
    // Detail rows (HBox containers)
    private HBox avgNotesRow;
    private HBox avgWordsRow;
    private HBox firstSessionRow;
    private HBox lastSessionRow;
    private HBox firstNoteRow;
    private HBox lastNoteRow;

    // Empty state
    private VBox emptyStatePane;
    private VBox contentPane;

    // Refresh callback
    private final Runnable refreshCallback;

    public StatsDialog(SessionToolController controller, Runnable refreshCallback) {
        this.controller = controller;
        this.refreshCallback = refreshCallback;
        this.stage = new Stage();
        initStage();
    }

    private void initStage() {
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(controller.getScene().getWindow());
        stage.setTitle("Stats");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setWidth(1100);
        stage.setHeight(750);

        SceneSetupUtil.setAppIcon(stage);

        // Build root layout
        root = new BorderPane();
        root.setPadding(new Insets(15));

        // Empty state
        emptyStatePane = buildEmptyState();
        emptyStatePane.setVisible(false);
        emptyStatePane.setManaged(false);

        // Content pane
        contentPane = buildContent();
        contentPane.setVisible(false);
        contentPane.setManaged(false);

        root.setCenter(emptyStatePane);
        
        // Show empty state by default (no campaign selected yet)
        emptyStatePane.setVisible(true);
        emptyStatePane.setManaged(true);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                controller.getClass().getResource(ResourceLocation.getStyleSheet()).toExternalForm()
        );
        scene.getStylesheets().add(
                controller.getClass().getResource("stats.css").toExternalForm()
        );

        stage.setScene(scene);
    }

    // ---- Empty State ----

    private VBox buildEmptyState() {
        VBox vbox = new VBox(15);
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(new Insets(40));

        Label icon = new Label("📊");
        icon.setStyle("-fx-font-size: 48px;");

        Label message = new Label("No campaign selected");
        message.setStyle("-fx-font-size: 18px; -fx-text-fill: #aaa;");
        message.setTextAlignment(TextAlignment.CENTER);

        Label subMessage = new Label("Select a campaign and open Edit > Stats to view statistics.");
        subMessage.setStyle("-fx-font-size: 14px; -fx-text-fill: #888;");
        subMessage.setTextAlignment(TextAlignment.CENTER);

        vbox.getChildren().addAll(icon, message, subMessage);
        return vbox;
    }

    // ---- Content Layout ----

    private VBox buildContent() {
        VBox vbox = new VBox(15);
        vbox.setPadding(new Insets(0, 0, 0, 0));

        // Title
        Label titleLabel = new Label();
        titleLabel.setId("statsTitle");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Overview cards
        HBox cardsRow = buildOverviewCards();

        // Charts grid (2x2)
        GridPane chartsGrid = new GridPane();
        chartsGrid.setHgap(15);
        chartsGrid.setVgap(15);
        chartsGrid.setPadding(new Insets(0));

        // Row 0: Tags chart | Activity chart
        VBox tagsPanel = buildTagsChartPanel();
        VBox activityPanel = buildActivityChartPanel();

        // Row 1: Notes per session chart | Details panel
        VBox notesPanel = buildNotesPerSessionChartPanel();
        VBox detailsPanel = buildDetailsPanel();

        chartsGrid.add(tagsPanel, 0, 0);
        chartsGrid.add(activityPanel, 1, 0);
        chartsGrid.add(notesPanel, 0, 1);
        chartsGrid.add(detailsPanel, 1, 1);

        GridPane.setHgrow(tagsPanel, Priority.ALWAYS);
        GridPane.setVgrow(tagsPanel, Priority.ALWAYS);
        GridPane.setHgrow(activityPanel, Priority.ALWAYS);
        GridPane.setVgrow(activityPanel, Priority.ALWAYS);
        GridPane.setHgrow(notesPanel, Priority.ALWAYS);
        GridPane.setVgrow(notesPanel, Priority.ALWAYS);
        GridPane.setHgrow(detailsPanel, Priority.ALWAYS);
        GridPane.setVgrow(detailsPanel, Priority.ALWAYS);

        vbox.getChildren().addAll(titleLabel, cardsRow, chartsGrid);
        return vbox;
    }

    // ---- Overview Cards ----

    private HBox buildOverviewCards() {
        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_LEFT);

        sessionsCardValue = new Label("0");
        notesCardValue = new Label("0");
        tagsCardValue = new Label("0");
        wordsCardValue = new Label("0");
        untaggedCardValue = new Label("0 (0%)");

        VBox sessionsCard = buildCard("Sessions", sessionsCardValue);
        VBox notesCard = buildCard("Notes", notesCardValue);
        VBox tagsCard = buildCard("Tags", tagsCardValue);
        VBox wordsCard = buildCard("Words", wordsCardValue);
        VBox untaggedCard = buildCard("Untagged", untaggedCardValue);

        hbox.getChildren().addAll(sessionsCard, notesCard, tagsCard, wordsCard, untaggedCard);
        return hbox;
    }

    private VBox buildCard(String title, Label valueLabel) {
        VBox card = new VBox(4);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(10, 15, 10, 15));
        card.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 4; -fx-pref-width: 140;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaa;");

        valueLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }

    // ---- Tags Chart Panel ----

    private VBox buildTagsChartPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 4;");

        // Header with toggle buttons
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Most-Used Tags");
        titleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Chart type toggles
        tagChartToggleGroup = new ToggleGroup();
        ToggleButton barBtn = new ToggleButton("Bar");
        ToggleButton lineBtn = new ToggleButton("Line");
        ToggleButton pieBtn = new ToggleButton("Pie");
        barBtn.setToggleGroup(tagChartToggleGroup);
        lineBtn.setToggleGroup(tagChartToggleGroup);
        pieBtn.setToggleGroup(tagChartToggleGroup);
        barBtn.setSelected(true);

        HBox.setHgrow(barBtn, Priority.NEVER);
        HBox.setHgrow(lineBtn, Priority.NEVER);
        HBox.setHgrow(pieBtn, Priority.NEVER);

        HBox toggleBox = new HBox(0, barBtn, lineBtn, pieBtn);
        toggleBox.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 3;");

        // Style toggle buttons
        for (javafx.scene.Node node : toggleBox.getChildren()) {
            if (node instanceof ToggleButton tb) {
                tb.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 4 10; -fx-font-size: 11px;");
                tb.setOnAction(e -> switchTagChart());
            }
        }

        header.getChildren().addAll(titleLabel, spacer, toggleBox);

        // Chart content area
        tagChartContent = new VBox();
        VBox.setVgrow(tagChartContent, Priority.ALWAYS);

        panel.getChildren().addAll(header, tagChartContent);
        return panel;
    }

    private void switchTagChart() {
        tagChartContent.getChildren().clear();
        if (currentStats == null || currentStats.tagCounts.isEmpty()) {
            tagChartContent.getChildren().add(buildPlaceholder("No tags used yet."));
            return;
        }

        String selected = ((ToggleButton) tagChartToggleGroup.getSelectedToggle()).getText();
        switch (selected) {
            case "Bar" -> tagChartContent.getChildren().add(buildTagBarChart());
            case "Line" -> tagChartContent.getChildren().add(buildTagLineChart());
            case "Pie" -> tagChartContent.getChildren().add(buildTagPieChart());
        }
    }

    private BarChart<String, Number> buildTagBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Tag");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setForceZeroInRange(false);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(null);

        // Top 10 tags
        List<CampaignStats.TagCount> topTags = currentStats.tagCounts.stream()
                .limit(10)
                .collect(Collectors.toList());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Usage");
        for (CampaignStats.TagCount tc : topTags) {
            series.getData().add(new XYChart.Data<>(tc.tagName(), tc.count()));
        }
        chart.getData().add(series);

        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private LineChart<String, Number> buildTagLineChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Tag");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setForceZeroInRange(false);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(null);

        List<CampaignStats.TagCount> topTags = currentStats.tagCounts.stream()
                .limit(10)
                .collect(Collectors.toList());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Usage");
        for (CampaignStats.TagCount tc : topTags) {
            series.getData().add(new XYChart.Data<>(tc.tagName(), tc.count()));
        }
        chart.getData().add(series);

        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private PieChart buildTagPieChart() {
        PieChart chart = new PieChart();
        chart.setTitle(null);

        List<CampaignStats.TagCount> topTags = currentStats.tagCounts.stream()
                .limit(10)
                .collect(Collectors.toList());

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        for (CampaignStats.TagCount tc : topTags) {
            data.add(new PieChart.Data(tc.tagName(), tc.count()));
        }

        // Group remaining as "Other" if more than 10
        if (currentStats.tagCounts.size() > 10) {
            int otherCount = currentStats.tagCounts.stream()
                    .skip(10)
                    .mapToInt(tc -> tc.count())
                    .sum();
            data.add(new PieChart.Data("Other", otherCount));
        }

        chart.setData(data);
        chart.setLegendVisible(true);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    // ---- Activity Chart Panel ----

    private VBox buildActivityChartPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 4;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Activity Over Time");
        titleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Chart type toggles
        activityChartToggleGroup = new ToggleGroup();
        ToggleButton barBtn = new ToggleButton("Bar");
        ToggleButton lineBtn = new ToggleButton("Line");
        ToggleButton pieBtn = new ToggleButton("Pie");
        barBtn.setToggleGroup(activityChartToggleGroup);
        lineBtn.setToggleGroup(activityChartToggleGroup);
        pieBtn.setToggleGroup(activityChartToggleGroup);
        lineBtn.setSelected(true);

        HBox chartToggleBox = new HBox(0, barBtn, lineBtn, pieBtn);
        chartToggleBox.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 3;");

        for (javafx.scene.Node node : chartToggleBox.getChildren()) {
            if (node instanceof ToggleButton tb) {
                tb.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 4 10; -fx-font-size: 11px;");
                tb.setOnAction(e -> switchActivityChart());
            }
        }

        // Granularity toggle
        activityGranularityGroup = new ToggleGroup();
        ToggleButton weekBtn = new ToggleButton("Week");
        ToggleButton monthBtn = new ToggleButton("Month");
        weekBtn.setToggleGroup(activityGranularityGroup);
        monthBtn.setToggleGroup(activityGranularityGroup);
        weekBtn.setSelected(true);

        HBox granToggleBox = new HBox(0, weekBtn, monthBtn);
        granToggleBox.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 3;");

        for (javafx.scene.Node node : granToggleBox.getChildren()) {
            if (node instanceof ToggleButton tb) {
                tb.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 4 10; -fx-font-size: 11px;");
                tb.setOnAction(e -> switchActivityChart());
            }
        }

        header.getChildren().addAll(titleLabel, spacer, granToggleBox, chartToggleBox);

        // Chart content area
        activityChartContent = new VBox();
        VBox.setVgrow(activityChartContent, Priority.ALWAYS);

        panel.getChildren().addAll(header, activityChartContent);
        return panel;
    }

    private void switchActivityChart() {
        activityChartContent.getChildren().clear();
        if (currentStats == null) {
            activityChartContent.getChildren().add(buildPlaceholder("No activity data."));
            return;
        }

        List<CampaignStats.ActivityPoint> data;
        String selectedGranularity = ((ToggleButton) activityGranularityGroup.getSelectedToggle()).getText();
        if ("Month".equals(selectedGranularity)) {
            data = currentStats.activityMonthly;
        } else {
            data = currentStats.activityWeekly;
        }

        if (data.isEmpty()) {
            activityChartContent.getChildren().add(buildPlaceholder("No activity data."));
            return;
        }

        String selectedType = ((ToggleButton) activityChartToggleGroup.getSelectedToggle()).getText();
        switch (selectedType) {
            case "Bar" -> activityChartContent.getChildren().add(buildActivityBarChart(data));
            case "Line" -> activityChartContent.getChildren().add(buildActivityLineChart(data));
            case "Pie" -> activityChartContent.getChildren().add(buildActivityPieChart(data));
        }
    }

    private BarChart<String, Number> buildActivityBarChart(List<CampaignStats.ActivityPoint> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Period");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setForceZeroInRange(false);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(null);

        XYChart.Series<String, Number> sessionsSeries = new XYChart.Series<>();
        sessionsSeries.setName("Sessions");
        XYChart.Series<String, Number> notesSeries = new XYChart.Series<>();
        notesSeries.setName("Notes");

        for (CampaignStats.ActivityPoint ap : data) {
            sessionsSeries.getData().add(new XYChart.Data<>(ap.period(), ap.sessions()));
            notesSeries.getData().add(new XYChart.Data<>(ap.period(), ap.notes()));
        }
        chart.getData().addAll(sessionsSeries, notesSeries);

        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private LineChart<String, Number> buildActivityLineChart(List<CampaignStats.ActivityPoint> data) {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Period");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Count");
        yAxis.setForceZeroInRange(false);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(null);

        XYChart.Series<String, Number> sessionsSeries = new XYChart.Series<>();
        sessionsSeries.setName("Sessions");
        XYChart.Series<String, Number> notesSeries = new XYChart.Series<>();
        notesSeries.setName("Notes");

        for (CampaignStats.ActivityPoint ap : data) {
            sessionsSeries.getData().add(new XYChart.Data<>(ap.period(), ap.sessions()));
            notesSeries.getData().add(new XYChart.Data<>(ap.period(), ap.notes()));
        }
        chart.getData().addAll(sessionsSeries, notesSeries);

        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private PieChart buildActivityPieChart(List<CampaignStats.ActivityPoint> data) {
        PieChart chart = new PieChart();
        chart.setTitle(null);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (CampaignStats.ActivityPoint ap : data) {
            int total = ap.sessions() + ap.notes();
            if (total > 0) {
                pieData.add(new PieChart.Data(ap.period(), total));
            }
        }
        chart.setData(pieData);
        chart.setLegendVisible(true);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    // ---- Notes Per Session Chart Panel ----

    private VBox buildNotesPerSessionChartPanel() {
        VBox panel = new VBox(8);
        panel.setPadding(new Insets(10));
        panel.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 4;");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label("Notes per Session");
        titleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Chart type toggles
        notesPerSessionChartToggleGroup = new ToggleGroup();
        ToggleButton barBtn = new ToggleButton("Bar");
        ToggleButton lineBtn = new ToggleButton("Line");
        ToggleButton pieBtn = new ToggleButton("Pie");
        barBtn.setToggleGroup(notesPerSessionChartToggleGroup);
        lineBtn.setToggleGroup(notesPerSessionChartToggleGroup);
        pieBtn.setToggleGroup(notesPerSessionChartToggleGroup);
        barBtn.setSelected(true);

        HBox toggleBox = new HBox(0, barBtn, lineBtn, pieBtn);
        toggleBox.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 3;");

        for (javafx.scene.Node node : toggleBox.getChildren()) {
            if (node instanceof ToggleButton tb) {
                tb.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-padding: 4 10; -fx-font-size: 11px;");
                tb.setOnAction(e -> switchNotesPerSessionChart());
            }
        }

        header.getChildren().addAll(titleLabel, spacer, toggleBox);

        // Chart content area
        notesPerSessionChartContent = new VBox();
        VBox.setVgrow(notesPerSessionChartContent, Priority.ALWAYS);

        panel.getChildren().addAll(header, notesPerSessionChartContent);
        return panel;
    }

    private void switchNotesPerSessionChart() {
        notesPerSessionChartContent.getChildren().clear();
        if (currentStats == null || currentStats.notesPerSession.isEmpty()) {
            notesPerSessionChartContent.getChildren().add(buildPlaceholder("No sessions yet."));
            return;
        }

        String selected = ((ToggleButton) notesPerSessionChartToggleGroup.getSelectedToggle()).getText();
        switch (selected) {
            case "Bar" -> notesPerSessionChartContent.getChildren().add(buildNotesPerSessionBarChart());
            case "Line" -> notesPerSessionChartContent.getChildren().add(buildNotesPerSessionLineChart());
            case "Pie" -> notesPerSessionChartContent.getChildren().add(buildNotesPerSessionPieChart());
        }
    }

    private BarChart<String, Number> buildNotesPerSessionBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Session");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Notes");
        yAxis.setForceZeroInRange(false);

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle(null);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Notes");
        for (CampaignStats.SessionNoteCount snc : currentStats.notesPerSession) {
            series.getData().add(new XYChart.Data<>("S" + (snc.sessionIndex() + 1), snc.noteCount()));
        }
        chart.getData().add(series);

        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private LineChart<String, Number> buildNotesPerSessionLineChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Session");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Notes");
        yAxis.setForceZeroInRange(false);

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle(null);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Notes");
        for (CampaignStats.SessionNoteCount snc : currentStats.notesPerSession) {
            series.getData().add(new XYChart.Data<>("S" + (snc.sessionIndex() + 1), snc.noteCount()));
        }
        chart.getData().add(series);

        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    private PieChart buildNotesPerSessionPieChart() {
        PieChart chart = new PieChart();
        chart.setTitle(null);

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

        // Limit to top 10 sessions by note count, group rest as "Other"
        List<CampaignStats.SessionNoteCount> sorted = currentStats.notesPerSession.stream()
                .sorted(Comparator.comparingInt(s -> -s.noteCount()))
                .collect(Collectors.toList());

        int count = 0;
        int otherCount = 0;
        for (CampaignStats.SessionNoteCount snc : sorted) {
            if (count < 10) {
                data.add(new PieChart.Data("S" + (snc.sessionIndex() + 1), snc.noteCount()));
                count++;
            } else {
                otherCount += snc.noteCount();
            }
        }
        if (otherCount > 0) {
            data.add(new PieChart.Data("Other", otherCount));
        }

        chart.setData(data);
        chart.setLegendVisible(true);
        chart.setStyle("-fx-background-color: transparent;");
        return chart;
    }

    // ---- Details Panel ----

    private VBox buildDetailsPanel() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(15));
        panel.setStyle("-fx-background-color: #2b2b2b; -fx-background-radius: 4;");

        Label titleLabel = new Label("Details");
        titleLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: white;");

        buildDetailRow("Avg notes/session", "—", v -> avgNotesValue = v, row -> avgNotesRow = row);
        buildDetailRow("Avg words/note", "—", v -> avgWordsValue = v, row -> avgWordsRow = row);
        buildDetailRow("First session", "—", v -> firstSessionValue = v, row -> firstSessionRow = row);
        buildDetailRow("Last session", "—", v -> lastSessionValue = v, row -> lastSessionRow = row);
        buildDetailRow("First note", "—", v -> firstNoteValue = v, row -> firstNoteRow = row);
        buildDetailRow("Last note", "—", v -> lastNoteValue = v, row -> lastNoteRow = row);

        panel.getChildren().addAll(
                titleLabel,
                avgNotesRow,
                avgWordsRow,
                firstSessionRow,
                lastSessionRow,
                firstNoteRow,
                lastNoteRow
        );
        return panel;
    }

    private void buildDetailRow(String key, String value, java.util.function.Consumer<Label> valueSetter, java.util.function.Consumer<HBox> rowSetter) {
        HBox hbox = new HBox(10);
        hbox.setAlignment(Pos.CENTER_LEFT);

        Label keyLabel = new Label(key);
        keyLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #aaa; -fx-pref-width: 120;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white;");

        hbox.getChildren().addAll(keyLabel, valueLabel);
        valueSetter.accept(valueLabel);
        rowSetter.accept(hbox);
    }

    // ---- Placeholder ----

    private Label buildPlaceholder(String message) {
        Label label = new Label(message);
        label.setStyle("-fx-text-fill: #666; -fx-font-size: 13px;");
        label.setAlignment(Pos.CENTER);
        label.setTextAlignment(TextAlignment.CENTER);
        return label;
    }

    // ---- Data Update ----

    public void updateStats(Campaign campaign) {
        currentStats = CampaignStats.fromCampaign(campaign);

        if (currentStats.totalSessions == 0 && currentStats.totalNotes == 0) {
            // Show empty state for no data
            root.setCenter(emptyStatePane);
            emptyStatePane.setVisible(true);
            emptyStatePane.setManaged(true);
            contentPane.setVisible(false);
            contentPane.setManaged(false);

            // Update empty state message
            Label message = (Label) emptyStatePane.getChildren().get(1);
            if (campaign == null) {
                message.setText("No campaign selected");
                Label subMessage = (Label) emptyStatePane.getChildren().get(2);
                subMessage.setText("Select a campaign and open Edit > Stats to view statistics.");
            } else {
                message.setText("No data yet");
                Label subMessage = (Label) emptyStatePane.getChildren().get(2);
                subMessage.setText("Add some sessions and notes to see statistics here.");
            }
            stage.setTitle("Stats");
            return;
        }

        // Show content
        root.setCenter(contentPane);
        emptyStatePane.setVisible(false);
        emptyStatePane.setManaged(false);
        contentPane.setVisible(true);
        contentPane.setManaged(true);

        stage.setTitle("Stats: " + currentStats.campaignName);

        // Update title
        Label titleLabel = (Label) contentPane.getChildren().get(0);
        titleLabel.setText("Stats: " + currentStats.campaignName);

        // Update overview cards
        sessionsCardValue.setText(String.valueOf(currentStats.totalSessions));
        notesCardValue.setText(String.valueOf(currentStats.totalNotes));
        tagsCardValue.setText(String.valueOf(currentStats.totalTags));
        wordsCardValue.setText(String.valueOf(currentStats.totalWordCount));
        untaggedCardValue.setText(currentStats.untaggedNotes + " (" + String.format("%.0f", currentStats.untaggedPercentage) + "%)");

        // Update charts
        switchTagChart();
        switchActivityChart();
        switchNotesPerSessionChart();

        // Update details
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
        avgNotesValue.setText(String.format("%.1f", currentStats.avgNotesPerSession));
        avgWordsValue.setText(String.format("%.1f", currentStats.avgWordsPerNote));

        if (currentStats.firstSessionDate != null) {
            firstSessionValue.setText(currentStats.firstSessionDate.format(fmt));
        } else {
            firstSessionValue.setText("—");
        }
        if (currentStats.lastSessionDate != null) {
            lastSessionValue.setText(currentStats.lastSessionDate.format(fmt));
        } else {
            lastSessionValue.setText("—");
        }
        if (currentStats.firstNoteDate != null) {
            firstNoteValue.setText(currentStats.firstNoteDate.format(fmt));
        } else {
            firstNoteValue.setText("—");
        }
        if (currentStats.lastNoteDate != null) {
            lastNoteValue.setText(currentStats.lastNoteDate.format(fmt));
        } else {
            lastNoteValue.setText("—");
        }
    }

    // ---- Show Dialog ----

    public void show() {
        Campaign campaign = controller.getSelectedCampaign();
        updateStats(campaign);
        stage.showAndWait();
    }

    public Stage getStage() {
        return stage;
    }
}
