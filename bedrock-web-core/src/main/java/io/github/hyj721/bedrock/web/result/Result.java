package io.github.hyj721.bedrock.web.result;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 统一 API 返回体。
 *
 * <p>所有接口响应均应通过 {@link Results} 工厂方法构造。
 * 当 {@link #code} 等于 {@value #SUCCESS_CODE} 时表示请求成功。
 *
 * @param <T> 响应数据类型
 * @author Yijin Hu
 * @see Results
 */
@Data
@Accessors(chain = true)
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 5679018624309023727L;

    /**
     * 成功状态码常量。
     */
    public static final String SUCCESS_CODE = "0";

    /**
     * 业务状态码，{@value #SUCCESS_CODE} 表示成功，其余为错误码。
     */
    private String code;

    /**
     * 响应消息，成功时通常为 {@code null}，失败时为错误描述。
     */
    private String message;

    /**
     * 响应数据。
     */
    private T data;

    /**
     * 链路追踪请求 ID。
     */
    private String requestId;

    /**
     * 判断本次请求是否成功。
     */
    public boolean isSuccess() {
        return SUCCESS_CODE.equals(code);
    }
}
