package com.lab.api_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@SpringBootApplication
@RestController
public class ApiGatewayApplication {

	private final RestTemplate restTemplate = new RestTemplate();

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}

	@RequestMapping("/items/**")
	public ResponseEntity<String> items(HttpServletRequest request,
			@RequestBody(required = false) String body) {
		return forward("http://item-service:8081", request, body);
	}

	@RequestMapping("/orders/**")
	public ResponseEntity<String> orders(HttpServletRequest request,
			@RequestBody(required = false) String body) {
		return forward("http://order-service:8082", request, body);
	}

	@RequestMapping("/payments/**")
	public ResponseEntity<String> payments(HttpServletRequest request,
			@RequestBody(required = false) String body) {
		return forward("http://payment-service:8083", request, body);
	}

	private ResponseEntity<String> forward(String base, HttpServletRequest request, String body) {
		String url = base + request.getRequestURI();
		HttpMethod method = HttpMethod.valueOf(request.getMethod());
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<String> entity = new HttpEntity<>(body, headers);
		try {
			return restTemplate.exchange(url, method, entity, String.class);
		} catch (Exception e) {
			return ResponseEntity.status(502).body("Gateway error: " + e.getMessage());
		}
	}
}
