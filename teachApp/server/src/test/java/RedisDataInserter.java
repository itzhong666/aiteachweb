import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;
import io.lettuce.core.api.sync.RedisCommands;


public class RedisDataInserter {
    public static void main(String[] args) {
        // 创建 Redis 客户端连接
        RedisClient redisClient = RedisClient.create("redis://8.138.204.142:6379");
        StatefulRedisConnection<String, String> connection = redisClient.connect();
        RedisCommands<String, String> syncCommands = connection.sync();

        // 插入带有正确前缀的键和 JSON 数据
        String jsonContent = "{\"content\":\"This is a test document.\",\"embedding\":[0.1,0.2,...,0.1024]}";
        syncCommands.set("doc::1", jsonContent);

        // 关闭连接
        connection.close();
        redisClient.shutdown();
    }
}