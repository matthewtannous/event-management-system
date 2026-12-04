package com.mat.frontend.api;

import io.grpc.ManagedChannel;
import io.grpc.netty.NettyChannelBuilder;


public final class GrpcClient {
    public static final String HOST = System.getProperty("grpc.host", "localhost");
    public static final int PORT = Integer.getInteger("grpc.port", 9090);
    private static final long DEADLINE_SECONDS = 5;

    // Channel for the app
    private static final ManagedChannel channel = NettyChannelBuilder.forAddress(HOST, PORT)
            .usePlaintext()
            .build();

    private GrpcClient() {
    }

    /* UNARY CALLS */

}
