package dev.langchain4j.example.aiservice;

import dev.langchain4j.agent.tool.Tool;
// import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Slf4j
@Component
public class AssistantTools {

    /**
     * This tool is available to {@link Assistant}
     */
    @Tool
    // @Observed
    public String currentTime() {
        log.info("tool Current time");
        return LocalTime.now().toString();
    }
}
