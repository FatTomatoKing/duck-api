package com.ebusiness.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;
import org.springframework.lang.NonNull;

/**
 * @author zard
 * @since 2025/11/25
 */
@Getter
public class MerchantBotChangeEvent extends ApplicationEvent {
    @NonNull
    private final Long id;

    public MerchantBotChangeEvent(@NonNull Long id) {
        super("");
        this.id = id;
    }
}
