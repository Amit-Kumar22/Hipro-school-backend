package com.hipro.school.backend.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.hipro.school.backend.repositories.ConversationMemberRepository;
import java.util.Map;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;

import com.hipro.school.backend.security.JwtService;
import com.hipro.school.backend.services.SubscriptionService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketJwtAuthInterceptor implements ChannelInterceptor {

	private final JwtService jwtService;
	private final SubscriptionService subscriptionService;
	private final UserDetailsService userDetailsService;
	private final ConversationMemberRepository memberRepository;

	/** The only topics there are; anything else (such as a wildcard) could listen in on other people's chats. */
	private static final Pattern CONVERSATION_TOPIC = Pattern.compile("/topic/conversation/(\\d{1,18})(/typing|/read)?");

	public static final String ATTR_USER_EMAIL = "userEmail";

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

		if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
			String authHeader = accessor.getFirstNativeHeader("Authorization");

			if (authHeader != null && authHeader.startsWith("Bearer ")) {
				String jwt = authHeader.substring(7);
				try {
					String userEmail = jwtService.extractUsername(jwt);
					if (userEmail != null) {
						UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
						if (jwtService.isTokenValid(jwt, userDetails)) {
							accessor.getSessionAttributes().put(ATTR_USER_EMAIL, userEmail);
							log.debug("WebSocket authenticated for user: {}", userEmail);
						}
					}
				} catch (Exception e) {
					log.warn("WebSocket JWT authentication failed: {}", e.getMessage());
				}
			}
		}
		// A locked school's chat stops too; signing in is already refused.
		if (accessor != null && subscriptionService.isLocked() && (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
				|| StompCommand.SEND.equals(accessor.getCommand()))) {
			return null;
		}
		if (accessor != null && StompCommand.SUBSCRIBE.equals(accessor.getCommand()) && !isMember(accessor)) {
			log.warn("Refused subscription to {}", accessor.getDestination());
			return null;
		}
		return message;
	}

	private boolean isMember(StompHeaderAccessor accessor) {
		String destination = accessor.getDestination();
		Matcher topic = CONVERSATION_TOPIC.matcher(destination == null ? "" : destination);
		Object email = accessor.getSessionAttributes() == null ? null
				: accessor.getSessionAttributes().get(ATTR_USER_EMAIL);
		return email != null && topic.matches()
				&& memberRepository.existsByConversationIdAndUserEmail(Long.valueOf(topic.group(1)), email.toString());
	}
}
