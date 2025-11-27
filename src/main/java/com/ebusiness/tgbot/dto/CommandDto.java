package com.ebusiness.tgbot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

/**
 * Command parsing result DTO
 * 
 * @author zard
 * @since 2025/11/25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandDto {
    private String command;
    private String argument;
    
    /**
     * Parse command from text
     * Handles commands with optional @botname suffix (for group chats)
     * Examples: 
     * - /show_chat_id
     * - /show_chat_id@yourbot
     * - /query_payout_order 123456
     * - /query_payout_order@yourbot 123456
     * 
     * @param commandText command text with leading slash
     * @return CommandDto or null if invalid
     */
    public static CommandDto parse(String commandText) {
        if (commandText == null || !commandText.startsWith("/")) {
            return null;
        }
        
        // Remove leading "/" and split by space
        String[] parts = commandText.substring(1).split("\\s+", 2);
        String command = parts[0];
        String argument = parts.length > 1 ? parts[1].trim() : null;
        
        // Remove @botname suffix if present (for group chats)
        if (command.contains("@")) {
            command = command.substring(0, command.indexOf("@"));
        }
        
        return new CommandDto(command, argument);
    }
    
    /**
     * Check if command has argument
     */
    public boolean hasArgument() {
        return StringUtils.hasText(argument);
    }
}

