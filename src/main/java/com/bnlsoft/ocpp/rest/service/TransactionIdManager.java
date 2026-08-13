package com.bnlsoft.ocpp.rest.service;

import java.util.concurrent.Semaphore;

import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.rest.ms_database.dto.StarttrTR;
import com.bnlsoft.ocpp.rest.ms_database.repository.StarttrTRRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionIdManager
{
    private final StarttrTRRepository starttrTRRepository;
    private static final Semaphore transactionIdSemaphore = new Semaphore(1, true);
    public int getNextTransactionId(String rechgstid, String rechgrid)
    {
        transactionIdSemaphore.acquireUninterruptibly();
        try
        {
          return starttrTRRepository.findFirstByRechgstIDAndRechgrIDOrderByTranIdDesc(rechgstid, rechgrid).map(StarttrTR::getTranId).orElse(0) + 1;
        }
        finally
        {
            transactionIdSemaphore.release();
        }
    }

    public int getNextTransactionId(String rechgstid, String rechgrid, String cnnctrid)
    {
        transactionIdSemaphore.acquireUninterruptibly();
        try
        {
          return starttrTRRepository.findFirstByRechgstIDAndRechgrIDAndCnnctrIdOrderByTranIdDesc(rechgstid, rechgrid, cnnctrid).map(StarttrTR::getTranId).orElse(0) + 1;
        }
        finally
        {
            transactionIdSemaphore.release();
        }
    }
}
