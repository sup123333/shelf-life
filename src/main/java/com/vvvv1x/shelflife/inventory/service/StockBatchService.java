package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.StockBatchExpiryResponse;
import com.vvvv1x.shelflife.inventory.dto.StockBatchExpiryResponse.ExpiryStatus;
import com.vvvv1x.shelflife.inventory.dto.StockBatchResponse;
import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import com.vvvv1x.shelflife.inventory.repository.StockBatchRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class StockBatchService {
    StockBatchRepository stockBatchRepository;

    public List<StockBatchResponse> batchReader() {
        List<StockBatch> batches = stockBatchRepository.findAll();
        List<StockBatchResponse> responses = new ArrayList<>();

        for (StockBatch batch : batches) {
            responses.add(toResponse(batch));
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public List<StockBatchExpiryResponse> expiryReader() {
        Instant now = Instant.now();
        Instant cutoff = now.plus(Duration.ofDays(3));
        List<StockBatchExpiryResponse> responses = new ArrayList<>();

        for (StockBatch batch : stockBatchRepository.findBatchesExpiringBy(cutoff)) {
            boolean expired = !batch.getExpiresAt().isAfter(now);
            ExpiryStatus status = expired ? ExpiryStatus.EXPIRED : ExpiryStatus.EXPIRING_SOON;
            long minutesLeft = expired ? 0 : Duration.between(now, batch.getExpiresAt()).toMinutes();

            responses.add(new StockBatchExpiryResponse(toResponse(batch), status, minutesLeft));
        }

        return responses;
    }

    private StockBatchResponse toResponse(StockBatch batch) {
        return new StockBatchResponse(
                batch.getId(),
                batch.getIngredient().getName(),
                batch.getRemainingQuantity(),
                batch.getIngredient().getUnit(),
                batch.getExpiresAt()
        );
    }
}