package com.mat.Backend.application.announcement;

import com.mat.Backend.application.grpc.GrpcMapper;
import com.mat.application.grpc.v1.*;
import com.mat.application.grpc.v1.Announcement;
import io.grpc.Status;
import io.grpc.stub.ServerCallStreamObserver;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class AnnouncementGrpcService extends AnnouncementServiceGrpc.AnnouncementServiceImplBase {
    private final AnnouncementService announcementService;
    private final AnnouncementEventBroadcaster broadcaster;

    public AnnouncementGrpcService(AnnouncementService announcementService, AnnouncementEventBroadcaster broadcaster) {
        this.announcementService = announcementService;
        this.broadcaster = broadcaster;
    }

    @Override
    public void getAnnouncements(Null request, StreamObserver<AnnouncementList> responseObserver) {
        AnnouncementList.Builder list = AnnouncementList.newBuilder();
        announcementService.findAll().forEach(announcement -> list.addAnnouncements(GrpcMapper.toProto(announcement)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getAnnouncement(GetAnnouncementRequest request, StreamObserver<Announcement> responseObserver) {
        if (request.getAnnouncementId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("announcement_id must be positive").asRuntimeException();
        }

        responseObserver.onNext(GrpcMapper.toProto(announcementService.findById(request.getAnnouncementId())));
        responseObserver.onCompleted();
    }

    @Override
    public void createAnnouncement(SetAnnouncementRequest request, StreamObserver<Announcement> responseObserver) {
        responseObserver.onNext(GrpcMapper.toProto(announcementService.create(GrpcMapper.toAnnouncementRequest(request))));
        responseObserver.onCompleted();
    }

    @Override
    public void updateAnnouncement(UpdateAnnouncementRequest request, StreamObserver<Announcement> responseObserver) {
        if (request.getAnnouncementId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("announcement_id must be positive").asRuntimeException();
        }

        if (!request.hasRequest()) {
            throw Status.INVALID_ARGUMENT.withDescription("request must not be null").asRuntimeException();
        }

        responseObserver.onNext(GrpcMapper.toProto(announcementService.update(request.getAnnouncementId(), GrpcMapper.toAnnouncementRequest(request.getRequest()))));
        responseObserver.onCompleted();
    }

    @Override
    public void deleteAnnouncement(DeleteAnnouncementRequest request, StreamObserver<Null> responseObserver) {
        if (request.getAnnouncementId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("announcement_id must be positive").asRuntimeException();
        }

        announcementService.delete(request.getAnnouncementId());
        responseObserver.onNext(Null.getDefaultInstance());
        responseObserver.onCompleted();
    }

    @Override
    public void getAnnouncementsByEvent(GetAnnouncementsByEventRequest request, StreamObserver<AnnouncementDetailedList> responseObserver) {
        if (request.getEventId() <= 0) {
            throw Status.INVALID_ARGUMENT.withDescription("event_id must be positive").asRuntimeException();
        }
        AnnouncementDetailedList.Builder list = AnnouncementDetailedList.newBuilder();
        announcementService.findAllByEventId(request.getEventId(), request.getOnlyPublic()).forEach(announcement -> list.addAnnouncements(GrpcMapper.toProto(announcement)));
        responseObserver.onNext(list.build());
        responseObserver.onCompleted();
    }

    @Override
    public void watchAnnouncementsForEvent(WatchAnnouncementsRequest request, StreamObserver<AnnouncementEvent> responseObserver) {
        Long eventId = request.hasEventId() ? request.getEventId() : null;
        broadcaster.subscribe((ServerCallStreamObserver<AnnouncementEvent>) responseObserver, eventId, request.getOnlyPublic());
    }
}