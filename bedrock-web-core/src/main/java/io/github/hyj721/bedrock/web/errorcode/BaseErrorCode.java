package io.github.hyj721.bedrock.web.errorcode;

/**
 * 基础错误码枚举，提供三类通用错误码。
 *
 * <ul>
 *   <li>{@link #CLIENT_ERROR} (A000001) — 客户端错误</li>
 *   <li>{@link #SERVICE_ERROR} (B000001) — 服务端错误</li>
 *   <li>{@link #REMOTE_ERROR} (C000001) — 远程调用错误</li>
 * </ul>
 *
 * <p>业务模块可自行实现 {@link IErrorCode} 扩展更细粒度的错误码。
 *
 * @author Yijin Hu
 */
public enum BaseErrorCode implements IErrorCode {

    CLIENT_ERROR("A000001", "用户端错误"),
    SERVICE_ERROR("B000001", "系统执行出错"),
    REMOTE_ERROR("C000001", "调用第三方服务出错");

    private final String code;

    private final String message;

    BaseErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}
