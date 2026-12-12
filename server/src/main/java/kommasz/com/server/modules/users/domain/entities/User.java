package kommasz.com.server.modules.users.domain.entities;

import kommasz.com.server.modules.users.domain.objectValues.Name;
import kommasz.com.server.modules.users.domain.objectValues.Password;
import kommasz.com.server.shared.Entities.Entity;
import kommasz.com.server.shared.ObjectValues.Email;
import kommasz.com.server.shared.ObjectValues.Id;
import lombok.Getter;
import java.time.Instant;
import java.util.Optional;


enum UserRole {
    ADMIN,
    CLIENT
}

@Getter
public class User extends Entity {
    private Name name;
    private Email email;
    private Password password;
    private UserRole role;
    private Boolean isActive;

    public User(Id id, Instant createdAt, Optional<Instant> updated , Name name , Email email , Password password  , UserRole role , Boolean isActive) {
        super(id, createdAt, updated);
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    static User create(Name name , Email email , Password password) {
        Instant now = Instant.now();
        Id id = Id.generate();
        return new User(id , now , Optional.ofNullable(now) , name , email , password , UserRole.CLIENT , true);
    }

    public void setName(Name name) {
        this.name = name;
        this.touch();
    }

    public void  toggleIsActive() {
        this.isActive = !this.isActive;
        this.touch();
    }
    public void setEmail(Email email) {
        this.email = email;
        this.touch();
    }

    public void setPassword(Password password) {
        this.password = password;
        this.touch();
    }

    public void changeName(Name name) {
        this.name = name;
        this.touch();
    }
}
