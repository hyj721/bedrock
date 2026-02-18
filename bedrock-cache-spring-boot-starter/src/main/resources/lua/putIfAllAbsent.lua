--[[KEYS 全部不存在，创建并返回 true，反之返回空]]
-- ARGV[1]: 过期时间（毫秒）
-- ARGV[2]: 写入的值

for i, v in ipairs(KEYS) do
    if (redis.call('exists', v) == 1) then
        return nil;
    end
end
for i, v in ipairs(KEYS) do
    redis.call('set', v, ARGV[2]);
    redis.call('pexpire', v, ARGV[1]);
end
return true;
