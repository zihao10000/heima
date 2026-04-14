package com.itheima.mp.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.itheima.mp.domain.po.Address;
import com.itheima.mp.domain.po.User;
import com.itheima.mp.domain.vo.AddressVO;
import com.itheima.mp.domain.vo.UserVO;
import com.itheima.mp.service.IUserService;
import com.itheima.mp.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public  class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {


    @Override
    public void deductBalance(Long id, Integer money) {
        // 1.查询用户
        User user = getById(id);
        // 2.判断用户状态
        if (user == null || user.getStatus() == 2) {
            throw new RuntimeException("用户状态异常");
        }
        // 3.判断用户余额
        if (user.getBalance() < money) {
            throw new RuntimeException("用户余额不足");
        }
        // 4.扣减余额
        baseMapper.deductMoneyById(id, money);

    }

    @Override
    public UserVO queryUserAndAddressById(Long userId) {
        User user = getById(userId);
        if (user == null ) {
            return null;
        }
        List<Address> addressList= Db.lambdaQuery(Address.class)
                .eq(Address::getUserId,userId)
                .list();
        UserVO userVO = BeanUtil.copyProperties(user,UserVO.class);
        userVO.setAddresses(BeanUtil.copyToList(addressList,AddressVO.class));
        return userVO;
    }

    @Override
    public List<UserVO> queryUserAndAddressByIds(List<Long> ids) {
        List<User> users = listByIds(ids);
        if (CollUtil.isEmpty(users)) {
            return Collections.emptyList();
        }
        List<Long> userIds = users.stream().map(User::getId).collect(Collectors.toList());
        List<Address> addresses=Db.lambdaQuery(Address.class)
                .in(Address::getUserId,userIds)
                .list();
        List<AddressVO> addressVOs = BeanUtil.copyToList(addresses,AddressVO.class);
        Map<Long,List<AddressVO>> addressMap=new HashMap<>(0);
        if(CollUtil.isNotEmpty(addressVOs)){
            addressMap=addressVOs.stream().collect(Collectors.groupingBy(AddressVO::getUserId));
        }
        List<UserVO> userVOs = new ArrayList<>(users.size());
        for (User user : users) {
            UserVO userVO = BeanUtil.copyProperties(user,UserVO.class);
            userVOs.add(userVO);
            userVO.setAddresses(addressMap.get(user.getId()));
        }
        return userVOs;
    }
}
