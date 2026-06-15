package com.itzhong.server.AIEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SerializableMessage {
    private String messageType;
    private Map<String, Object> metadata;
    private List<Object> media;
    private String text;
}