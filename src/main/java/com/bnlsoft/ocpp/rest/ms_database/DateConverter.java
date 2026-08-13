package com.bnlsoft.ocpp.rest.ms_database;

import org.springframework.util.StringUtils;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author kkj99
 * @since 2023-01-19
 */
@Converter
public class DateConverter implements AttributeConverter<Date, String>
{
    private static final String[] validFormats = new String[]{
            "yyyy-MM-dd"                // for date
    };

    @Override
    public String convertToDatabaseColumn(Date attribute)
    {
        if(attribute == null)
            return null;
        SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd");
        return sdf.format(Timestamp.from(attribute.toInstant()));
    }

    @Override
    public Date convertToEntityAttribute(String dbData)
    {
        if(!StringUtils.hasText(dbData))
            return null;

        for(String format : validFormats)
        {
            Date d = parseSafety(dbData, format);
            if(d != null)
                return d;
        }

        return null;
    }

    private Date parseSafety(String text, String format)
    {
        try
        {
            SimpleDateFormat sdf  = new SimpleDateFormat(format);
            return sdf.parse(text);
        }
        catch (ParseException e)
        {
            return null;
        }
    }

    public String generateUniqNum() {
         // 현재 날짜와 시간을 가져오기
        Date now = new Date();
        // SimpleDateFormat을 사용하여 원하는 형식으로 날짜 및 시간 포맷 지정
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyMMddHHmmss");
        // 형식에 맞게 포맷된 현재 날짜 및 시간을 출력
        return dateFormat.format(now);
    }
}
