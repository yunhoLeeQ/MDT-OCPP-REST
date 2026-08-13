package com.bnlsoft.ocpp;

import com.bnlsoft.ocpp.config.PaymentErrorCodeDeserializer;
import com.bnlsoft.ocpp.config.PaymentTrantTypeDeserializer;
import com.bnlsoft.ocpp.config.ZonedDateTimeDeserializer;
import com.bnlsoft.ocpp.central.vo.type.PaymentErrorCode;
import com.bnlsoft.ocpp.central.vo.type.PaymentTrantType;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.time.ZonedDateTime;
import java.util.TimeZone;

@SpringBootApplication
public class LSITCRestAPIApplication
{

	public static void main(String[] args) {
		SpringApplication.run(LSITCRestAPIApplication.class, args);
	}

	@PostConstruct
	void started()
	{
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
		System.out.println("now : " + ZonedDateTime.now());
	}

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplateBuilder()
				.additionalInterceptors(clientHttpRequestInterceptor())
				.build();
	}

	public ClientHttpRequestInterceptor clientHttpRequestInterceptor() {
		return (request, body, execution) -> {
			RetryTemplate retryTemplate = new RetryTemplate();
			retryTemplate.setRetryPolicy(new SimpleRetryPolicy(3));
			try {
				return retryTemplate.execute(context -> execution.execute(request, body));
			} catch (Throwable throwable) {
				throw new RuntimeException(throwable);
			}
		};
	}

	@Bean
	public com.fasterxml.jackson.databind.Module zonedDateTimeDeserializer() {
		SimpleModule module = new SimpleModule();
		module.addDeserializer(ZonedDateTime.class, new ZonedDateTimeDeserializer());
		module.addDeserializer(PaymentErrorCode.class, new PaymentErrorCodeDeserializer());
		module.addDeserializer(PaymentTrantType.class, new PaymentTrantTypeDeserializer());
		return module;
	}
}
