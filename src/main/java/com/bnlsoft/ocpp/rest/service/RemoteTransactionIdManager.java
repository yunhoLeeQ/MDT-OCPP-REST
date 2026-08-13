package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtStartHistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.Semaphore;

@Service
@RequiredArgsConstructor
public class RemoteTransactionIdManager
{
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private static final Semaphore transactionIdSemaphore = new Semaphore(1, true);

    public int getNextTransactionId(String rechgstId, String rechgrId)
    {
        transactionIdSemaphore.acquireUninterruptibly();
        try
        {
            return operRmtStartHistRepository.findFirstByKey_RechgstIdAndKey_RechgrIdOrderByTrnIdDesc(rechgstId, rechgrId).map(hist -> hist.getTrnId()).orElse(0) + 1;
        }
        finally
        {
            transactionIdSemaphore.release();
        }
    }
}
