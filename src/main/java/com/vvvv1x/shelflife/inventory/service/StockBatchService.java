package com.vvvv1x.shelflife.inventory.service;

import com.vvvv1x.shelflife.inventory.dto.StockBatchResponse;
import com.vvvv1x.shelflife.inventory.entity.StockBatch;
import com.vvvv1x.shelflife.inventory.repository.StockBatchRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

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
            StockBatchResponse response = new StockBatchResponse(
                    batch.getId(),
                    batch.getIngredient().getName(),
                    batch.getRemainingQuantity(),
                    batch.getIngredient().getUnit(),
                    batch.getExpiresAt()
            );
            responses.add(response);
        }
        return responses;
    }
}
