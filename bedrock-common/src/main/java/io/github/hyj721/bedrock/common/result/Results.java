package io.github.hyj721.bedrock.common.result;

/**
 * Utility class for creating Result objects.
 *
 * @author Yijin Hu
 */
public class Results {

    private static final String SUCCESS_CODE = "0";
    private static final String SUCCESS_MESSAGE = "success";
    private static final String ERROR_CODE = "500";

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return Result.<T>builder()
                .code(SUCCESS_CODE)
                .message(SUCCESS_MESSAGE)
                .data(data)
                .build();
    }

    public static <T> Result<T> success(String message, T data) {
        return Result.<T>builder()
                .code(SUCCESS_CODE)
                .message(message)
                .data(data)
                .build();
    }

    public static <T> Result<T> fail(String message) {
        return fail(ERROR_CODE, message);
    }

    public static <T> Result<T> fail(String code, String message) {
        return Result.<T>builder()
                .code(code)
                .message(message)
                .build();
    }
}
