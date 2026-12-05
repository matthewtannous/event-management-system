package com.mat.frontend.controller;

import com.mat.frontend.SceneManager;
import com.mat.frontend.api.ApiClient;
import com.mat.frontend.api.GrpcClient;
import com.mat.frontend.api.dto.AnnouncementResponse;
import com.mat.frontend.api.dto.AnnouncementResponseDetailed;
import com.mat.frontend.api.dto.EventResponse;
import com.mat.frontend.api.dto.ParticipantResponse;
import com.mat.frontend.session.SceneData;
import com.mat.frontend.session.Session;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;

public class EventDetailedController extends BaseController {
    @FXML
    private Label informationLabel;

    @FXML
    private Label nameField;

    @FXML
    private Label descriptionField;

    @FXML
    private Label fromTimeField;

    @FXML
    private Label toTimeField;

    @FXML
    private Label ticketPriceField;

    @FXML
    private Label locationField;

    @FXML
    private Label capacityField;

    @FXML
    private Label registeredField;

//    @FXML
//    private Button registrationButton;

    @FXML
    private VBox announcementsContainer;

    @FXML
    private Button actionButton;

    @FXML
    private Button actionButton2;

    @FXML
    private Label liveStatusLabel;

    private GrpcClient.Subscription subscription;

    private static final int MAX_ANNOUNCEMENTS = 25;

    private Long currentEventId;

    @FXML
    public void initialize() {
        if (!(SceneData.getData() instanceof EventResponse)) {
            informationLabel.setText("An error occurred");
            return;
        }

        EventResponse event = (EventResponse) SceneData.getData();

        currentEventId = event.id();

        nameField.setText(event.name());
        descriptionField.setText(event.description());
        fromTimeField.setText(String.valueOf(event.fromTime()));
        toTimeField.setText(String.valueOf(event.toTime()));
        ticketPriceField.setText(String.valueOf(event.ticketPrice()));
        locationField.setText(String.valueOf(event.location()));
        capacityField.setText(String.valueOf(event.capacity()));
        registeredField.setText(String.valueOf(event.registered()));

        boolean participates = ApiClient.userParticipatesInEvent(Session.getCurrentUser().id(), event.id());
        boolean organizes = ApiClient.userOrganizesEvent(Session.getCurrentUser().id(), event.id());

        if (participates) {
            actionButton.setText("Register");
            actionButton.setDisable(true);
            informationLabel.setText("You are participating in this event!");

            // Receive public announcements only
            fillAnnouncements(currentEventId, true);
            startLiveUpdates(true);

        } else if (organizes) {
            actionButton.setOnAction(e -> handleAnnouncementCreation());
            actionButton.setText("Create announcement");
            informationLabel.setText("You are organizing this event!");

            // Receive public and private announcements
            fillAnnouncements(currentEventId, false);
            startLiveUpdates(false);

            // Set actionButton2 to add organizers
            actionButton2.setVisible(true);
            actionButton2.setManaged(true);
            actionButton2.setText("Add organizer");
            actionButton2.setOnAction(e -> handleAddOrganizer());
        } else {
            actionButton.setOnAction(e -> handleRegisterForEvent());
            actionButton.setText("Register");
        }

        // Stop streaming when the page is detached.
        announcementsContainer.sceneProperty().addListener(
                (obs, oldScene, newScene) -> {
                    if (newScene == null) {
                        stopLiveUpdates();
                    }
                });
    }

    @FXML
    public void handleRegisterForEvent() {
        Task<ParticipantResponse> task = new Task<ParticipantResponse>() {
            @Override
            protected ParticipantResponse call() throws Exception {
                return ApiClient.createParticipant(Session.getCurrentUser().id(), ((EventResponse) SceneData.getData()).id());
            }
        };
        task.setOnSucceeded(event -> {
            SceneData.setSceneData("You have registered for the event: " + ((EventResponse) SceneData.getData()).name());
            // informationLabel.setText("Registration successful!");

            // Go back
            handleEventsNavigator();
        });

        task.setOnFailed(event -> {
            informationLabel.setText(task.getException().getMessage());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    public void fillAnnouncements(Long eventId, boolean onlyPublic) {
//        List<AnnouncementResponseDetailed> announcements = ApiClient.getAnnouncementsForEvent(eventId, onlyPublic);
        List<AnnouncementResponseDetailed> announcements = GrpcClient.getAnnouncementsForEvent(eventId, onlyPublic);

        announcementsContainer.getChildren().removeIf(
                node -> node != liveStatusLabel
                        && !(node instanceof Label
                        && ((Label) node).getText().equals("Announcements"))
        );

//        if (announcements.isEmpty()) { // TODO CHECKKKKK
//            announcementsContainer.setVisible(false);
//            announcementsContainer.setManaged(false);
//            return;
//        }

        announcementsContainer.setVisible(true);
        announcementsContainer.setManaged(true);

        for (AnnouncementResponseDetailed announcement : announcements) {
            addAnnouncementToUI(announcement);
        }
    }

    @FXML
    public void handleAnnouncementCreation() {
        stopLiveUpdates();

        try {
            SceneManager.switchScene("create-announcement.fxml");
        } catch (IOException exception) {
            informationLabel.setText("Error: " + exception.getMessage());
        }
    }

    @FXML
    public void handleAddOrganizer() {
        stopLiveUpdates();
        try {
            SceneManager.switchScene("create-organizer.fxml");
        } catch (IOException exception) {
            informationLabel.setText("Error: " + exception.getMessage());
        }
    }

    /**
     * Adds an announcement to the announcements container.
     */
    private void addAnnouncementToUI(AnnouncementResponseDetailed announcement) {

        // Avoid duplicate messages.
        boolean alreadyExists = announcementsContainer.getChildren()
                .stream()
                .filter(node -> node instanceof VBox)
                .map(node -> (VBox) node)
                .anyMatch(box -> box.getChildren().stream()
                        .filter(child -> child instanceof Label)
                        .map(child -> ((Label) child).getText())
                        .anyMatch(text -> text.equals(
                                announcement.username() + ": "
                                        + announcement.message()
                        )));

        if (alreadyExists) {
            return;
        }

        announcementsContainer.setVisible(true);
        announcementsContainer.setManaged(true);

        // Add announcer
        HBox announcerBox = new HBox();
        announcerBox.setAlignment(Pos.CENTER);

        Label fromLabel = new Label("Announcement from: ");
        Label announcerLabel = new Label(announcement.username());

        announcerBox.getChildren().addAll(fromLabel, announcerLabel);

//        // Add message
//        HBox messageBox = new HBox();
//        messageBox.setAlignment(Pos.CENTER);

        Label announcementLabel = new Label(announcement.username() + ": " + announcement.message());
//            announcementLabel.setPrefSize(200, 400);
        announcementLabel.setWrapText(true);

        VBox announcementBox = new VBox();
        announcementBox.setAlignment(Pos.CENTER);
        announcementBox.setSpacing(5);
        announcementBox.getChildren().addAll(announcerBox, announcementLabel);

        // New announcements appear at the top.
        int insertIndex = announcementsContainer.getChildren().size();

        announcementsContainer.getChildren().add(insertIndex, announcementBox);

        // Limit the number of displayed announcements.
        long announcementCount = announcementsContainer.getChildren()
                .stream()
                .filter(node -> node instanceof VBox)
                .count();

        if (announcementCount > MAX_ANNOUNCEMENTS) {
            for (int i = 0; i < announcementsContainer.getChildren().size(); i++) {
                if (announcementsContainer.getChildren().get(i) instanceof VBox) {
                    announcementsContainer.getChildren().remove(i);
                    break;
                }
            }
        }
    }

    /**
     * Converts the streamed announcement into the detailed response
     * used by the existing announcements UI.
     * <p>
     * See the note below if your response types differ.
     */
    private AnnouncementResponseDetailed convertAnnouncement(AnnouncementResponse announcement) {
        return new AnnouncementResponseDetailed(
                announcement.id(),
                announcement.message(),
                announcement.isPublic(),
                announcement.userId(),
                announcement.eventId(),
                announcement.createdAt(),
                "USERNAMEEEEE"
        );
    }

    // Server-streaming gRPC

    /**
     * Starts the server-streaming gRPC connection.
     */
    private void startLiveUpdates(boolean onlyPublic) {
        stopLiveUpdates();

        liveStatusLabel.setText("Live announcements: connecting...");

        try {
            subscription =
                    GrpcClient.watchAnnouncementsForEvent(
                            currentEventId,
                            onlyPublic,

                            // Called whenever a new announcement arrives.
                            change -> Platform.runLater(() -> {
                                AnnouncementResponseDetailed announcement = convertAnnouncement(change.announcement());

                                if (announcement != null) {
                                    addAnnouncementToUI(announcement);
                                }

                                liveStatusLabel.setText("Live announcements: connected");
                            }),

                            // Called if the gRPC connection fails.
                            error -> Platform.runLater(() -> {
                                subscription = null;
                                liveStatusLabel.setText("Live announcements: disconnected. " + error.getMessage());
                            })
                    );

            liveStatusLabel.setText("Live announcements: connected");

        } catch (Exception e) {
            liveStatusLabel.setText("Live announcements: " + e.getMessage());
        }
    }

    private void stopLiveUpdates() {
        if (subscription != null) {
            subscription.close();
            subscription = null;
        }
    }
}
