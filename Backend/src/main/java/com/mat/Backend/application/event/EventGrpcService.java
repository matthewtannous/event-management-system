package com.mat.Backend.application.event;

import com.mat.Backend.application.grpc.GrpcMapper;
import com.mat.application.grpc.v1.*;
import com.mat.application.grpc.v1.Event;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class EventGrpcService extends EventServiceGrpc.EventServiceImplBase {
    private final EventService eventService;

    public EventGrpcService(EventService eventService) {
        this.eventService = eventService;
    }

    @Override
    public void getEvents(Null request, StreamObserver<EventList> responseObserver) {
        EventList.Builder list = EventList.newBuilder();
        eventService.findAll().forEach(e -> list.addEvents(GrpcMapper.toProto(e)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getEvent(GetEventRequest request, StreamObserver<Event> responseObserver) {
        if (request.getEventId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("event_id must be positive").asRuntimeException();
        }

        responseObserver.onNext(GrpcMapper.toProto(eventService.findById(request.getEventId())));
        responseObserver.onCompleted();
    }

    @Override
    public void createEvent(SetEventRequest request, StreamObserver<Event> responseObserver) {
        responseObserver.onNext(GrpcMapper.toProto(eventService.create(GrpcMapper.toEventRequest(request))));
        responseObserver.onCompleted();
    }

    @Override
    public void updateEvent(UpdateEventRequest request, StreamObserver<Event> responseObserver) {
        if (request.getEventId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("event_id must be positive").asRuntimeException();
        }

        if (!request.hasRequest()) {
            throw Status.INVALID_ARGUMENT.withDescription("request must not be null").asRuntimeException();
        }

        responseObserver.onNext(GrpcMapper.toProto(eventService.update(request.getEventId(), GrpcMapper.toEventRequest(request.getRequest()))));
        responseObserver.onCompleted();
    }

    @Override
    public void deleteEvent(DeleteEventRequest request, StreamObserver<Null> responseObserver) {
        if (request.getEventId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("event_id must be positive").asRuntimeException();
        }

        eventService.delete(request.getEventId());
        responseObserver.onNext(Null.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void getEventsWithUserParticipating(GetEventsWithUserRequest request, StreamObserver<EventList> responseObserver) {
        if (request.getUserId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("user_id must be positive").asRuntimeException();
        }
        EventList.Builder list = EventList.newBuilder();
        eventService.findAllWithUserParticipating(request.getUserId()).forEach(e -> list.addEvents(GrpcMapper.toProto(e)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getEventsWithUserOrganizing(GetEventsWithUserRequest request, StreamObserver<EventList> responseObserver) {
        if (request.getUserId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("user_id must be positive").asRuntimeException();
        }

        EventList.Builder list = EventList.newBuilder();
        eventService.findAllWithUserOrganizing(request.getUserId()).forEach(e -> list.addEvents(GrpcMapper.toProto(e)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }
}
