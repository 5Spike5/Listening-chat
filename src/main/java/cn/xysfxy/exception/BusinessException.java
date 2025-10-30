package cn.xysfxy.exception;

public class BusinessException extends RuntimeException{
    private final int code; // 可选业务错误码

    public BusinessException(String message) {
        super(message);
        this.code = 400;; // 默认业务错误码
    }

    public BusinessException(int code,String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
