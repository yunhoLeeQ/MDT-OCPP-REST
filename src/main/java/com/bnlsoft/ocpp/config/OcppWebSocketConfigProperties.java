package com.bnlsoft.ocpp.config;

import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;

@Configuration
@ConfigurationProperties(prefix = "ocpp.websocketserver")
@Setter
public class OcppWebSocketConfigProperties
{
    private String host;
    private int port;
    private boolean secured;

    public String getURI(String endpoint)
    {
        return String.format("%s://%s:%d/%s", secured?"https":"http", host, port, endpoint);
    }

    public String getHost()
    {
        return host;
    }

    public int getPort()
    {
        return port;
    }

    public boolean isSecured()
    {
        return secured;
    }

    public String getChargerEndpoint(WSServerRequest req)
    {
        Objects.requireNonNull(req);
        return String.format("rechgstId/%s/rechgrId/%s", req.getRechgstId(), req.getRechgrId());
    }
}
