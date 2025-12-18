package dev.langchain4j.example;

import dev.langchain4j.service.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "客户支持代理", description = "基于LangChain4j的智能客户支持代理API")
public class CustomerSupportAgentController {

    private final CustomerSupportAgent customerSupportAgent;

    private final Bot bot;

    public CustomerSupportAgentController(CustomerSupportAgent customerSupportAgent, Bot bot) {
        this.customerSupportAgent = customerSupportAgent;
        this.bot = bot;
    }

    @Operation(
            summary = "智能客户支持对话",
            description = "与智能客户支持代理进行对话，获取基于知识库的回答。支持会话记忆功能，可以进行多轮对话。"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "成功获取回答",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "智能代理的回答内容"),
                            examples = @ExampleObject(
                                    name = "示例回答",
                                    value = "根据我们的服务条款，您可以在购买后30天内申请退款。请提供您的订单号，我将为您处理退款申请。"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "请求参数无效",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "错误信息")
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "服务器内部错误",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "错误信息")
                    )
            )
    })
    @GetMapping(value = "/customerSupportAgent", produces = MediaType.TEXT_PLAIN_VALUE)
    public String customerSupportAgent(
            @Parameter(
                    name = "sessionId",
                    description = "会话ID，用于维持对话上下文。同一个会话ID可以进行多轮对话，系统会记住之前的对话内容。",
                    required = true,
                    example = "user-12345",
                    schema = @Schema(type = "string", minLength = 1, maxLength = 100)
            )
            @RequestParam String sessionId,
            
            @Parameter(
                    name = "userMessage",
                    description = "用户的问题或消息内容。可以是关于产品、服务、政策等方面的任何问题。",
                    required = true,
                    example = "我想了解一下退款政策",
                    schema = @Schema(type = "string", minLength = 1, maxLength = 1000)
            )
            @RequestParam String userMessage
    ) {
        Result<String> result = customerSupportAgent.answer(sessionId, userMessage);
        return result.content();
    }

    @Operation(
            summary = "简单聊天机器人",
            description = "与基础聊天机器人进行对话，获取AI回答。这是一个无状态的聊天接口，不保存对话历史。"
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "成功获取机器人回答",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "机器人的回答内容"),
                            examples = @ExampleObject(
                                    name = "示例回答",
                                    value = "你好！我是AI助手，很高兴为您服务。请问有什么可以帮助您的吗？"
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "请求参数无效",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "错误信息")
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "服务器内部错误",
                    content = @Content(
                            mediaType = MediaType.TEXT_PLAIN_VALUE,
                            schema = @Schema(type = "string", description = "错误信息")
                    )
            )
    })
    @GetMapping(value = "/bot", produces = MediaType.TEXT_PLAIN_VALUE)
    public String bot(
            @Parameter(
                    name = "userMessage",
                    description = "用户发送给机器人的消息内容。可以是任何问题、对话或请求。",
                    required = true,
                    example = "你好，请介绍一下自己",
                    schema = @Schema(type = "string", minLength = 1, maxLength = 1000)
            )
            @RequestParam String userMessage
    ){
        String result = bot.chat(userMessage);
        return result;
    }
}
