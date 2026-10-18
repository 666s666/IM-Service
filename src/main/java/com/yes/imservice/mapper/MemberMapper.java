package com.yes.imservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yes.imservice.proj.entity.Member;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MemberMapper extends BaseMapper<Member> {
}
