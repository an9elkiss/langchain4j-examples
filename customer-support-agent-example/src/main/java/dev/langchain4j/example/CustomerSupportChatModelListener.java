package dev.langchain4j.example;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.chat.response.ChatResponseMetadata;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 客户支持聊天模型监听器
 * 用于监听和记录所有与聊天模型的交互，包括请求、响应和错误
 */
@Component
public class CustomerSupportChatModelListener implements ChatModelListener {

    private static final Logger logger = LoggerFactory.getLogger(CustomerSupportChatModelListener.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public void onRequest(ChatModelRequestContext requestContext) {
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        String modelName = requestContext.modelProvider() != null ? requestContext.modelProvider().name() : "Unknown";
        List<ChatMessage> messages = requestContext.chatRequest().messages();
        
        logger.info("=== 聊天模型请求开始 ===");
        logger.info("时间: {}", timestamp);
        logger.info("模型: {}", modelName);
        logger.info("请求ID: {}", System.identityHashCode(requestContext));
        logger.info("消息数量: {}", messages.size());
        
        // 记录消息内容（仅记录最后一条用户消息以避免日志过长）
        if (!messages.isEmpty()) {
            ChatMessage lastMessage = messages.get(messages.size() - 1);
            logger.info("最新消息类型: {}", lastMessage.type());
            logger.info("最新消息内容: {}", lastMessage);
        }
        
        // 记录请求参数
        if (requestContext.chatRequest().temperature() != null) {
            logger.info("温度参数: {}", requestContext.chatRequest().temperature());
        }
        if (requestContext.chatRequest().parameters() != null) {
            logger.info("最大Token数: {}", requestContext.chatRequest().parameters().maxOutputTokens());
        }
        
        logger.info("========================");
    }

    @Override
    public void onResponse(ChatModelResponseContext responseContext) {
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        ChatResponse chatResponse = responseContext.chatResponse();

        logger.info("=== 聊天模型响应完成 ===");
        logger.info("时间: {}", timestamp);
        logger.info("请求ID: {}", System.identityHashCode(responseContext));
        
        if (chatResponse != null) {
            AiMessage aiMessage = chatResponse.aiMessage();
            if (aiMessage != null) {
                logger.info("响应内容: {}", truncateText(aiMessage.text(), 300));
            }

            ChatResponseMetadata metadata = chatResponse.metadata();
            // 记录token使用情况
            if (metadata != null) {
                logger.info("Token使用情况:");
                logger.info("  - 输入Token: {}", metadata.tokenUsage().inputTokenCount());
                logger.info("  - 输出Token: {}", metadata.tokenUsage().outputTokenCount());
                logger.info("  - 总Token: {}", metadata.tokenUsage().totalTokenCount());
            }
            
            // 记录完成原因
            if (metadata.finishReason() != null) {
                logger.info("完成原因: {}", metadata.finishReason());
            }
        }
        
        logger.info("========================");
    }

    @Override
    public void onError(ChatModelErrorContext errorContext) {
        String timestamp = LocalDateTime.now().format(TIME_FORMATTER);
        Throwable error = errorContext.error();
        
        logger.error("=== 聊天模型请求错误 ===");
        logger.error("时间: {}", timestamp);
        logger.error("请求ID: {}", System.identityHashCode(errorContext));
        logger.error("错误类型: {}", error.getClass().getSimpleName());
        logger.error("错误消息: {}", error.getMessage());
        
        // 记录部分堆栈跟踪（前5行）
        StackTraceElement[] stackTrace = error.getStackTrace();
        if (stackTrace.length > 0) {
            logger.error("堆栈跟踪（前5行）:");
            for (int i = 0; i < Math.min(5, stackTrace.length); i++) {
                logger.error("  {}", stackTrace[i]);
            }
        }
        
        logger.error("========================");
    }

    /**
     * 截断文本以避免日志过长
     */
    private String truncateText(String text, int maxLength) {
        if (text == null) {
            return "null";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "... (截断，总长度: " + text.length() + ")";
    }
}
