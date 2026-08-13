package com.bnlsoft.ocpp.rest.ms_database;

import com.bnlsoft.ocpp.config.ServerConfig;
import org.springframework.util.StringUtils;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * @author kkj99
 * @since 2023-01-19
 */
@Converter
public class ZonedDateTimeConverter implements AttributeConverter<ZonedDateTime, String>
{
    private static final String[] validFormats = new String[]{
            "yyyy-MM-dd HH:mm:ss.SSS",  // for datetime(3)
            "yyyy-MM-dd HH:mm:ss",      // for datetime
            "yyyy-MM-dd"                // for date
    };

    public static ZonedDateTime parseSafety(String text)
    {
        if(!StringUtils.hasText(text))
            return null;

        for(String format : validFormats)
        {
            try
            {
                SimpleDateFormat sdf  = new SimpleDateFormat(format);
                Date d = sdf.parse(text);
                return ZonedDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), ZoneId.of(ServerConfig.timeZone));
            }
            catch (ParseException e)
            {
                // ignore
            }
        }

        return null;
    }

    @Override
    public String convertToDatabaseColumn(ZonedDateTime attribute)
    {
        if(attribute == null)
            return null;
        SimpleDateFormat sdf  = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        return sdf.format(Timestamp.from(attribute.toInstant()));
    }

    @Override
    public ZonedDateTime convertToEntityAttribute(String dbData)
    {
        if(!StringUtils.hasText(dbData))
            return null;

        for(String format : validFormats)
        {
            ZonedDateTime zdt = parseSafety(dbData, format);
            if(zdt != null)
                return zdt;
        }

        return null;
    }

    private ZonedDateTime parseSafety(String text, String format)
    {
        try
        {
            SimpleDateFormat sdf  = new SimpleDateFormat(format);
            Date d = sdf.parse(text);
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(d.getTime()), ZoneId.of(ServerConfig.timeZone));
        }
        catch (ParseException e)
        {
            return null;
        }
    }
}
