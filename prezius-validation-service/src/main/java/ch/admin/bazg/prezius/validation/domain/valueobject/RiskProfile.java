package ch.admin.bazg.prezius.validation.domain.valueobject;

import lombok.Getter;

@Getter
public enum RiskProfile {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    NO_DATA(4);

    private final int code;

    RiskProfile(int code) {
        this.code = code;
    }
}
