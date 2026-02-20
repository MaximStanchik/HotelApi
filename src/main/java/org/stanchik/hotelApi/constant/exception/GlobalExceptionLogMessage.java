package org.stanchik.hotelApi.constant.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GlobalExceptionLogMessage {

    public static final String HANDLED_4XX = "{log.exception.handled_4xx}";
    public static final String HANDLED_5XX = "{log.exception.handled_5xx}";

}
