package com.turbopos.rewards.grpc;

import com.turbopos.rewards.exception.RewardProcessingException;
import com.turbopos.rewards.model.ProcessedResult;
import com.turbopos.rewards.proto.RewardsGatewayGrpc;
import com.turbopos.rewards.proto.TransactionRequest;
import com.turbopos.rewards.proto.TransactionResponse;
import com.turbopos.rewards.service.RewardProcessingService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import java.util.concurrent.Executor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class RewardsGrpcService extends RewardsGatewayGrpc.RewardsGatewayImplBase {

    private final RewardProcessingService rewardProcessingService;
    private final Executor virtualThreadExecutor;

    public RewardsGrpcService(RewardProcessingService rewardProcessingService, Executor virtualThreadExecutor) {
        this.rewardProcessingService = rewardProcessingService;
        this.virtualThreadExecutor = virtualThreadExecutor;
    }

    @Override
    public void processTransaction(TransactionRequest request, StreamObserver<TransactionResponse> responseObserver) {
        virtualThreadExecutor.execute(() -> {
            try {
                ProcessedResult result = rewardProcessingService.process(
                        request.getTransactionId(),
                        request.getCustomerId(),
                        request.getStoreCode(),
                        request.getAmount());

                TransactionResponse response = TransactionResponse.newBuilder()
                        .setTransactionId(result.transactionId())
                        .setCustomerId(result.customerId())
                        .setPointsEarned(result.pointsEarned())
                        .setTotalPoints(result.totalPoints())
                        .setStatus(result.status())
                        .setMessage(result.message())
                        .setProcessedAtEpochMs(result.processedAtEpochMs())
                        .build();

                responseObserver.onNext(response);
                responseObserver.onCompleted();
            } catch (RewardProcessingException e) {
                responseObserver.onError(Status.FAILED_PRECONDITION
                        .withDescription(e.getMessage())
                        .asRuntimeException());
            } catch (Exception e) {
                responseObserver.onError(Status.INTERNAL
                        .withDescription("Unexpected error")
                        .withCause(e)
                        .asRuntimeException());
            }
        });
    }
}
