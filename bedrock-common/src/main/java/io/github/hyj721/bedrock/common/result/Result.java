package io.github.hyj721.bedrock.common.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Unified API response wrapper.
 *
 * @param <T> the type of response data
 * @author Yijin Hu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Response code, "0" means success
     */
    private String code;

    /**
     * Response message
     */
    private String message;

    /**
     * Response data
     */
    private T data;

    /**
     * Request ID for tracing
     */
    private String requestId;

    public boolean isSuccess() {
        return "0".equals(this.code);
    }
}
