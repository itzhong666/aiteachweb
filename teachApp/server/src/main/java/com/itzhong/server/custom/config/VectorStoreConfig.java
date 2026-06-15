package com.itzhong.server.custom.config;

import org.springframework.ai.embedding.EmbeddingModel;


import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import redis.clients.jedis.JedisPooled;
import redis.clients.jedis.search.Schema;

@Configuration
public class VectorStoreConfig {

    // 手动注入 Jedis 客户端（Redis 客户端）
    @Bean
    public JedisPooled jedisPooled() {
        // 如果有密码用 new JedisPooled(new HostAndPort(...), password)
        return new JedisPooled("8.138.204.142", 6389,"default","1D2w2S2x9M.");
    }

    // 手动注入 VectorStore
    @Bean
    public VectorStore vectorStore(JedisPooled jedisPooled, EmbeddingModel embeddingModel) {
        return RedisVectorStore.builder(jedisPooled, embeddingModel)
                .indexName("spring_ai_index")     // 你可以自定义索引名称
                .prefix("doc:")                  // Redis 前缀，用于 key 管理
                .initializeSchema(true)           // 首次运行时创建 schema
                .metadataFields(new RedisVectorStore.MetadataField("docId", Schema.FieldType.TAG))
                .build();
    }
}
