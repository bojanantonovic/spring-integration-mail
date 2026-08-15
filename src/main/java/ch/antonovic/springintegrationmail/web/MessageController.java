package ch.antonovic.springintegrationmail.web;

import ch.antonovic.springintegrationmail.mail.MailGateway;
import ch.antonovic.springintegrationmail.mail.MailRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

	private final MailGateway mailGateway;

	public MessageController(MailGateway mailGateway) {
		this.mailGateway = mailGateway;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.ACCEPTED)
	public void receive(@Valid @RequestBody MailRequest request) {
		mailGateway.send(request);
	}

}
