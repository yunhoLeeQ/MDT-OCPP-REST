package com.bnlsoft.ocpp.central.vo.type;

import java.util.Arrays;

public enum PaymentErrorCode
{
    Success("0000", "정상 처리"),
    MobilianceCardAuthResponse("1111", "모빌리언스 카드 인증 응답"),
    ReaderPortNotConfigured("4001", "리더기 포트 미설정"),
    ConstraintFail("4002", "무결성점검 실패"),
    TransanctionIdDifferent("4003", "요청한TID와저장된TID가다름"),
    ICReaderPortOpenFail("4004", "IC 리더기포트를열기실패"),
    ICReaderPasswordIncorrect("4005", "IC 리더기시리얼번호가불일치"),
    AuthServerIpAddressInvalid("4006", "승인서버IP형식이맞지않음"),
    AuthServerPortNotConfigured("4007", "승인서버포트미설정"),
    ReaderConnectionFail("4008", "IC or RF 리더기 연결 확인 요망"),
    UndefinedTradeRequest("4009", "정의되지 않은 거래요청"),
    ICReaderReadFail("5001", "IC 카드읽기실패"),
    UndefinedPrice("5002", "거래에필요한금액이없음"),
    ICReaderUnrecognized("5003", "IC카드인식이불가능"),
    ICCardAlreadyInserted("5004", "IC카드가삽입되어있음"),
    InappositeCommand("5005", "거래flow 에서상황에맞지않는명령이호출"),
    ICCardReadMS("5006", "IC 카드인데MS 리딩이발생"),
    ForceCardSeparation("5007", "IC 카드처리중강제로카드분리"),
    EtcError("5008", "기타오류"),
    EtcErrorUndefined("5009", "기타오류(정의되지않은오류)"),
    EnryunCardTradeRequest("5010", "은련카드를일반거래요청"),
    ReaderCardUnrecognized("5011", "리더기가카드구분(IC, MS) 판단하지못함"),
    PinRequired("5012", "pin 미입력"),
    ReaderConnectionLost("5013", "리더기연결이끊어짐"),
    ReaderUnusable("5014", "리더기사용불가"),
    ReaderResponseUnrecognized("5015", "리더기명령기타응답"),
    EnryunCardAIDIncorrect("5016", "은련카드AID 선택오류"),
    CashReceiptRequired("5017", "현금영수증고객정보미입력"),
    AppCardLengthInvalid("5018", "App 카드길이오류"),
    PayloadParsingFail("5019", "전문파싱에러(emvlen or pinlen 길이가비정상데이터일경우)"),
    EnryunCardInvalidPinPadNotConfigured("5020", "핀패드 설정이 안되어 있으면 은련카드 거래 안됨"),
    SignOrPinPadConnectionFail("5021", "서명/PIN패드 연결 실패"),
    PinSetFail("5022", "PIN설정 실패"),
    InappositeICCardInsert("6001", "IC카드를 비정상적으로 삽입했을 경우"),
    DLLFileRequired("7001", "DLL 파일이없음"),
    DLLCommandRequired("7002", "DLL 명령어가없음"),
    PinEncryptFail("7003", "pin 암호화오류"),
    InterruptTradeByUser("8001", "거래중사용자중단요청"),
    InterruptTradeByReader("8002", "거래중망취소(리더기판단)"),
    InterruptTradeByNetwork("8003", "거래중망취소(응답미수신)"),
    TradeRefused("8004", "거래거절(승인서버기타응답)"),
    PinTradeMSFail("8005", "pin 거래MS 불가"),
    SignErrorSignFileRequired("8006", "서명오류취소(화면서명- 전송할서명파일없음)"),
    CardInsertTimeExpired("8007", "카드삽입시간초과"),
    CancelByUser("8008", "사용자취소"),
    BarcodeOrQrcodeRequired("8009", "barcode or QRcode 값 미입력"),
    TradeRefusedByServer("8324", "거래거절(승인서버응답)"),
    TradeRefusedByAlreadyCanceled("8325", "거래거절(이미취소된취소요청거절승인서버응답)"),
    TradeRefusedByServerBlankAnswer("8555", "거래거절(승인서버응답이공백)"),
    TradeRefusedByServerEtcAnswer("8899", "거래거절(승인서버응답이기타)"),
    TradeCancleCommandComplete("8999", "망상-취소처리완료.거래확인요망"),
    EtcErrorServerAnswer("9997", "응답코드+기타오류(서버수신전문에 응답코드는 있는데) 응답메시지가 없는 경우 수신받은 응답코드 + 기타오류 set)(ex 7017 기타오류"),
    ServerError("9998", "서버응답메세지그대로(서버수신전문에 응답코드는 Space인데 응답메세지가 있는경우 응답코드 set"),
    EtcErrorServerError("9999", "기타오류(서버수신전문에 응답코드, 응답메세지가 Space인 경우 set)"),

    ;

    private String code;
    private String label;

    PaymentErrorCode(String code, String label)
    {
        this.code = code;
        this.label = label;
    }

    public String getCode()
    {
        return code;
    }

    public String getLabel()
    {
        return label;
    }

    public static PaymentErrorCode codeOf(String code)
    {
        return Arrays.stream(values())
                .filter( e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow();
    }
}
