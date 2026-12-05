package com.mat.Backend.application.announcement;

import com.mat.Backend.application.grpc.GrpcMapper;

import com.mat.application.grpc.v1.AnnouncementEvent;
import io.grpc.stub.ServerCallStreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class AnnouncementEventBroadcaster {
    // Logger is used to record information for debugging and streaming behavior
    private static final Logger log = LoggerFactory.getLogger(AnnouncementEventBroadcaster.class);

    // Maintains all currently connected gRPC clients. ConcurrentHashMap.newKeySet() provides a thread-safe Set implementation
    private final Set<Subscriber> subscribers = ConcurrentHashMap.newKeySet();

    /**
     * Registers a stream. It is removed automatically when the client cancels or disconnects.
     *
     * @param observer the server side of the client's call
     * @param eventId  only forward announcement events for this event, or null for all announcements (not really needed)
     */
    public void subscribe(ServerCallStreamObserver<AnnouncementEvent> observer, Long eventId, boolean onlyPublic) {
        Subscriber subscriber = new Subscriber(observer, eventId, onlyPublic);

        observer.setOnCancelHandler(() -> {
            subscribers.remove(subscriber);
            log.debug("gRPC watcher left, {} remaining", subscribers.size());
        });

        subscribers.add(subscriber);
        log.debug("gRPC watcher joined, {} watching", subscribers.size());
    }

    /**
     * Runs after the database transaction commits (phase = TransactionPhase.AFTER_COMMIT), so clients never hear about
     * a change that was rolled back.
     * fallbackExecution covers callers that are not in a transaction.
     *
     * @param announcementChangedEvent the change published by AnnouncementService
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onEnrollmentChanged(AnnouncementChangedEvent announcementChangedEvent) {
        if (subscribers.isEmpty()) {
            return;
        }

        AnnouncementEvent message = GrpcMapper.toProto(announcementChangedEvent);

        // Broadcast the event to subscribers
        for (Subscriber subscriber : subscribers) {
            if (subscriber.wants(message)) {
                subscriber.send(message);
            }
        }
    }

    /**
     * @return how many streams are currently open (used by tests and logging)
     */
    public int subscriberCount() {
        return subscribers.size();
    }

    /* ------------------------ SUBSCRIBER --------------------------------- */
    private final class Subscriber {
        private final ServerCallStreamObserver<AnnouncementEvent> observer;
        private final Long eventId;
        private final Boolean onlyPublic;

        private Subscriber(ServerCallStreamObserver<AnnouncementEvent> observer, Long eventId, Boolean onlyPublic) {
            this.observer = observer;
            this.eventId = eventId;
            this.onlyPublic = onlyPublic;
        }

        /**
         * Checks if the user should receive this announcement
         *
         * @param announcementEvent the announcement
         * @return true if the announcement is for the event AND
         * either the user can see all events (!onlyPublic) or the announcement is public (getIsPublic())
         */
        boolean wants(AnnouncementEvent announcementEvent) {
            return (eventId == null || eventId == announcementEvent.getAnnouncement().getEventId())
                    && (!this.onlyPublic || announcementEvent.getAnnouncement().getIsPublic());
        }

        void send(AnnouncementEvent announcementEvent) {
            synchronized (this) {
                if (observer.isCancelled()) {
                    subscribers.remove(this);
                    return;
                }
                try {
                    observer.onNext(announcementEvent);
                } catch (RuntimeException e) {
                    log.debug("Dropping gRPC watcher: {}", e.getMessage());
                    subscribers.remove(this);
                }
            }
        }
    }
}
