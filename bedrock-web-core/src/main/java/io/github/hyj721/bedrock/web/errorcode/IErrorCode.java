package io.github.hyj721.bedrock.web.errorcode;

/**
 * 错误码接口，所有错误码枚举或常量类应实现此接口。
 *
 * <p>编码规范：A 开头 = 客户端错误，B 开头 = 服务端错误，C 开头 = 远程调用错误。
 *
 * @author Yijin Hu
 * @see BaseErrorCode
 */
public interface IErrorCode {

    /**
     * 错误码，如 {@code "A000001"}。
     */
    String code();

    /**
     * 错误码对应的描述信息。
     */
    String message();
}
