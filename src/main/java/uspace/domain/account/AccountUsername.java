package uspace.domain.account;

import jakarta.persistence.Embeddable;
import uspace.domain.exceptions.MissingParameterException;

import java.io.Serializable;

@Embeddable
public class AccountUsername implements Serializable {
    private String value;
    protected AccountUsername() {}
    public AccountUsername(String value) {
        if (value == null || value.isBlank()) throw new MissingParameterException("username");
        this.value = value.trim();
    }
    @Override public String toString() { return value; }
    @Override public boolean equals(Object o){ return o instanceof AccountUsername a && value.equals(a.value); }
    @Override public int hashCode(){ return value.hashCode(); }
}
