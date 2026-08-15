package ch.antonovic.springintegrationmail.web;

import ch.antonovic.springintegrationmail.mail.MailRequest;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MessageControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockitoBean
	private JavaMailSender mailSender;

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

		ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
		verify(mailSender).send(captor.capture());

		SimpleMailMessage sent = captor.getValue();
		assertThat(sent.getTo()).containsExactly("recipient@example.com");
		assertThat(sent.getSubject()).isEqualTo("Subject");
		assertThat(sent.getText()).isEqualTo("Body");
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
	}

}
