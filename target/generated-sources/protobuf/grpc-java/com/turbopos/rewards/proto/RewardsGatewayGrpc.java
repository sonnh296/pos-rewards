package com.turbopos.rewards.proto;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.62.2)",
    comments = "Source: rewards.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class RewardsGatewayGrpc {

  private RewardsGatewayGrpc() {}

  public static final java.lang.String SERVICE_NAME = "rewards.RewardsGateway";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.turbopos.rewards.proto.TransactionRequest,
      com.turbopos.rewards.proto.TransactionResponse> getProcessTransactionMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "ProcessTransaction",
      requestType = com.turbopos.rewards.proto.TransactionRequest.class,
      responseType = com.turbopos.rewards.proto.TransactionResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.turbopos.rewards.proto.TransactionRequest,
      com.turbopos.rewards.proto.TransactionResponse> getProcessTransactionMethod() {
    io.grpc.MethodDescriptor<com.turbopos.rewards.proto.TransactionRequest, com.turbopos.rewards.proto.TransactionResponse> getProcessTransactionMethod;
    if ((getProcessTransactionMethod = RewardsGatewayGrpc.getProcessTransactionMethod) == null) {
      synchronized (RewardsGatewayGrpc.class) {
        if ((getProcessTransactionMethod = RewardsGatewayGrpc.getProcessTransactionMethod) == null) {
          RewardsGatewayGrpc.getProcessTransactionMethod = getProcessTransactionMethod =
              io.grpc.MethodDescriptor.<com.turbopos.rewards.proto.TransactionRequest, com.turbopos.rewards.proto.TransactionResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "ProcessTransaction"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.turbopos.rewards.proto.TransactionRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.turbopos.rewards.proto.TransactionResponse.getDefaultInstance()))
              .setSchemaDescriptor(new RewardsGatewayMethodDescriptorSupplier("ProcessTransaction"))
              .build();
        }
      }
    }
    return getProcessTransactionMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static RewardsGatewayStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayStub>() {
        @java.lang.Override
        public RewardsGatewayStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RewardsGatewayStub(channel, callOptions);
        }
      };
    return RewardsGatewayStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static RewardsGatewayBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayBlockingStub>() {
        @java.lang.Override
        public RewardsGatewayBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RewardsGatewayBlockingStub(channel, callOptions);
        }
      };
    return RewardsGatewayBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static RewardsGatewayFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<RewardsGatewayFutureStub>() {
        @java.lang.Override
        public RewardsGatewayFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new RewardsGatewayFutureStub(channel, callOptions);
        }
      };
    return RewardsGatewayFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void processTransaction(com.turbopos.rewards.proto.TransactionRequest request,
        io.grpc.stub.StreamObserver<com.turbopos.rewards.proto.TransactionResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getProcessTransactionMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service RewardsGateway.
   */
  public static abstract class RewardsGatewayImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return RewardsGatewayGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service RewardsGateway.
   */
  public static final class RewardsGatewayStub
      extends io.grpc.stub.AbstractAsyncStub<RewardsGatewayStub> {
    private RewardsGatewayStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RewardsGatewayStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RewardsGatewayStub(channel, callOptions);
    }

    /**
     */
    public void processTransaction(com.turbopos.rewards.proto.TransactionRequest request,
        io.grpc.stub.StreamObserver<com.turbopos.rewards.proto.TransactionResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getProcessTransactionMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service RewardsGateway.
   */
  public static final class RewardsGatewayBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<RewardsGatewayBlockingStub> {
    private RewardsGatewayBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RewardsGatewayBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RewardsGatewayBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.turbopos.rewards.proto.TransactionResponse processTransaction(com.turbopos.rewards.proto.TransactionRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getProcessTransactionMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service RewardsGateway.
   */
  public static final class RewardsGatewayFutureStub
      extends io.grpc.stub.AbstractFutureStub<RewardsGatewayFutureStub> {
    private RewardsGatewayFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected RewardsGatewayFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new RewardsGatewayFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.turbopos.rewards.proto.TransactionResponse> processTransaction(
        com.turbopos.rewards.proto.TransactionRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getProcessTransactionMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_PROCESS_TRANSACTION = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_PROCESS_TRANSACTION:
          serviceImpl.processTransaction((com.turbopos.rewards.proto.TransactionRequest) request,
              (io.grpc.stub.StreamObserver<com.turbopos.rewards.proto.TransactionResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getProcessTransactionMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.turbopos.rewards.proto.TransactionRequest,
              com.turbopos.rewards.proto.TransactionResponse>(
                service, METHODID_PROCESS_TRANSACTION)))
        .build();
  }

  private static abstract class RewardsGatewayBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    RewardsGatewayBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.turbopos.rewards.proto.RewardsProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("RewardsGateway");
    }
  }

  private static final class RewardsGatewayFileDescriptorSupplier
      extends RewardsGatewayBaseDescriptorSupplier {
    RewardsGatewayFileDescriptorSupplier() {}
  }

  private static final class RewardsGatewayMethodDescriptorSupplier
      extends RewardsGatewayBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    RewardsGatewayMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (RewardsGatewayGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new RewardsGatewayFileDescriptorSupplier())
              .addMethod(getProcessTransactionMethod())
              .build();
        }
      }
    }
    return result;
  }
}
