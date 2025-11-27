package cn.xysfxy.event;

import lombok.Getter;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Getter
public class UserProfileChangeEvent {
    private String userId;
    private Map<String,Object> changes = new HashMap<>();
    public UserProfileChangeEvent(String userId) {
        this.userId = userId;
    }

    public UserProfileChangeEvent() {
    }

    public UserProfileChangeEvent addChange(String key, Object value){
        if (value != null && StringUtils.hasText(value.toString())){
            this.changes.put(key,value);
        }
        return this;
    }


    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setChanges(Map<String, Object> changes) {
        this.changes = changes;
    }
}
