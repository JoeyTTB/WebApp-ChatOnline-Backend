package com.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chat.entity.FriendRequest;
import org.apache.ibatis.annotations.Mapper;

/**
 * 好友申请Mapper
 */
@Mapper
public interface FriendRequestMapper extends BaseMapper<FriendRequest> {
}
