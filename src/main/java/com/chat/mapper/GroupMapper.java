package com.chat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chat.entity.Group;
import org.apache.ibatis.annotations.Mapper;

/**
 * 群组Mapper
 */
@Mapper
public interface GroupMapper extends BaseMapper<Group> {
}
