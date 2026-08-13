package com.bnlsoft.ocpp.config;

import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public class ZonedDateTimeDeserializer  extends JsonDeserializer<ZonedDateTime>
{
    @Override
    public ZonedDateTime deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException
    {
        try
        {
            // 2011-12-03T10:15:30Z
            return ZonedDateTime.parse(p.getText(), DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        catch (DateTimeException e)
        {
            try
            {
                return parseInternal(p.getText());
            } catch (ParseException ex)
            {
                throw new RuntimeException(ex);
            }
        }
    }

    private ZonedDateTime parseInternal(String text) throws ParseException
    {
        try
        {
            // 2011-12-03T10:15:30+09:00'
            // 2011-12-03T10:15:30+09:00[Asia/Seoul]
            return ZonedDateTime.parse(text, DateTimeFormatter.ISO_DATE_TIME);
        }
        catch (DateTimeException e)
        {
            try
            {
                // 2011-12-03 10:15:30 => 2011-12-03T10:15:30+09:00[Asia/Seoul]
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Date date = sdf.parse(text);
                Instant instant = Instant.ofEpochMilli(date.getTime());
                LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.of("Asia/Seoul"));
                return localDateTime.atZone(ZoneId.of("Asia/Seoul"));
            } catch (ParseException ex)
            {
                throw new RuntimeException(ex);
            }
        }


    }
}
