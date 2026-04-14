package com.itheima.mp.mapper;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itheima.mp.domain.po.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

public interface UserMapper extends BaseMapper<User> {
    @Update("UPDATE user SET balance=balance+${amount} ${ew.customSqlSegment}")
    void updateBalanceByIds(@Param("ew") QueryWrapper<User> queryWrapper,@Param("amount") int amount);
    @Update("UPDATE user SET balance=balance-${money} WHERE id=${id}")
    void deductMoneyById(@Param("id") Long id, @Param("money") Integer money);
}
