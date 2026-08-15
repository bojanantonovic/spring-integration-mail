package ch.antonovic.springintegrationmail.web;

import ch.antonovic.springintegrationmail.mail.MailRequest;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.GreenMailUtil;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MessageControllerTests {

	@RegisterExtension
	static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP);

	@DynamicPropertySource
	static void mailProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.mail.host", () -> "localhost");
		registry.add("spring.mail.port", () -> ServerSetupTest.SMTP.getPort());
	}

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void givenValidRequest_whenMessageIsPosted_thenMailIsForwarded() throws Exception {
		// given
		MailRequest request = new MailRequest("recipient@example.com", "Subject", "Body");

		// when
		ResultActions result = mockMvc.perform(post("/api/messages")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)));

		// then
		result.andExpect(status().isAccepted());

		MimeMessage[] received = greenMail.getReceivedMessages();
		assertThat(received).hasSize(1);

		MimeMessage sent = received[0];
		assertThat(sent.getAllRecipients()).extracting(Object::toString).containsExactly("recipient@example.com");
		assertThat(sent.getSubject()).isEqualTo("Subject");
		assertThat(GreenMailUtil.getBody(sent)).isEqualTo("Body");
	}

	@Test
	void givenInvalidRequest_whenMessageIsPosted_thenBadRequestIsReturned() throws Exception {
		// given
		MailRequest request = new MailRequest("not-an-email", "", "Body");

		// when
		ResultActions result = mockMvc.perform(post("/api/messages")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(request)));

		// then
		result.andExpect(status().isBadRequest());
		assertThat(greenMail.getReceivedMessages()).isEmpty();
	}

}
