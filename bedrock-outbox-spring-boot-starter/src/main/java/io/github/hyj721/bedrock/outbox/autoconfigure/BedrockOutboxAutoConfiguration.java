package io.github.hyj721.bedrock.outbox.autoconfigure;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * Auto-configuration for Bedrock Outbox Pattern.
 *
 * @author Yijin Hu
 */
@Configuration
@ConditionalOnProperty(prefix = "bedrock.outbox", name = "enabled", havingValue = "true", matchIfMissing = true)
public class BedrockOutboxAutoConfiguration {

    // TODO: Define beans for Outbox Message persist and scan
}
