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
    private final GrpcMapper mapper;

    public EventGrpcService(EventService eventService, GrpcMapper mapper) {
        this.eventService = eventService;
        this.mapper = mapper;
    }

    @Override
    public void getEvents(EventsRequest request, StreamObserver<EventList> responseObserver) {
        EventList.Builder list = EventList.newBuilder();
        eventService.findAll().forEach(e -> list.addEvents(mapper.toProto(e)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getEvent(GetEventRequest request, StreamObserver<Event> responseObserver) {
        if (request.getEventId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("event_id must be positive").asRuntimeException();
        }

        responseObserver.onNext(mapper.toProto(eventService.findById(request.getEventId())));
        responseObserver.onCompleted();
    }
}
