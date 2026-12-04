module com.mat.frontend {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;

    // gRPC client (classes generated from backend configuration)
    requires io.grpc;
    requires io.grpc.stub;
    requires io.grpc.protobuf;
    requires io.grpc.netty;
    requires com.google.protobuf;
    requires com.google.common; // Guava, used by the generated future stubs
    // Guava helper jar (failure access); explicit module, so it must be required to be loaded
//    requires com.google.common.util.concurrent.internal; // Not needed


    opens com.mat.frontend to javafx.fxml;
    exports com.mat.frontend;
    exports com.mat.frontend.controller;
    opens com.mat.frontend.controller to javafx.fxml;

    exports com.mat.frontend.api.dto to com.fasterxml.jackson.databind;
}