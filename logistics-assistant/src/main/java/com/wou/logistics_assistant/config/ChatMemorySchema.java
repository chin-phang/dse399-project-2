package com.wou.logistics_assistant.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Spring AI creates {@code conversation_id} as {@code varchar(36)}, which is a bare UUID.
 * This application stores {@code username:sessionId}. A username of up to 100 characters plus a
 * client UUID does not fit, and the insert fails before the model can answer.
 */
@Component
public class ChatMemorySchema implements ApplicationRunner {

	static final int CONVERSATION_ID_LENGTH = 220;

	private final JdbcTemplate jdbcTemplate;

	public ChatMemorySchema(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	@Override
	public void run(ApplicationArguments args) {
		Integer length = jdbcTemplate.queryForObject(
			"""
			SELECT character_maximum_length
			FROM information_schema.columns
			WHERE table_schema = current_schema()
			  AND table_name = 'spring_ai_chat_memory'
			  AND column_name = 'conversation_id'
			""",
			Integer.class
		);
		if (length != null && length < CONVERSATION_ID_LENGTH) {
			jdbcTemplate.execute(
				"ALTER TABLE spring_ai_chat_memory ALTER COLUMN conversation_id TYPE varchar("
					+ CONVERSATION_ID_LENGTH
					+ ")"
			);
		}
	}
}
