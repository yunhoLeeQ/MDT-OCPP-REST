package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.dto.Charger;
import com.bnlsoft.ocpp.rest.mog_database.repository.ChargerRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbCarRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbRfidCardRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.BootTRRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.RestCallRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.conf.BootNotificationConfirmation;
import com.ocpp.std.v16.req.BootNotificationRequest;
import com.ocpp.std.v16.type.RegistrationStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BootNotificationRequestHandlerTest {

    @Mock
    private CsmsCertRepository csmsCertRepository;
    @Mock
    private BootTRRepository bootTRRepository;
    @Mock
    private HandlerUtility handlerUtility;
    @Mock
    private OperRechgrStatusRepository operRechgrStatusRepository;
    @Mock
    private TbRfidCardRepository tbRfidCardRepository;
    @Mock
    private TbCarRepository tbCarRepository;
    @Mock
    private ChargerRepository chargerRepository;

    @InjectMocks
    private BootNotificationRequestHandler handler;

    private ReqHandleInfo<BootNotificationRequest> info;
    private CsmsBoot master;
    private String previousTimeZone;

    @BeforeEach
    void setUp() {
        previousTimeZone = ServerConfig.timeZone;
        ServerConfig.timeZone = "Asia/Seoul";
        info = new ReqHandleInfo<>();
        master = new CsmsBoot();
        master.setKey(CsmsBoot.Key.builder()
                .corpID("C001")
                .rechgstID("ST0001")
                .rechgrID("01")
                .build());
    }

    @AfterEach
    void tearDown() {
        ServerConfig.timeZone = previousTimeZone;
    }

    private Charger charger(int outletId, String lteNum, String softwareVersion) {
        Charger charger = new Charger();
        charger.setStationCode("ST0001");
        charger.setChargerId(1);
        charger.setOutletId(outletId);
        charger.setLteNum(lteNum);
        charger.setSoftwareVersion(softwareVersion);
        return charger;
    }

    @Test
    void testHarnessLoadsHandler() {
        assertThat(handler.getPayloadType()).isEqualTo(BootNotificationRequest.class);
    }

    @Test
    void syncsTrimmedIccidToEveryOutlet() {
        String normalizedIccid = "89882110000000000001";
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid("  " + normalizedIccid + "  ");
        Charger outlet1 = charger(1, "old-1", "V1");
        Charger outlet2 = charger(2, null, "V1");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Arrays.asList(outlet1, outlet2));

        handler.syncChargerInfo(info, master, payload);

        assertThat(outlet1.getLteNum()).isEqualTo(normalizedIccid);
        assertThat(outlet2.getLteNum()).isEqualTo(normalizedIccid);
        verify(chargerRepository).saveAll(Arrays.asList(outlet1, outlet2));
    }

    @Test
    void savesOnlyOutletRowsWhoseIccidChanged() {
        String iccid = "89882110000000000001";
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid(iccid);
        Charger unchanged = charger(1, iccid, "V1");
        Charger changed = charger(2, "old", "V1");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Arrays.asList(unchanged, changed));

        handler.syncChargerInfo(info, master, payload);

        assertThat(unchanged.getLteNum()).isEqualTo(iccid);
        assertThat(changed.getLteNum()).isEqualTo(iccid);
        verify(chargerRepository).saveAll(Collections.singletonList(changed));
    }

    @Test
    void blankIccidDoesNotClearExistingValueOrQueryDatabase() {
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid("   ");

        handler.syncChargerInfo(info, master, payload);

        verifyNoInteractions(chargerRepository);
    }

    @Test
    void firmwareSyncRemainsIndependentFromIccid() {
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid(" ");
        payload.setFirmwareVersion(" V2 ");
        Charger outlet = charger(1, "existing-iccid", "V1");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Collections.singletonList(outlet));

        handler.syncChargerInfo(info, master, payload);

        assertThat(outlet.getSoftwareVersion()).isEqualTo("V2");
        assertThat(outlet.getLteNum()).isEqualTo("existing-iccid");
        verify(chargerRepository).saveAll(Collections.singletonList(outlet));
    }

    @Test
    void identicalIccidDoesNotTriggerSave() {
        String iccid = "89882110000000000001";
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid(iccid);
        Charger outlet = charger(1, iccid, "V1");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Collections.singletonList(outlet));

        handler.syncChargerInfo(info, master, payload);

        verify(chargerRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void successProgressMasksFullIccid() {
        String iccid = "89882110000000003456";
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid(iccid);
        Charger outlet = charger(1, "old", "V1");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Collections.singletonList(outlet));

        handler.syncChargerInfo(info, master, payload);

        String progress = String.valueOf(info.getHandlerProgresses());
        assertThat(progress).contains("3456");
        assertThat(progress).doesNotContain(iccid);
    }

    @Test
    void missingChargerRowsAreRecordedWithoutSave() {
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid("89882110000000003456");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenReturn(Collections.emptyList());

        handler.syncChargerInfo(info, master, payload);

        assertThat(String.valueOf(info.getHandlerProgresses())).contains("대상 없음");
        verify(chargerRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void repositoryFailureIsRecordedAndNotPropagated() {
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid("89882110000000003456");
        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenThrow(new IllegalStateException("mog unavailable"));

        assertDoesNotThrow(() -> handler.syncChargerInfo(info, master, payload));

        String progress = String.valueOf(info.getHandlerProgresses());
        assertThat(progress).contains("업데이트 실패");
        assertThat(progress).contains("IllegalStateException");
    }

    @Test
    void mogFailureDoesNotChangeAcceptedBootResponse() {
        BootNotificationRequest payload = new BootNotificationRequest();
        payload.setIccid("89882110000000003456");
        master.setInterval(60);
        master.setFullRechgAmt(10000);

        WSServerRequest wsRequest = new WSServerRequest();
        wsRequest.setRechgstId("ST0001");
        wsRequest.setRechgrId("01");
        RestCallRequest<BootNotificationRequest> restRequest = new RestCallRequest<>();
        restRequest.setMsgId("boot-message-id");
        restRequest.setPayload(String.valueOf(ServerConfig.packPayload(payload)));

        info.setMaster(master);
        info.setPayload(payload);
        info.setWsReq(wsRequest);
        info.setReqBody(restRequest);

        when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
                .thenThrow(new IllegalStateException("mog unavailable"));
        when(operRechgrStatusRepository.findByKey_RechgstIdAndKey_RechgrId("ST0001", "01"))
                .thenReturn(Collections.emptyList());
        when(tbRfidCardRepository.findBySid("ST0001"))
                .thenReturn(Collections.emptyList());
        when(csmsCertRepository.getCertSeq("C001", "ST0001", "01"))
                .thenReturn(0);

        assertDoesNotThrow(() -> handler.handleMessage(info));

        verify(chargerRepository).findAllByStationCodeAndChargerId("ST0001", 1);
        assertThat(info.getToWebSocketCallResult()).hasSize(1);
        BootNotificationConfirmation confirmation = (BootNotificationConfirmation)
                info.getToWebSocketCallResult().get(0).getPayload();
        assertThat(confirmation.getStatus()).isEqualTo(RegistrationStatus.Accepted);
    }
}
